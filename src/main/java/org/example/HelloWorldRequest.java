package org.example;

import java.util.Map;

public class HelloWorldRequest {
    Map<String, String> queryStringParameters;
    Map<String, String> headers;
    Map<String, Object> requestContext;

    public Map<String, Object> getRequestContext() {
        return requestContext;
    }

    public void setRequestContext(Map<String, Object> requestContext) {
        this.requestContext = requestContext;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public Map<String, String> getQueryStringParameters() {
        return queryStringParameters;
    }

    public void setQueryStringParameters(Map<String, String> queryStringParameters) {
        this.queryStringParameters = queryStringParameters;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }
}

