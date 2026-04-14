package com.tutorial.hikaribug;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class AsyncConfig {

    @Bean(name = "customerOfferExecutor")
    public Executor customerOfferExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // Sane thread scaling
        executor.setCorePoolSize(5); 
        executor.setMaxPoolSize(10); 
        
        // FIX #1: Bounded queue prevents OOM and limits the number of tasks that can pile up!
        executor.setQueueCapacity(25); 
        
        executor.setThreadNamePrefix("offer-thread-");
        
        // FIX #2: CallerRunsPolicy means if the queue is full, the incoming Tomcat HTTP thread 
        // processes the task itself. This acts as a natural backpressure mechanism!
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        executor.initialize();
        return executor;
    }
}
