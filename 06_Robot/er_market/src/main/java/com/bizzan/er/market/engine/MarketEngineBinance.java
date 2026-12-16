package com.bizzan.er.market.engine;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.bizzan.er.market.entity.CoinThumb;
import com.bizzan.er.market.utils.HttpClientUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 币安行情引擎
 *
 * @author Hevin
 *
 */
public class MarketEngineBinance implements MarketEngine {
    private final static Logger logger = LoggerFactory.getLogger(MarketEngineBinance.class);

    private final String engineName = "Binance";

    private String allTickerUrl = "https://api.binance.com/api/v3/ticker"; // 行情获取URL
    private Long updateTime = 0L; // 最后更新时间

    private final ConcurrentHashMap<String, CoinThumb> tickers = new ConcurrentHashMap<String, CoinThumb>();

    // 名称映射
    private final Map<String, String> mappingPair = new HashMap<String, String>();


    @Override
    public void syncMarket() {
        try {
            logger.info(this.engineName + " - 同步" + engineName + "行情...");
            List<String> symbols = new ArrayList<>();

            String allSymbols = "https://api.bizzan.biz/market/symbol-thumb";
            String retStr = HttpClientUtil.doHttpsGet(allSymbols, null, null);
            if (retStr != null && !retStr.equals("")) {
                JSONArray symbolsRet = JSONArray.parseArray(retStr);
                for (int i = 0; i < symbolsRet.size(); i++) {
                    JSONObject symbol = symbolsRet.getJSONObject(i);
                    String symbolName = symbol.getString("symbol").replace("/", "");
                    symbols.add(symbolName);
                }
                logger.info(this.engineName + " - 从BIZZAN获取到 {} 个交易对", symbols.size());
            }


            logger.info(this.engineName + "::" + symbols.size() + " - symbols==>" + JSONArray.toJSONString(symbols));

            // 过滤出Binance支持的交易对
            List<String> validSymbols = filterValidBinanceSymbols(symbols);
            logger.info(this.engineName + " - 过滤后有效交易对: {}/{}", validSymbols.size(), symbols.size());

            List<String> a = new ArrayList<>();
            for (int i = 0; i < validSymbols.size(); i++) {
                a.add(validSymbols.get(i));
                if (i % 90 == 0 && i != 0) {
                    getTickerAll(a);
                    a.clear();
                }
            }
            if (a.size() > 0) {
                getTickerAll(a);
            }


        } catch (Exception e) {
            logger.error("{} - 同步行情异常: {}", this.engineName, e.getMessage(), e);
        }
    }

    /**
     * 过滤出Binance支持的有效交易对
     * @param symbols 原始交易对列表
     * @return 有效的交易对列表
     */
    private List<String> filterValidBinanceSymbols(List<String> symbols) {
        List<String> validSymbols = new ArrayList<>();
        List<String> invalidSymbols = new ArrayList<>();
        
        // Binance常见的主流交易对白名单（可根据实际情况扩展）
        // 这里使用动态验证方式：先尝试获取Binance所有交易对，然后进行过滤
        try {
            String exchangeInfoUrl = "https://api.binance.com/api/v3/exchangeInfo";
            String retStr = HttpClientUtil.doHttpsGet(exchangeInfoUrl, null, null);
            if (retStr != null && !retStr.equals("")) {
                JSONObject exchangeInfo = JSONObject.parseObject(retStr);
                JSONArray symbolsArray = exchangeInfo.getJSONArray("symbols");
                
                // 构建Binance支持的交易对集合
                java.util.Set<String> binanceSymbols = new java.util.HashSet<>();
                for (int i = 0; i < symbolsArray.size(); i++) {
                    JSONObject symbolObj = symbolsArray.getJSONObject(i);
                    String binanceSymbol = symbolObj.getString("symbol");
                    binanceSymbols.add(binanceSymbol);
                }
                
                logger.info(this.engineName + " - 从Binance获取到 {} 个支持的交易对", binanceSymbols.size());
                
                // 过滤出有效的交易对
                for (String symbol : symbols) {
                    if (binanceSymbols.contains(symbol)) {
                        validSymbols.add(symbol);
                    } else {
                        invalidSymbols.add(symbol);
                    }
                }
            }
        } catch (Exception e) {
            logger.error(this.engineName + " - 获取Binance交易对信息失败，使用全部交易对", e);
            return symbols;
        }
        
        if (!invalidSymbols.isEmpty()) {
            logger.warn(this.engineName + " - 以下 {} 个交易对在Binance上不存在，已过滤: {}", 
                invalidSymbols.size(), invalidSymbols);
        }
        
        return validSymbols;
    }

