package com.example.bulletinboard.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.model.User;
import com.example.bulletinboard.data.repository.BoardRepository;
import com.example.bulletinboard.data.repository.SessionManager;
import com.google.android.material.snackbar.Snackbar;

public class ProductDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PRODUCT_ID = "extra_product_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);
        setTitle(R.string.detail_title);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        long productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, -1);
        if (productId == -1) {
            finish();
            return;
        }

        BoardRepository repository = new BoardRepository(this);
        SessionManager session = new SessionManager(this);
        User currentUser = session.getCurrentUser();

        View root = findViewById(R.id.detailRoot);
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvAuthor = findViewById(R.id.tvDetailAuthor);
        TextView tvDesc = findViewById(R.id.tvDetailDesc);
        Button btnCart = findViewById(R.id.btnAddToCart);
        Button btnDelete = findViewById(R.id.btnDeleteProduct);

        repository.getProductById(productId, product -> {
            if (product == null) {
                finish();
                return;
            }
            tvTitle.setText(product.title);
            tvPrice.setText(getString(R.string.price_format, product.price));
            tvCategory.setText(getString(R.string.category_label, product.categoryName));
            tvAuthor.setText(getString(R.string.author_label, product.authorName));
            tvDesc.setText(product.description);

            btnCart.setOnClickListener(v -> {
                if (currentUser == null) return;
                repository.addToCart(currentUser.id, product.id, ok ->
                        Toast.makeText(this, R.string.toast_added_to_cart, Toast.LENGTH_SHORT).show());
            });

            if (currentUser != null && (currentUser.isAdmin() || currentUser.id == product.authorId)) {
                btnDelete.setVisibility(View.VISIBLE);
                btnDelete.setOnClickListener(v -> repository.deleteProduct(product.id, ok -> {
                    if (ok) {
                        Snackbar.make(root, R.string.snackbar_deleted, Snackbar.LENGTH_SHORT).show();
                        root.postDelayed(this::finish, 600);
                    }
                }));
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
