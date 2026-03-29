package com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.requests.netvisor.NetvisorRequest;

import jakarta.annotation.PostConstruct;

@Component
public class GetVendorList {

    @Autowired
    private NetvisorRequest netvisorRequest;

    private static final String RESOURCE = "getvendor.nv?changedsince=2000-01-01";

    @PostConstruct
    public void init() {
        netvisorRequest.setResource(RESOURCE);
    }

    public String get() {
        return netvisorRequest.makeGetRequest();
    }

}
