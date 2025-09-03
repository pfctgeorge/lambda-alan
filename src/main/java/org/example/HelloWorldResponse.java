package org.example;

import java.util.HashMap;
import java.util.Map;

public class HelloWorldResponse {

    private boolean isBase64Encoded = false;
    private int statusCode = 200;
    private Map<String, String> headers = new HashMap<>();
    private Map<String, Object> multiValueHeaders = new HashMap<>();
    private String body = "";

    public int getStatusCode() {
        return statusCode;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public Map<String, Object> getMultiValueHeaders() {
        return multiValueHeaders;
    }

    public String getBody() {
        return body;
    }

    public boolean isBase64Encoded() {
        return isBase64Encoded;
    }
}
