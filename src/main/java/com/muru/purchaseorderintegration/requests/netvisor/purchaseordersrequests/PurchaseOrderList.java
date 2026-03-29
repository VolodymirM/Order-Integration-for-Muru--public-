package com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.requests.netvisor.NetvisorRequest;

import jakarta.annotation.PostConstruct;

@Component
public class PurchaseOrderList {

    @Autowired
    private NetvisorRequest netvisorRequest;

    private static final String RESOURCE = "purchaseorderlist.nv";

    @PostConstruct
    protected void initResource() {
        netvisorRequest.setResource(RESOURCE);
    }

    public String get() {
        return netvisorRequest.makeGetRequest();
    }

}
