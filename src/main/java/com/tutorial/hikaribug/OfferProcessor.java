package com.tutorial.hikaribug;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OfferProcessor {

    private static final Logger log = LoggerFactory.getLogger(OfferProcessor.class);
    private final OfferRepository offerRepository;

    public OfferProcessor(OfferRepository offerRepository) {
        this.offerRepository = offerRepository;
    }

    // Notice we REMOVED @Transactional from the top-level orchestration method!
    public void processAndSave(String data) {
        log.info("[Processor] Starting processing WITHOUT holding a DB connection: {}", data);
        
        // 1. Simulated slow external WebService or socket call.
        // Because there is no @Transactional here, NO Hikari connection is checked out! 
        // Tomcat and the DB are fully free to serve other requests during these 4 seconds.
        try {
            Thread.sleep(4000); 
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 2. Only after parsing the slow network response do we quickly hit the DB.
        saveEntity(data);

        log.info("[Processor] Finished processing: {}", data);
    }

    // FIX #4: Isolate the @Transactional scope strictly around the fast Database operations.
    // The connection is acquired, the insert is run, and the connection is instantly released.
    @Transactional
    public void saveEntity(String data) {
        // Read count safely
        long currentCount = offerRepository.count();
        log.info("[Processor] DB count before save: {}", currentCount);

        OfferEntity entity = new OfferEntity();
        entity.setOfferData(data);
        offerRepository.save(entity);
    }
}
