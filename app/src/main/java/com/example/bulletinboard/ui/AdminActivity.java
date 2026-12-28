package com.example.bulletinboard.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.repository.BoardRepository;
import com.example.bulletinboard.ui.adapter.CategoryAdapter;
import com.example.bulletinboard.ui.adapter.OrderAdapter;

public class AdminActivity extends AppCompatActivity {
    private BoardRepository repository;
    private CategoryAdapter categoryAdapter;
    private OrderAdapter orderAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        setTitle(R.string.admin_title);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        repository = new BoardRepository(this);
        EditText etNewCategory = findViewById(R.id.etNewCategory);
        Button btnAddCategory = findViewById(R.id.btnAddCategory);

        RecyclerView rvCategories = findViewById(R.id.rvCategories);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        categoryAdapter = new CategoryAdapter(category ->
                repository.deleteCategory(category.id, ok -> {
                    if (ok) {
                        Toast.makeText(this, R.string.toast_category_deleted, Toast.LENGTH_SHORT).show();
                        loadData();
                    }
                }));
        rvCategories.setAdapter(categoryAdapter);

        RecyclerView rvOrders = findViewById(R.id.rvAdminOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        orderAdapter = new OrderAdapter(true, (order, newStatus) ->
                repository.updateOrderStatus(order.id, newStatus, ok -> {
                    if (ok) {
                        Toast.makeText(this, R.string.toast_status_updated, Toast.LENGTH_SHORT).show();
                        loadData();
                    }
                }));
        rvOrders.setAdapter(orderAdapter);

        btnAddCategory.setOnClickListener(v -> {
            String name = etNewCategory.getText().toString().trim();
            if (name.isEmpty()) {
                etNewCategory.setError(getString(R.string.error_empty_field));
                return;
            }
            repository.addCategory(name, ok -> {
                if (ok) {
                    etNewCategory.setText("");
                    Toast.makeText(this, R.string.toast_category_added, Toast.LENGTH_SHORT).show();
                    loadData();
                } else {
                    etNewCategory.setError(getString(R.string.error_login_exists));
                }
            });
        });

        loadData();
    }

    private void loadData() {
        repository.getCategories(list -> categoryAdapter.setItems(list));
        repository.getAllOrders(list -> orderAdapter.setItems(list));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
