package com.muru.purchaseorderintegration.configurations;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("posti")
public class PostiConfig {
    
    private String authorizationurl;
    private String username;
    private String password;
    private String url;

    public String getAuthorizationUrl() { return authorizationurl; }
    public void setAuthorizationUrl(String authorizationurl) { this.authorizationurl = authorizationurl; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
