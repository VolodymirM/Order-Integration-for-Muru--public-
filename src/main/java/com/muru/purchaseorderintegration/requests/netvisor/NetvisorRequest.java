package com.muru.purchaseorderintegration.requests.netvisor;

import java.io.IOException;
import java.nio.charset.Charset;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.configurations.NetvisorConfig;

@Component
@Scope("prototype")
public class NetvisorRequest {

    @Autowired
    private NetvisorConfig netvisorConfig;

    private String resource;
    private long timestampUnix;
    private String timestamp;
    private String transactionId;
    private String macSource;
    private String mac;

    private static final Charset NETVISOR_CHARSET = Charset.forName("ISO-8859-15");

    private void calculateTimestampUnix() {
        this.timestampUnix = System.currentTimeMillis() / 1000L;
    }

    private void calculateTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        this.timestamp = sdf.format(new Date());
    }

    private void calculateTransactionId() {
        this.transactionId = UUID.randomUUID().toString();
    }

    private void calculateMacSource() {
        String fullUrl = netvisorConfig.getUrl() + resource;

        this.macSource = String.join("&",
                fullUrl,
                netvisorConfig.getSender(),
                netvisorConfig.getCustomerId(),
                timestamp,
                netvisorConfig.getLanguage(),
                netvisorConfig.getOrganisationId(),
                transactionId,
                String.valueOf(timestampUnix),
                netvisorConfig.getCustomerKey(),
                netvisorConfig.getPartnerKey()
        );
    }

    private void calculateMac() {
        try {
            String secret = netvisorConfig.getCustomerKey() + "&" + netvisorConfig.getPartnerKey();
            Mac hmac = Mac.getInstance("HmacSHA256");
            
            SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(NETVISOR_CHARSET), "HmacSHA256");
            hmac.init(secretKey);

            byte[] hash = hmac.doFinal(macSource.getBytes(NETVISOR_CHARSET));
            this.mac = bytesToHex(hash).toUpperCase();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Error calculating MAC", e);
        }
    }

    private void prepareRequest() {
        calculateTimestampUnix();
        calculateTimestamp();
        calculateTransactionId();
        calculateMacSource();
        calculateMac();
    }

    public String makeGetRequest() {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            prepareRequest();

            HttpGet get = new HttpGet(netvisorConfig.getUrl() + resource);
            addCommonHeaders(get);

            HttpResponse response = client.execute(get);
            return EntityUtils.toString(response.getEntity(), NETVISOR_CHARSET);
        } catch (IOException e) {
            System.err.println("Error during GET request: " + e.getMessage());
            return "HTTP GET request failed";
        }
    }

    public String makePostRequest(String body) {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            prepareRequest();

            HttpPost post = new HttpPost(netvisorConfig.getUrl() + resource);
            addCommonHeaders(post);

            post.setEntity(new StringEntity(body, NETVISOR_CHARSET));

            HttpResponse response = client.execute(post);
            return EntityUtils.toString(response.getEntity(), NETVISOR_CHARSET);
        } catch (IOException e) {
            System.err.println("Error during POST request: " + e.getMessage());
            return "HTTP POST request failed";
        }
    }

    private void addCommonHeaders(org.apache.http.client.methods.HttpRequestBase request) {
        request.setHeader(new BasicHeader("Content-Type", "text/plain; charset=ISO-8859-15"));
        request.setHeader(new BasicHeader("X-Netvisor-Authentication-Sender", netvisorConfig.getSender()));
        request.setHeader(new BasicHeader("X-Netvisor-Authentication-CustomerId", netvisorConfig.getCustomerId()));
        request.setHeader(new BasicHeader("X-Netvisor-Authentication-PartnerId", netvisorConfig.getPartnerId()));
        request.setHeader(new BasicHeader("X-Netvisor-Authentication-Timestamp", timestamp));
        request.setHeader(new BasicHeader("X-Netvisor-Authentication-TimestampUnix", String.valueOf(timestampUnix)));
        request.setHeader(new BasicHeader("X-Netvisor-Authentication-TransactionId", transactionId));
        request.setHeader(new BasicHeader("X-Netvisor-Interface-Language", netvisorConfig.getLanguage()));
        request.setHeader(new BasicHeader("X-Netvisor-Organisation-ID", netvisorConfig.getOrganisationId()));
        request.setHeader(new BasicHeader("X-Netvisor-Authentication-MAC", mac));
        request.setHeader(new BasicHeader("X-Netvisor-Authentication-MACHashCalculationAlgorithm", "HMACSHA256"));
        request.setHeader(new BasicHeader("X-Netvisor-Authentication-UseHTTPResponseStatusCodes", "1"));
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes)
            sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public void setResource(String resource) {
        this.resource = resource;
    }
}
