package com.example.bulletinboard.data.model;

import androidx.annotation.NonNull;

public class Category {
    public final long id;
    public final String name;

    public Category(long id, String name) {
        this.id = id;
        this.name = name;
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
