package com.example.bulletinboard.data.model;

public class Product {
    public final long id;
    public final String title;
    public final String description;
    public final double price;
    public final long categoryId;
    public final String categoryName;
    public final long authorId;
    public final String authorName;
    public final String status;
    public final String createdAt;

    public Product(long id, String title, String description, double price,
                   long categoryId, String categoryName,
                   long authorId, String authorName,
                   String status, String createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.authorId = authorId;
        this.authorName = authorName;
        this.status = status;
        this.createdAt = createdAt;
    }
}
