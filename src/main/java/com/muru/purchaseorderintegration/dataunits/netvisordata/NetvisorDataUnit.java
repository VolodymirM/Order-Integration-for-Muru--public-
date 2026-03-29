package com.muru.purchaseorderintegration.dataunits.netvisordata;

public interface NetvisorDataUnit {

    // Each implementing class should have a constructor that takes (String xml)
    public String toPostiXml();

}