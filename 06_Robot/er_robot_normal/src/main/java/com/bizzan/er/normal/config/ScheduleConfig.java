package com.bizzan.er.normal.config;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

/**
 * 定时任务配置
 * 为@Scheduled注解的方法提供专用的调度器
 */
@Configuration
public class ScheduleConfig implements SchedulingConfigurer {
    
    private static final Logger logger = LoggerFactory.getLogger(ScheduleConfig.class);
    
    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        // 使用ScheduledExecutorService作为定时任务的调度器
        taskRegistrar.setScheduler(taskScheduler());
        logger.info("定时任务调度器已配置 - 线程数: 4");
    }

    /**
     * 创建专用于定时任务的调度器
     * 注意: 不能使用ThreadPoolExecutor,必须使用ScheduledExecutorService
     */
    @Bean(destroyMethod = "shutdown")
    public ScheduledExecutorService taskScheduler() {
        return Executors.newScheduledThreadPool(4, r -> {
            Thread thread = new Thread(r, "scheduled-task-");
            thread.setDaemon(true); // 设置为守护线程
            return thread;
        });
    }
}
