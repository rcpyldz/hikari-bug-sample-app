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

    // By placing @Transactional here (in a separate injected bean), 
    // Spring AOP successfully proxies the method and keeps the transaction open!
    @Transactional
    public void processAndSave(String data) {
        log.info("[Processor] Starting DB transaction for: {}", data);
        
        // 1. Initial SELECT acquiring the connection safely from Hikari
        long currentCount = offerRepository.count();

        // 2. Simulated slow external WebService or socket call. 
        // This thread now holds 1 Hikari connection completely hostage for 4 seconds!
        try {
            Thread.sleep(4000); 
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 3. Save to DB
        OfferEntity entity = new OfferEntity();
        entity.setOfferData(data);
        offerRepository.save(entity);

        log.info("[Processor] Finished processing: {}", data);
    }
}
