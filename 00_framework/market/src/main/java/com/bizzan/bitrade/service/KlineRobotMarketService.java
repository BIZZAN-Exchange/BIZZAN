package com.bizzan.bitrade.service;

import com.bizzan.bitrade.entity.KLine;
import com.bizzan.bitrade.entity.Symbol;

import java.util.List;

public interface KlineRobotMarketService {


    void saveKLine(String symbol, KLine kLine);

    /**
     * 获取K最近一条K线的时间
     * @param symbol
     * @param period
     * @return
     */
    long findMaxTimestamp(String symbol, String period);

    List<Symbol> findAllSymbol();

    void addSymbol(Symbol symbol);

    void deleteAll(String symbol);
}
