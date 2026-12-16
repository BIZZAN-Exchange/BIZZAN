package com.bizzan.er.market.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.alibaba.fastjson.JSONObject;
import com.bizzan.er.market.engine.MarketEngine;
import com.bizzan.er.market.engine.MarketEngineFactory;
import com.bizzan.er.market.entity.CoinThumb;
import com.bizzan.er.market.utils.MessageResult;
import com.bizzan.er.market.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class MarketController {
	private static final Logger logger = LoggerFactory.getLogger(MarketController.class);

	@Autowired
	private MarketEngineFactory marketEngineFactory;
	
	/**
	 * 获取交易对行情
	 * @param pair 交易对名称
	 * @return 行情信息
	 */
	@RequestMapping("thumb/{pair}")
    public MessageResult findThumb(@PathVariable String pair){
		// 验证交易对名称格式
		if (!SecurityUtils.isValidSymbol(pair)) {
			MessageResult mr = new MessageResult(400, "无效的交易对名称");
			return mr;
		}
		
		CoinThumb thumb = marketEngineFactory.getThumbByPair(pair);
		if(thumb != null) {
			MessageResult mr = new MessageResult(0,"success");
			mr.setData(thumb);
			return mr;
		}else {
			MessageResult mr = new MessageResult(500,"未发现交易对行情");
			return mr;
		}
    }
	
	/**
	 * 获取所有行情引擎状态
	 * @return
	 */
	@RequestMapping("status")
	public MessageResult status(){
		List<JSONObject> engineStatus = marketEngineFactory.engineStatus();
		MessageResult mr = new MessageResult(0,"success");
		mr.setData(engineStatus);
		return mr;
	}
	
	/**
	 * 更新行情获取URL
	 * @param market 行情引擎名称
	 * @param url 新的URL地址
	 * @return 操作结果
	 */
	@RequestMapping("updateUrl")
	public MessageResult updateEngineUrl(String market, String url) {
		// 验证市场名称
		if (!SecurityUtils.isValidSymbol(market)) {
			MessageResult mr = new MessageResult(400, "无效的市场名称");
			return mr;
		}
		
		// 验证URL安全性(防止SSRF攻击)
		String safeUrl = SecurityUtils.validateAndSanitizeUrl(url);
		if (safeUrl == null) {
			MessageResult mr = new MessageResult(400, "URL格式不正确或包含不安全地址");
			return mr;
		}
		
		// 检查是否为允许的域名
		if (!SecurityUtils.isAllowedDomain(safeUrl)) {
			MessageResult mr = new MessageResult(403, "不允许访问该域名，仅支持白名单内的行情源");
			return mr;
		}
		
		if(marketEngineFactory.containsEngine(market)) {
			MarketEngine engine = marketEngineFactory.getEngine(market);
			engine.updateEngineUrl(safeUrl);
			logger.info("行情引擎 {} URL已更新为: {}", market, safeUrl);
			MessageResult mr = new MessageResult(0, "更新成功（最新行情URL：" + safeUrl);
			return mr;
		}else {
			MessageResult mr = new MessageResult(500, "行情获取引擎不存在");
			return mr;
		}
	}
	
	/**
	 * 增加别名映射
	 * @param market 市场名称
	 * @param name 原始名称
	 * @param alias 别名
	 * @return 操作结果
	 */
	@RequestMapping("addMaping")
	public MessageResult addMapping(String market, String name, String alias) {
		// 验证参数
		if (!SecurityUtils.isValidSymbol(market) || !SecurityUtils.isValidSymbol(name) || !SecurityUtils.isValidSymbol(alias)) {
			MessageResult mr = new MessageResult(400, "参数格式不正确，只允许字母、数字、下划线和连字符");
			return mr;
		}
		
		if(marketEngineFactory.containsEngine(market)) {
			MarketEngine engine = marketEngineFactory.getEngine(market);
			engine.addAliasMapping(SecurityUtils.sanitizeInput(name), SecurityUtils.sanitizeInput(alias));
			MessageResult mr = new MessageResult(0, "新增/更新别名映射 > " + name + " - " + alias);
			return mr;
		}else {
			MessageResult mr = new MessageResult(500, "行情获取引擎不存在");
			return mr;
		}
	}
	
	/**
	 * 移除映射
	 * @param market 市场名称
	 * @param name 要移除的名称
	 * @return 操作结果
	 */
	@RequestMapping("removeMaping")
	public MessageResult addMapping(String market, String name) {
		// 验证参数
		if (!SecurityUtils.isValidSymbol(market) || !SecurityUtils.isValidSymbol(name)) {
			MessageResult mr = new MessageResult(400, "参数格式不正确");
			return mr;
		}
		
		if(marketEngineFactory.containsEngine(market)) {
			MarketEngine engine = marketEngineFactory.getEngine(market);
			engine.removeAliasMapp(SecurityUtils.sanitizeInput(name));
			MessageResult mr = new MessageResult(0, "移除别名映射 > " + name);
			return mr;
		}else {
			MessageResult mr = new MessageResult(500, "行情获取引擎不存在");
			return mr;
		}
	}
}
