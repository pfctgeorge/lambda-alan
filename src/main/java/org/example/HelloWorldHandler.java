package org.example;

import java.util.Map;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;

public class HelloWorldHandler implements RequestHandler<HelloWorldRequest, HelloWorldResponse> {

    private static final DynamoDbClient DYNAMO_DB_CLIENT = DynamoDbClient.builder().build();

    @Override
    public HelloWorldResponse handleRequest(HelloWorldRequest helloWorldRequest, Context context) {

        String loginToken = helloWorldRequest.getHeaders().get("Login-Token");
        int userId = this.authenticate(loginToken);
        String connectionId = helloWorldRequest.getRequestContext().get("connectionId").toString();
        PutItemRequest putItemRequest = PutItemRequest.builder()
                .tableName("UserConnection-alan")
                .item(Map.of(
                        "UserId", AttributeValue.builder()
                                .s(String.valueOf(userId))
                                .build(),
                        "ConnectionId", AttributeValue.builder()
                                .s(connectionId)
                                .build()))
                .build();
        DYNAMO_DB_CLIENT.putItem(putItemRequest);

        return new HelloWorldResponse();
    }

    private int authenticate(String loginToken) {
        if ("123456".equals(loginToken)) {
            return 1;
        } else {
            return 2;
        }

    }
}
