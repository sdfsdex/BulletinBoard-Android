package com.example.bulletinboard.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AppDatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "bulletin_board.db";
    public static final int DB_VERSION = 1;

    private static AppDatabaseHelper instance;

    public static synchronized AppDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new AppDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private AppDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "login TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "full_name TEXT NOT NULL, " +
                "role TEXT NOT NULL DEFAULT 'client')");

        db.execSQL("CREATE TABLE categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT UNIQUE NOT NULL)");

        db.execSQL("CREATE TABLE products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "price REAL NOT NULL, " +
                "category_id INTEGER NOT NULL, " +
                "author_id INTEGER NOT NULL, " +
                "status TEXT NOT NULL DEFAULT 'active', " +
                "created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(author_id) REFERENCES users(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE cart (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL DEFAULT 1, " +
                "UNIQUE(user_id, product_id), " +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(product_id) REFERENCES products(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "total_price REAL NOT NULL, " +
                "status TEXT NOT NULL DEFAULT 'new', " +
                "created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE order_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "price_at_order REAL NOT NULL, " +
                "FOREIGN KEY(order_id) REFERENCES orders(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(product_id) REFERENCES products(id) ON DELETE CASCADE)");

        seedInitialData(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        long adminId = insertUser(db, "admin", "admin123", "Администратор", "admin");
        long userId = insertUser(db, "user", "user123", "Иван Петров", "client");

        long catTech = insertCategory(db, "Электроника");
        long catAuto = insertCategory(db, "Транспорт");
        long catHome = insertCategory(db, "Для дома");
        long catClothes = insertCategory(db, "Одежда и обувь");
        long catServices = insertCategory(db, "Услуги");

        insertProduct(db, "Смартфон Samsung Galaxy S22", "Состояние отличное, полный комплект, без царапин.", 32000, catTech, userId);
        insertProduct(db, "Ноутбук Lenovo ThinkPad", "Core i5, 16 ГБ ОЗУ, SSD 512 ГБ. Идеален для учебы.", 45000, catTech, adminId);
        insertProduct(db, "Велосипед горный Merida", "21 скорость, гидравлические тормоза, размер рамы M.", 18500, catAuto, userId);
        insertProduct(db, "Офисное кресло IKEA", "Удобное сетчатое кресло с регулировкой высоты.", 7900, catHome, adminId);
        insertProduct(db, "Зимняя куртка Columbia", "Размер L, новая, не подошёл размер.", 6500, catClothes, userId);
        insertProduct(db, "Репетитор по математике", "Подготовка к экзаменам и разбор сложных тем онлайн.", 1200, catServices, adminId);
    }

    private long insertUser(SQLiteDatabase db, String login, String pass, String fullName, String role) {
        ContentValues cv = new ContentValues();
        cv.put("login", login);
        cv.put("password", pass);
        cv.put("full_name", fullName);
        cv.put("role", role);
        return db.insert("users", null, cv);
    }

    private long insertCategory(SQLiteDatabase db, String name) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        return db.insert("categories", null, cv);
    }

    private void insertProduct(SQLiteDatabase db, String title, String desc, double price, long catId, long authorId) {
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("description", desc);
        cv.put("price", price);
        cv.put("category_id", catId);
        cv.put("author_id", authorId);
        cv.put("status", "active");
        db.insert("products", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS order_items");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS cart");
        db.execSQL("DROP TABLE IF EXISTS products");
        db.execSQL("DROP TABLE IF EXISTS categories");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}
