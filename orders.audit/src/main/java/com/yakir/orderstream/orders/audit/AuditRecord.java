package com.yakir.orderstream.orders.audit;

import com.yakir.orderstream.orders.common.Topics;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;


@Document
public class AuditRecord {

    @Id
    private String id;

    private Action action;

    private String orderId;
    private String userId;
    private Instant time;

    public AuditRecord() {
    }


    public AuditRecord(Action action, String orderId, String userId) {
        this.action = action;
        this.orderId = orderId;
        this.userId = userId;
        this.time = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Instant getTime() {
        return time;
    }

    public void setTime(Instant time) {
        this.time = time;
    }
}


