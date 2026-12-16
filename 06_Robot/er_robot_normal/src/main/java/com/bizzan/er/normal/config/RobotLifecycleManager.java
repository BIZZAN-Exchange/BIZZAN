package com.bizzan.er.normal.config;

import com.bizzan.er.normal.robot.ExchangeRobotFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 机器人生命周期管理器
 * 确保应用关闭时先停止所有机器人线程,再释放HTTP连接池等资源
 */
@Component
public class RobotLifecycleManager implements SmartLifecycle {
    
    private static final Logger logger = LoggerFactory.getLogger(RobotLifecycleManager.class);
    
    @Autowired(required = false)
    private ThreadPoolExecutor robotExecutor;
    
    @Autowired(required = false)
    private ExchangeRobotFactory exchangeRobotFactory;
    
    private volatile boolean running = false;
    
    /**
     * 启动时的回调
     */
    @Override
    public void start() {
        logger.info("🚀 机器人生命周期管理器已启动");
        running = true;
    }
    
    /**
     * 停止时的回调 - 关键逻辑
     * Spring容器关闭时会调用此方法,在ShutdownHook之前执行
     */
    @Override
    public void stop() {
        // 委托给stop(Runnable)方法处理
        stop(() -> {});
    }
    
    /**
     * 停止时的回调(带回调函数)
     * @param callback Spring容器提供的回调函数,必须在停止完成后调用
     */
    @Override
    public void stop(Runnable callback) {
        logger.info("🛑 正在停止机器人生命周期管理器...");
        running = false;
        
        try {
            // 1. 停止所有机器人
            if (exchangeRobotFactory != null) {
                try {
                    Map<String, ?> robotList = exchangeRobotFactory.getRobotList();
                    logger.info("发现 {} 个运行中的机器人,开始停止...", robotList.size());
                    
                    for (Map.Entry<String, ?> entry : robotList.entrySet()) {
                        String coinName = entry.getKey();
                        Object robot = entry.getValue();
                        
                        // 中断机器人线程
                        if (robot instanceof Thread) {
                            ((Thread) robot).interrupt();
                            logger.info("已中断机器人线程: {}", coinName);
                        }
                    }
                    
                    logger.info("所有机器人线程已中断");
                } catch (Exception e) {
                    logger.error("停止机器人失败: {}", e.getMessage(), e);
                }
            }
            
            // 2. 等待线程池中的任务完成(最多等待30秒)
            if (robotExecutor != null && !robotExecutor.isShutdown()) {
                logger.info("正在关闭机器人线程池...");
                robotExecutor.shutdown();
                
                try {
                    if (!robotExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                        logger.warn("线程池未能在30秒内完全关闭,强制关闭...");
                        robotExecutor.shutdownNow();
                    } else {
                        logger.info("机器人线程池已优雅关闭");
                    }
                } catch (InterruptedException e) {
                    logger.error("等待线程池关闭时被中断", e);
                    robotExecutor.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }
            
            logger.info("✅ 机器人生命周期管理器已停止");
        } finally {
            // 必须调用callback,通知Spring容器停止完成
            callback.run();
        }
    }
    
    /**
     * 是否正在运行
     */
    @Override
    public boolean isRunning() {
        return running;
    }
    
    /**
     * 设置生命周期阶段的优先级
     * 
     * 重要说明:
     * - getPhase()控制的是启动和停止的顺序
     * - 启动时: phase值小的先启动
     * - 停止时: phase值大的先停止(逆序)
     * 
     * 这里返回0(默认值),确保:
     * - 启动时与其他Bean正常顺序启动
     * - 停止时按正常逆序停止
     */
    @Override
    public int getPhase() {
        return 0; // 使用默认优先级,不影响启动顺序
    }
    
    /**
     * 是否在启动时自动运行
     */
    @Override
    public boolean isAutoStartup() {
        return true;
    }
}
