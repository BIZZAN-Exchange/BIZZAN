package com.bizzan.er.normal.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 机器人线程池配置
 * 统一管理所有交易机器人的执行线程,防止资源耗尽
 */
@Configuration
public class RobotThreadPoolConfig {
    private static final Logger logger = LoggerFactory.getLogger(RobotThreadPoolConfig.class);
    
    // 核心线程数: 根据CPU核心数和业务场景调整
    private static final int CORE_POOL_SIZE = Runtime.getRuntime().availableProcessors() * 2;
    
    // 最大线程数: 防止系统过载
    private static final int MAX_POOL_SIZE = 50;
    
    // 队列容量: 缓冲待执行任务
    private static final int QUEUE_CAPACITY = 100;
    
    // 线程空闲存活时间(秒)
    private static final long KEEP_ALIVE_TIME = 60L;
    
    /**
     * 创建机器人专用线程池
     * 
     * @return ThreadPoolExecutor
     */
    @Bean(name = "robotExecutor")
    public ThreadPoolExecutor robotExecutor() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
            CORE_POOL_SIZE,
            MAX_POOL_SIZE,
            KEEP_ALIVE_TIME,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(QUEUE_CAPACITY),
            new ThreadFactory() {
                private final AtomicInteger threadNumber = new AtomicInteger(1);
                
                @Override
                public Thread newThread(Runnable r) {
                    Thread thread = new Thread(r, "robot-worker-" + threadNumber.getAndIncrement());
                    thread.setDaemon(false);
                    thread.setPriority(Thread.NORM_PRIORITY);
                    thread.setUncaughtExceptionHandler((t, e) -> {
                        logger.error("机器人线程异常 - 线程名: {}, 错误: {}", t.getName(), e.getMessage(), e);
                    });
                    return thread;
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略: 调用者运行,保证任务不丢失
        );
        
        // 允许核心线程超时回收
        executor.allowCoreThreadTimeOut(true);
        
        logger.info("机器人线程池初始化完成 - 核心线程: {}, 最大线程: {}, 队列容量: {}", 
                   CORE_POOL_SIZE, MAX_POOL_SIZE, QUEUE_CAPACITY);
        
        return executor;
    }
}
