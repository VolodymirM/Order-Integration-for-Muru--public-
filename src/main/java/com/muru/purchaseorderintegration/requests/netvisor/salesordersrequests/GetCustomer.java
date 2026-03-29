package com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.requests.netvisor.NetvisorRequest;

@Component
public class GetCustomer {

    @Autowired
    private NetvisorRequest netvisorRequest;

    private static final String RESOURCE = "getcustomer.nv";

    public String get(Integer netvisorKey) {
        netvisorRequest.setResource(RESOURCE + "?id=" + netvisorKey.toString());
        return netvisorRequest.makeGetRequest();
    }

}
