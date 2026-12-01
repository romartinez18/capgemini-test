package com.capgemini.test.code.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AsyncConfiguration {
    @Bean("notificationExecutor")
    ThreadPoolTaskExecutor notificationExecutor(
                                                 @Value("${notifications.pool-size:8}") int poolSize,
                                                 @Value("${notifications.queue-capacity:500}") int queueCapacity
                                                ) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
            executor.setCorePoolSize(poolSize);
            executor.setMaxPoolSize(poolSize);
            executor.setQueueCapacity(queueCapacity);
            executor.setThreadNamePrefix("notification-");
            executor.setWaitForTasksToCompleteOnShutdown(true);
            executor.initialize();
            
      return executor;
    }
}
