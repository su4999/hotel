package com.hytrip.hotel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @Author: zhong
 * @CreateTime: 2025-01-23  16:28
 * @Description: TODO
 * @Version: 1.0
 */

@Configuration
public class ThreadPoolConfig {

    @Bean(name = "customTaskScheduler")
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(30);  // 核心线程数
        executor.setMaxPoolSize(30);  // 最大线程数
        executor.setQueueCapacity(100); // 队列容量
        executor.setThreadNamePrefix("DubailinkExecutor-");
        executor.initialize();
        return executor;
    }
}
