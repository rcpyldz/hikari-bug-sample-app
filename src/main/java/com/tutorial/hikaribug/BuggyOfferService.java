package com.tutorial.hikaribug;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class BuggyOfferService {

    private static final Logger log = LoggerFactory.getLogger(BuggyOfferService.class);

    private ThreadPoolExecutor executor;
    private final OfferProcessor offerProcessor;

    public BuggyOfferService(OfferProcessor offerProcessor) {
        this.offerProcessor = offerProcessor;
    }

    @PostConstruct
    void init() {
        // BUG #1: Fixed thread pool size larger than DB connections (20 vs 2 Hikari connections)
        // BUG #2: Unbounded LinkedBlockingQueue - tasks can queue infinitely!
        executor = new ThreadPoolExecutor(
            20, 
            20, 
            0, 
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(), 
            new ThreadFactory() {
                private final AtomicInteger count = new AtomicInteger(1);
                @Override
                public Thread newThread(Runnable r) {
                    return new Thread(r, "customer-offer-" + count.getAndIncrement());
                }
            }
        );
    }

    public void acceptOffer(String data) {
        CompletableFuture.runAsync(() -> {
            try {
                // Calling the external bean, so Spring AOP intercepts and starts the transaction!
                offerProcessor.processAndSave(data);
            } catch (Exception e) {
                log.error("Error processing offer", e);
            }
        }, executor);
    }
}
