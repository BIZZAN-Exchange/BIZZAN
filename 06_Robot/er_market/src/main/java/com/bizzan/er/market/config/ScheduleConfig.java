package com.bizzan.er.market.config;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class ScheduleConfig implements SchedulingConfigurer {
    private static final Logger logger = LoggerFactory.getLogger(ScheduleConfig.class);

    // 根据实际定时任务数量调整（当前3个活跃任务）
    private static final int CORE_POOL_SIZE = 3;
    private static final String THREAD_NAME_PREFIX = "market-sync-";

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        taskRegistrar.setScheduler(taskExecutor());
    }

    @Bean(destroyMethod = "shutdown")
    public ScheduledThreadPoolExecutor taskExecutor() {
        // 创建自定义线程池，便于问题排查和监控
        ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(
                CORE_POOL_SIZE,
                new ThreadFactory() {
                    private final AtomicInteger threadNumber = new AtomicInteger(1);

                    @Override
                    public Thread newThread(Runnable r) {
                        Thread thread = new Thread(r, THREAD_NAME_PREFIX + threadNumber.getAndIncrement());
                        thread.setDaemon(false);
                        thread.setPriority(Thread.NORM_PRIORITY);
                        return thread;
                    }
                }
        );

        // 设置线程池关闭时等待任务完成
        executor.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
        executor.setContinueExistingPeriodicTasksAfterShutdownPolicy(false);

        logger.info("行情同步线程池初始化完成 - 核心线程数: {}", CORE_POOL_SIZE);

        return executor;
    }
}
