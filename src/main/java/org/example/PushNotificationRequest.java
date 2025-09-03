package org.example;

public class PushNotificationRequest {
    int userId;
    String message;

    public int getUserId() {
        return userId;
    }

    public String getMessage() {
        return message;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
