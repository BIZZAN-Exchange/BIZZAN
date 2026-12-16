package com.bizzan.er.normal.robot;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.web.client.RestTemplate;

import com.bizzan.er.normal.entity.RobotParams;
import com.bizzan.er.normal.service.CustomRobotKlineService;
import com.bizzan.er.normal.service.RobotParamService;

public interface ExchangeRobot{
	//设置机器人需要操作的交易所地址
    String EXCHANGE_GATE_WAY = "http://172.18.228.1:8801";
	
	/**
	 * 获取外部价格
	 * @return
	 */
    BigDecimal getOuterPrice();
	
	/**
	 * 获取机器人参数
	 * @return
	 */
    RobotParams getRobotParams();
	
	/**
	 * 设置机器人参数
	 * @param params
	 */
    void setRobotParams(RobotParams params);
	
	void setPlateSymbol(String symbol);
	
	/**
	 * 更新机器人参数
	 * @param params
	 */
    void updateRobotParams(RobotParams params);
	
	void startRobot();
	
	void stopRobot();
	
	void setRobotParamSevice(RobotParamService service);
	
	void setRestTemplate(RestTemplate rest);
	
	Instant getLastSendOrderTime();
	
	void setCustomRobotKlineService(CustomRobotKlineService service); // 控盘机器人专用
	
	boolean reloadCustomRobotKline(); // 重载k线数据，控盘机器人专用

	void interrupt();

	boolean isRunning();

	void setRobotStrategy(int strategy, String flowPair, BigDecimal flowPercent);
}
