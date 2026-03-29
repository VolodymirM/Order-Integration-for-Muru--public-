package com.muru.purchaseorderintegration.configurations;

import java.nio.charset.StandardCharsets;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("netvisor")
public class NetvisorConfig {

    private String url;
    private String sender;
    private String customerId;
    private String customerKey;
    private String partnerId;
    private String partnerKey;
    private String organisationId;
    private String language;
    
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getSender() { return sender; }
    
    public void setSender(String sender) {
        try {
            this.sender = new String(sender.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
        } catch (Exception e) {
            this.sender = sender;
        }
    }
    
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getCustomerKey() { return customerKey; }
    public void setCustomerKey(String customerKey) { this.customerKey = customerKey; }
    public String getPartnerId() { return partnerId; }
    public void setPartnerId(String partnerId) { this.partnerId = partnerId; }
    public String getPartnerKey() { return partnerKey; }
    public void setPartnerKey(String partnerKey) { this.partnerKey = partnerKey; }
    public String getOrganisationId() { return organisationId; }
    public void setOrganisationId(String organisationId) { this.organisationId = organisationId; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
}
