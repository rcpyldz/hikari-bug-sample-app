package com.tutorial.hikaribug;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Service
public class BuggyOfferService { // Kept name for diff history

    private static final Logger log = LoggerFactory.getLogger(BuggyOfferService.class);

    private final Executor executor;
    private final OfferProcessor offerProcessor;

    // FIX #3: Inject the Spring Managed Executor. 
    // We completely removed the dangerous @PostConstruct manual ThreadPoolExecutor block!
    public BuggyOfferService(@Qualifier("customerOfferExecutor") Executor executor, OfferProcessor offerProcessor) {
        this.executor = executor;
        this.offerProcessor = offerProcessor;
    }

    public void acceptOffer(String data) {
        CompletableFuture.runAsync(() -> {
            try {
                offerProcessor.processAndSave(data);
            } catch (Exception e) {
                log.error("Error processing offer", e);
            }
        }, executor);
    }
}
