package com.example.bulletinboard.data.model;

public class Order {
    public final long id;
    public final long userId;
    public final String userName;
    public final double totalPrice;
    public final String status;
    public final String createdAt;

    public Order(long id, long userId, String userName, double totalPrice, String status, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = createdAt;
    }
}
