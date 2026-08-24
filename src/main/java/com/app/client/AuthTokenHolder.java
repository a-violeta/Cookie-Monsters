package com.app.client;

import org.springframework.stereotype.Component;

/*Holds the console's current JWT in memory between requests so
AuthTokenInterceptor can attach it to outgoing calls once the user logs in.*/

@Component
public class AuthTokenHolder {
    private volatile String token;
    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token = token;
    }
    public void clear() {
        this.token = null;
    }
}
