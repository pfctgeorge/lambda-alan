package org.example;

import java.net.URI;
import java.util.List;
import java.util.Map;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.apigatewaymanagementapi.ApiGatewayManagementApiClient;
import software.amazon.awssdk.services.apigatewaymanagementapi.model.GoneException;
import software.amazon.awssdk.services.apigatewaymanagementapi.model.PostToConnectionRequest;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ComparisonOperator;
import software.amazon.awssdk.services.dynamodb.model.Condition;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;

public class PushNotificationHandler implements RequestHandler<SQSEvent, Void> {
    private static final DynamoDbClient DYNAMO_DB_CLIENT = DynamoDbClient.builder().build();
    private static final ApiGatewayManagementApiClient API_GATEWAY_MANAGEMENT_API_CLIENT =
            ApiGatewayManagementApiClient.builder()
                    .endpointOverride(URI.create("https://5ia2nb7mol.execute-api.us-east-1.amazonaws.com/production/"))
                    .build();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    @Override
    public Void handleRequest(SQSEvent sqsEvent, Context context) {
        sqsEvent.getRecords().forEach((message) -> {
            try {
                PushNotificationRequest pushNotificationRequest = OBJECT_MAPPER.readValue(
                        message.getBody(),
                        PushNotificationRequest.class);
                QueryRequest queryRequest = QueryRequest.builder()
                        .tableName("UserConnection-alan")
                        .keyConditions(Map.of("UserId", Condition.builder()
                                .attributeValueList(List.of(AttributeValue.builder()
                                                                    .s(String.valueOf(pushNotificationRequest.getUserId()))
                                                                    .build()))
                                .comparisonOperator(ComparisonOperator.EQ)
                                .build())
                        )
                        .build();
                QueryResponse queryResponse = DYNAMO_DB_CLIENT.query(queryRequest);
                for (var item : queryResponse.items()) {
                    String userId = item.get("UserId").s();
                    String connectionId = item.get("ConnectionId").s();
                    PostToConnectionRequest postToConnectionRequest = PostToConnectionRequest.builder()
                            .connectionId(connectionId)
                            .data(SdkBytes.fromUtf8String(pushNotificationRequest.getMessage()))
                            .build();
                    try {
                        API_GATEWAY_MANAGEMENT_API_CLIENT.postToConnection(postToConnectionRequest);
                    } catch (GoneException goneException) {
                        DeleteItemRequest deleteItemRequest = DeleteItemRequest.builder()
                                .tableName("UserConnection-alan")
                                .key(Map.of(
                                        "UserId", AttributeValue.builder().s(userId).build(),
                                        "ConnectionId", AttributeValue.builder().s(connectionId).build()))
                                .build();
                        DYNAMO_DB_CLIENT.deleteItem(deleteItemRequest);
                    }

                }
            } catch (Exception exception) {
                System.out.println("Exception: " + exception.getMessage());
                exception.printStackTrace();
            }
        });
        return null;
    }
}
