package com.yakir.orderstream.orders.api.models;

public class MessageResponse {

    private String message;



    public MessageResponse(String orderStatusUpdatedSuccessfully) {
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
