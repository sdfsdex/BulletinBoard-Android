package com.example.bulletinboard.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.model.Category;
import com.example.bulletinboard.data.model.User;
import com.example.bulletinboard.data.repository.BoardRepository;
import com.example.bulletinboard.data.repository.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class AddProductFragment extends Fragment {
    private static final String KEY_TITLE = "draft_title";
    private static final String KEY_PRICE = "draft_price";
    private static final String KEY_DESC = "draft_desc";

    private BoardRepository repository;
    private SessionManager session;
    private EditText etTitle, etPrice, etDescription;
    private Spinner spinnerCategory;
    private final List<Category> categories = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_product, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        repository = new BoardRepository(requireContext());
        session = new SessionManager(requireContext());

        etTitle = view.findViewById(R.id.etTitle);
        etPrice = view.findViewById(R.id.etPrice);
        etDescription = view.findViewById(R.id.etDescription);
        spinnerCategory = view.findViewById(R.id.spinnerAddCategory);
        Button btnSave = view.findViewById(R.id.btnSaveProduct);

        if (savedInstanceState != null) {
            etTitle.setText(savedInstanceState.getString(KEY_TITLE, ""));
            etPrice.setText(savedInstanceState.getString(KEY_PRICE, ""));
            etDescription.setText(savedInstanceState.getString(KEY_DESC, ""));
        }

        repository.getCategories(list -> {
            if (!isAdded()) return;
            categories.clear();
            categories.addAll(list);
            ArrayAdapter<Category> adapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_spinner_item, categories);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCategory.setAdapter(adapter);
        });

        btnSave.setOnClickListener(v -> saveProduct());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (etTitle != null) outState.putString(KEY_TITLE, etTitle.getText().toString());
        if (etPrice != null) outState.putString(KEY_PRICE, etPrice.getText().toString());
        if (etDescription != null) outState.putString(KEY_DESC, etDescription.getText().toString());
    }

    private void saveProduct() {
        String title = etTitle.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        boolean valid = true;
        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        if (desc.isEmpty()) {
            etDescription.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        double price = 0;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) {
                etPrice.setError(getString(R.string.error_invalid_price));
                valid = false;
            }
        } catch (NumberFormatException e) {
            etPrice.setError(getString(R.string.error_invalid_price));
            valid = false;
        }
        if (!valid || categories.isEmpty()) return;

        User user = session.getCurrentUser();
        Category selected = (Category) spinnerCategory.getSelectedItem();
        if (user == null || selected == null) return;

        repository.addProduct(title, desc, price, selected.id, user.id, id -> {
            if (!isAdded()) return;
            if (id != null && id > 0) {
                Toast.makeText(requireContext(), R.string.toast_product_added, Toast.LENGTH_SHORT).show();
                etTitle.setText("");
                etPrice.setText("");
                etDescription.setText("");
            }
        });
    }
}
