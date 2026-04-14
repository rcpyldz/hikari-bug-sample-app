package com.tutorial.hikaribug;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class OfferEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String offerData;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getOfferData() { return offerData; }
    public void setOfferData(String offerData) { this.offerData = offerData; }
}
