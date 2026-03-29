package com.muru.purchaseorderintegration.requests.netvisor.productrequests;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.requests.netvisor.NetvisorRequest;

import jakarta.annotation.PostConstruct;

@Component
public class ExtendedProductList {
    
    @Autowired
    private NetvisorRequest netvisorRequest;

    private static final String RESOURCE = "extendedproductlist.nv";

    @PostConstruct
    protected void initResource() {
        netvisorRequest.setResource(RESOURCE);
    }

    public String get() {
        return netvisorRequest.makeGetRequest();
    }

}
