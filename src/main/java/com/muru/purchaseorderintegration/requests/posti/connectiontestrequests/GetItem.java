package com.muru.purchaseorderintegration.requests.posti.connectiontestrequests;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.requests.posti.PostiRequest;

import jakarta.annotation.PostConstruct;

@Component
public class GetItem {

    @Autowired
    private PostiRequest postiRequest;

    private static final String RESOURCE = "/items/v1";

    @PostConstruct
    protected void initResource() {
        postiRequest.setResource(RESOURCE);
    }

    public String get() {
        return postiRequest.makeGetRequest();
    }
}
