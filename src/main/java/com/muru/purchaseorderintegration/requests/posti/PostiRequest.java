package com.muru.purchaseorderintegration.requests.posti;

import java.io.IOException;

import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muru.purchaseorderintegration.configurations.PostiConfig;

@Component
@Scope("prototype")
public class PostiRequest {

    @Autowired
    private PostiConfig postiConfig;

    private String resource;
    private String accessToken;

    @SuppressWarnings("CallToPrintStackTrace")
    private void makeAuthorizationRequest() {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(postiConfig.getAuthorizationUrl());
            post.setHeader("Content-Type", "application/x-www-form-urlencoded");
            post.setHeader("Accept", "application/json");
            post.setHeader("User-Agent", "PostmanRuntime/7.45.0");

            String auth = postiConfig.getUsername() + ":" + postiConfig.getPassword();
            byte[] encodedAuth = java.util.Base64.getEncoder().encode(auth.getBytes());
            String authHeader = "Basic " + new String(encodedAuth);
            post.setHeader("Authorization", authHeader);

            post.setEntity(new org.apache.http.entity.StringEntity(""));

            HttpResponse response = client.execute(post);
            String responseBody = EntityUtils.toString(response.getEntity());

            ObjectMapper mapper = new ObjectMapper();
            this.accessToken = mapper.readTree(responseBody).get("access_token").asText();
        } catch (IOException e) {
            this.accessToken = "";
            e.printStackTrace();
        }
    }

    public String makeGetRequest() {
        makeAuthorizationRequest();

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet get = new HttpGet(postiConfig.getUrl() + resource);
            get.setHeader("Authorization", "Bearer " + accessToken);
            get.setHeader("Accept", "*/*");
            get.setHeader("User-Agent", "PostmanRuntime/7.45.0");
            get.setHeader("Connection", "keep-alive");
            get.setHeader("Accept-Encoding", "gzip, deflate, br");
            get.setHeader("Content-Type", "application/xml; charset=UTF-8");

            HttpResponse response = client.execute(get);
            
            return response.getEntity() != null ? EntityUtils.toString(response.getEntity(), "UTF-8") : "";
        } catch (IOException | IllegalStateException e) {
            System.err.println("Error during GET request: " + e.getMessage());
            return "Http GET request failed";
        }
    }

    public String makePostRequest(String body) {
        try {
            makeAuthorizationRequest();
            
            try (CloseableHttpClient client = HttpClients.createDefault()) {
                HttpPost post = new HttpPost(postiConfig.getUrl() + resource);
                
                post.setHeader("Authorization", "Bearer " + accessToken);
                post.setHeader("Content-Type", "application/xml; charset=UTF-8");
                post.setHeader("Accept", "application/xml");
                post.setHeader("User-Agent", "PostmanRuntime/7.45.0");
                post.setHeader("Connection", "keep-alive");
                post.setHeader("Accept-Encoding", "gzip, deflate, br");

                post.setEntity(new org.apache.http.entity.StringEntity(body, "UTF-8"));

                HttpResponse response = client.execute(post);
                String responseBody = EntityUtils.toString(response.getEntity(), "UTF-8");

                return responseBody != null ? responseBody : "";
            }
        } catch (IOException | IllegalStateException e) {
            System.err.println("Error during POST request: " + e.getMessage());
            return "Http POST request failed";
        }
    }

    public void setResource(String resource) {this.resource = resource;}
}
