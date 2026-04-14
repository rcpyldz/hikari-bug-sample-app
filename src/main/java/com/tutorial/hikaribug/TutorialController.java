package com.tutorial.hikaribug;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TutorialController {

    private static final Logger log = LoggerFactory.getLogger(TutorialController.class);
    
    private final BuggyOfferService buggyOfferService;
    private final OfferRepository offerRepository;

    public TutorialController(BuggyOfferService buggyOfferService, OfferRepository offerRepository) {
        this.buggyOfferService = buggyOfferService;
        this.offerRepository = offerRepository;
    }

    // Endpoint to trigger the attack
    @GetMapping("/flood")
    public String flood() {
        log.info("Initiating flood! Sending 50 requests into the unbounded queue...");
        
        for (int i = 1; i <= 50; i++) {
            buggyOfferService.acceptOffer("FloodData-" + i);
        }
        
        return "Flood initiated! 50 tasks added to the unbounded LinkedBlockingQueue. Quick, immediately call /api/ping in another terminal!";
    }

    // Harmless endpoint that will crash during a flood
    @GetMapping("/ping")
    public String ping() {
        log.info("Ping endpoint called. Attempting to query DB count...");
        
        // Because of the flood, Tomcat cannot acquire a Hikari connection.
        // It will wait for 5 seconds (as per spring.datasource.hikari.connection-timeout=5000)
        // and then throw the infamous SqlExceptionHelper timeout error!
        long count = offerRepository.count();
        
        log.info("Ping successful! Count: {}", count);
        return "DB Ping successful! Current offer count: " + count;
    }
}
