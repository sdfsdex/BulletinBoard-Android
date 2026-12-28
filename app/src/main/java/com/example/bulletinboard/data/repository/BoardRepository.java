package com.example.bulletinboard.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;

import com.example.bulletinboard.data.db.AppDatabaseHelper;
import com.example.bulletinboard.data.model.CartItem;
import com.example.bulletinboard.data.model.Category;
import com.example.bulletinboard.data.model.Order;
import com.example.bulletinboard.data.model.Product;
import com.example.bulletinboard.data.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BoardRepository {
    public interface Callback<T> {
        void onResult(T result);
    }

    private final AppDatabaseHelper dbHelper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public BoardRepository(Context context) {
        this.dbHelper = AppDatabaseHelper.getInstance(context);
    }

    private <T> void runAsync(RunnableWithResult<T> task, Callback<T> callback) {
        executor.execute(() -> {
            T result = task.run();
            if (callback != null) {
                mainHandler.post(() -> callback.onResult(result));
            }
        });
    }

    private interface RunnableWithResult<T> {
        T run();
    }

    // ---------- USERS ----------
    public void login(String login, String password, Callback<User> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor c = db.rawQuery(
                    "SELECT id, login, full_name, role FROM users WHERE login = ? AND password = ?",
                    new String[]{login, password})) {
                if (c.moveToFirst()) {
                    return new User(c.getLong(0), c.getString(1), c.getString(2), c.getString(3));
                }
            }
            return null;
        }, callback);
    }

    public void register(String login, String password, String fullName, Callback<User> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("login", login);
            cv.put("password", password);
            cv.put("full_name", fullName.isEmpty() ? login : fullName);
            cv.put("role", "client");
            long id = db.insert("users", null, cv);
            if (id == -1) return null;
            return new User(id, login, fullName.isEmpty() ? login : fullName, "client");
        }, callback);
    }

    // ---------- CATEGORIES ----------
    public void getCategories(Callback<List<Category>> callback) {
        runAsync(() -> {
            List<Category> list = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor c = db.rawQuery("SELECT id, name FROM categories ORDER BY name ASC", null)) {
                while (c.moveToNext()) {
                    list.add(new Category(c.getLong(0), c.getString(1)));
                }
            }
            return list;
        }, callback);
    }

    public void addCategory(String name, Callback<Boolean> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("name", name);
            return db.insert("categories", null, cv) != -1;
        }, callback);
    }

    public void deleteCategory(long categoryId, Callback<Boolean> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            return db.delete("categories", "id = ?", new String[]{String.valueOf(categoryId)}) > 0;
        }, callback);
    }

    // ---------- PRODUCTS ----------
    public void getProducts(long categoryId, String query, Callback<List<Product>> callback) {
        runAsync(() -> {
            List<Product> list = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            StringBuilder sql = new StringBuilder(
                    "SELECT p.id, p.title, p.description, p.price, p.category_id, c.name, " +
                    "p.author_id, u.full_name, p.status, p.created_at " +
                    "FROM products p " +
                    "JOIN categories c ON p.category_id = c.id " +
                    "JOIN users u ON p.author_id = u.id " +
                    "WHERE p.status = 'active'");
            List<String> args = new ArrayList<>();
            if (categoryId > 0) {
                sql.append(" AND p.category_id = ?");
                args.add(String.valueOf(categoryId));
            }
            if (query != null && !query.trim().isEmpty()) {
                sql.append(" AND (p.title LIKE ? OR p.description LIKE ?)");
                String like = "%" + query.trim() + "%";
                args.add(like);
                args.add(like);
            }
            sql.append(" ORDER BY p.id DESC");
            try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
                while (c.moveToNext()) {
                    list.add(readProduct(c));
                }
            }
            return list;
        }, callback);
    }

    public void getProductById(long productId, Callback<Product> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor c = db.rawQuery(
                    "SELECT p.id, p.title, p.description, p.price, p.category_id, c.name, " +
                    "p.author_id, u.full_name, p.status, p.created_at " +
                    "FROM products p " +
                    "JOIN categories c ON p.category_id = c.id " +
                    "JOIN users u ON p.author_id = u.id " +
                    "WHERE p.id = ?",
                    new String[]{String.valueOf(productId)})) {
                if (c.moveToFirst()) return readProduct(c);
            }
            return null;
        }, callback);
    }

    public void addProduct(String title, String desc, double price, long categoryId, long authorId, Callback<Long> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("title", title);
            cv.put("description", desc);
            cv.put("price", price);
            cv.put("category_id", categoryId);
            cv.put("author_id", authorId);
            cv.put("status", "active");
            return db.insert("products", null, cv);
        }, callback);
    }

    public void deleteProduct(long productId, Callback<Boolean> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            return db.delete("products", "id = ?", new String[]{String.valueOf(productId)}) > 0;
        }, callback);
    }

    private Product readProduct(Cursor c) {
        return new Product(
                c.getLong(0), c.getString(1), c.getString(2), c.getDouble(3),
                c.getLong(4), c.getString(5), c.getLong(6), c.getString(7),
                c.getString(8), c.getString(9)
        );
    }

    // ---------- CART ----------
    public void getCartItems(long userId, Callback<List<CartItem>> callback) {
        runAsync(() -> {
            List<CartItem> list = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor c = db.rawQuery(
                    "SELECT ci.id, ci.product_id, p.title, p.price, ci.quantity " +
                    "FROM cart ci JOIN products p ON ci.product_id = p.id " +
                    "WHERE ci.user_id = ? ORDER BY ci.id DESC",
                    new String[]{String.valueOf(userId)})) {
                while (c.moveToNext()) {
                    list.add(new CartItem(c.getLong(0), c.getLong(1), c.getString(2), c.getDouble(3), c.getInt(4)));
                }
            }
            return list;
        }, callback);
    }

    public void addToCart(long userId, long productId, Callback<Boolean> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            try (Cursor c = db.rawQuery(
                    "SELECT id, quantity FROM cart WHERE user_id = ? AND product_id = ?",
                    new String[]{String.valueOf(userId), String.valueOf(productId)})) {
                if (c.moveToFirst()) {
                    long cartId = c.getLong(0);
                    int qty = c.getInt(1) + 1;
                    ContentValues cv = new ContentValues();
                    cv.put("quantity", qty);
                    return db.update("cart", cv, "id = ?", new String[]{String.valueOf(cartId)}) > 0;
                }
            }
            ContentValues cv = new ContentValues();
            cv.put("user_id", userId);
            cv.put("product_id", productId);
            cv.put("quantity", 1);
            return db.insert("cart", null, cv) != -1;
        }, callback);
    }

    public void updateCartQuantity(long cartId, int newQty, Callback<Boolean> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            if (newQty <= 0) {
                return db.delete("cart", "id = ?", new String[]{String.valueOf(cartId)}) > 0;
            }
            ContentValues cv = new ContentValues();
            cv.put("quantity", newQty);
            return db.update("cart", cv, "id = ?", new String[]{String.valueOf(cartId)}) > 0;
        }, callback);
    }

    // ---------- ORDERS ----------
    public void createOrderFromCart(long userId, Callback<Long> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.beginTransaction();
            try {
                List<CartItem> items = new ArrayList<>();
                double total = 0;
                try (Cursor c = db.rawQuery(
                        "SELECT ci.id, ci.product_id, p.title, p.price, ci.quantity " +
                        "FROM cart ci JOIN products p ON ci.product_id = p.id " +
                        "WHERE ci.user_id = ?",
                        new String[]{String.valueOf(userId)})) {
                    while (c.moveToNext()) {
                        CartItem item = new CartItem(c.getLong(0), c.getLong(1), c.getString(2), c.getDouble(3), c.getInt(4));
                        items.add(item);
                        total += item.price * item.quantity;
                    }
                }
                if (items.isEmpty()) return -1L;

                ContentValues orderCv = new ContentValues();
                orderCv.put("user_id", userId);
                orderCv.put("total_price", total);
                orderCv.put("status", "new");
                long orderId = db.insert("orders", null, orderCv);

                for (CartItem item : items) {
                    ContentValues itemCv = new ContentValues();
                    itemCv.put("order_id", orderId);
                    itemCv.put("product_id", item.productId);
                    itemCv.put("quantity", item.quantity);
                    itemCv.put("price_at_order", item.price);
                    db.insert("order_items", null, itemCv);
                }

                db.delete("cart", "user_id = ?", new String[]{String.valueOf(userId)});
                db.setTransactionSuccessful();
                return orderId;
            } finally {
                db.endTransaction();
            }
        }, callback);
    }

    public void getOrdersByUser(long userId, Callback<List<Order>> callback) {
        runAsync(() -> {
            List<Order> list = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor c = db.rawQuery(
                    "SELECT o.id, o.user_id, u.full_name, o.total_price, o.status, o.created_at " +
                    "FROM orders o JOIN users u ON o.user_id = u.id " +
                    "WHERE o.user_id = ? ORDER BY o.id DESC",
                    new String[]{String.valueOf(userId)})) {
                while (c.moveToNext()) {
                    list.add(new Order(c.getLong(0), c.getLong(1), c.getString(2), c.getDouble(3), c.getString(4), c.getString(5)));
                }
            }
            return list;
        }, callback);
    }

    public void getAllOrders(Callback<List<Order>> callback) {
        runAsync(() -> {
            List<Order> list = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor c = db.rawQuery(
                    "SELECT o.id, o.user_id, u.full_name, o.total_price, o.status, o.created_at " +
                    "FROM orders o JOIN users u ON o.user_id = u.id " +
                    "ORDER BY o.id DESC", null)) {
                while (c.moveToNext()) {
                    list.add(new Order(c.getLong(0), c.getLong(1), c.getString(2), c.getDouble(3), c.getString(4), c.getString(5)));
                }
            }
            return list;
        }, callback);
    }

    public void updateOrderStatus(long orderId, String status, Callback<Boolean> callback) {
        runAsync(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("status", status);
            return db.update("orders", cv, "id = ?", new String[]{String.valueOf(orderId)}) > 0;
        }, callback);
    }
}