    private void getTickerAll(List<String> sy) throws IOException, KeyManagementException, NoSuchAlgorithmException, KeyStoreException {

        Map<String, String> param = new HashMap<>();
        param.put("symbols", JSONArray.toJSONString(sy));
        param.put("windowSize", "1m");
        String retStr = HttpClientUtil.doHttpsGet(allTickerUrl, param, null);
        if (retStr != null && !retStr.equals("")) {
            // 检查返回的是否为JSON数组格式
            if (!retStr.trim().startsWith("[")) {
                // 解析错误信息
                try {
                    JSONObject errorObj = JSONObject.parseObject(retStr);
                    String errorMsg = errorObj.getString("msg");
                    logger.warn(this.engineName + " - API返回错误 [code={}]: {} | 请求的交易对: {}", errorObj.getInteger("code"), errorMsg, sy);
                } catch (Exception e) {
                    logger.warn(this.engineName + " - 返回数据格式错误，期望JSON数组但得到: {}", retStr.substring(0, Math.min(200, retStr.length())));
                }
                return;
            }

            JSONArray tickerArr = JSONArray.parseArray(retStr);
            if (tickerArr != null && tickerArr.size() > 0) {
                logger.info(this.engineName + " - 共获取 {} 组行情", tickerArr.size());
                for (int i = 0; i < tickerArr.size(); i++) {
                    JSONObject obj = tickerArr.getJSONObject(i);

                    String coinPair = obj.getString("symbol").toLowerCase();
                    CoinThumb thumb = this.getThumb(coinPair);
                    thumb.setPrice(obj.getBigDecimal("lastPrice"));
                    thumb.setHigh(obj.getBigDecimal("highPrice"));
                    thumb.setLow(obj.getBigDecimal("lowPrice"));
                    thumb.setLastUpdate(System.currentTimeMillis());
                }
                this.updateTime = System.currentTimeMillis();
            }

        } else {
            logger.info(this.engineName + " - 获取行情失败：{}", retStr);
        }
    }

    private CoinThumb getThumb(String pair) {
        if (!tickers.containsKey(pair)) {
            CoinThumb thumb = new CoinThumb();
            tickers.put(pair, thumb);
        }
        return tickers.get(pair);
    }

    @Override
    public boolean containsPair(String pair) {
        return tickers.containsKey(pair);
    }

    @Override
    public List<CoinThumb> thumbList() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public CoinThumb getCoinThumb(String pair) {
        if (mappingPair.containsKey(pair)) {
            pair = mappingPair.get(pair);
        }

        if (tickers.containsKey(pair)) {
            return tickers.get(pair);
        }

        return null;
    }

    @Override
    public Long getLastUpdateTime() {
        return updateTime;
    }

    @Override
    public boolean updateEngineUrl(String url) {
        this.allTickerUrl = url;
        return true;
    }

    @Override
    public Map<String, String> getAliasMapping() {
        return this.mappingPair;
    }

    @Override
    public int addAliasMapping(String name, String alias) {
        this.mappingPair.put(name, alias);
        return 0;
    }

    @Override
    public int removeAliasMapp(String name) {
        this.mappingPair.remove(name);
        return 0;
    }

    @Override
    public String getUrl() {
        return this.allTickerUrl;
    }
}
