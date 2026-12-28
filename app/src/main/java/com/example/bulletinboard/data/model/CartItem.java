package com.example.bulletinboard.data.model;

public class CartItem {
    public final long id;
    public final long productId;
    public final String title;
    public final double price;
    public final int quantity;

    public CartItem(long id, long productId, String title, double price, int quantity) {
        this.id = id;
        this.productId = productId;
        this.title = title;
        this.price = price;
        this.quantity = quantity;
    }
}
