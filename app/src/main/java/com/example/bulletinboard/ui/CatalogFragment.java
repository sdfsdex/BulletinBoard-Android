package com.example.bulletinboard.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.model.Category;
import com.example.bulletinboard.data.repository.BoardRepository;
import com.example.bulletinboard.ui.adapter.ProductAdapter;

import java.util.ArrayList;
import java.util.List;

public class CatalogFragment extends Fragment {
    private static final String KEY_QUERY = "search_query";
    private static final String KEY_CAT_ID = "selected_cat_id";

    private BoardRepository repository;
    private ProductAdapter adapter;
    private Spinner spinnerCategory;
    private SearchView searchView;
    private TextView tvEmpty;

    private final List<Category> categories = new ArrayList<>();
    private long selectedCategoryId = 0;
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        repository = new BoardRepository(requireContext());
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        searchView = view.findViewById(R.id.searchView);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        if (savedInstanceState != null) {
            currentQuery = savedInstanceState.getString(KEY_QUERY, "");
            selectedCategoryId = savedInstanceState.getLong(KEY_CAT_ID, 0);
        }

        RecyclerView rv = view.findViewById(R.id.rvProducts);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductAdapter(product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.id);
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        searchView.setQuery(currentQuery, false);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentQuery = query == null ? "" : query;
                loadProducts();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQuery = newText == null ? "" : newText;
                loadProducts();
                return true;
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCategories();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_QUERY, currentQuery);
        outState.putLong(KEY_CAT_ID, selectedCategoryId);
    }

    private void loadCategories() {
        repository.getCategories(list -> {
            if (!isAdded()) return;
            categories.clear();
            categories.add(new Category(0, getString(R.string.all_categories)));
            categories.addAll(list);

            ArrayAdapter<Category> catAdapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_spinner_item, categories);
            catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCategory.setOnItemSelectedListener(null);
            spinnerCategory.setAdapter(catAdapter);

            int selIndex = 0;
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).id == selectedCategoryId) {
                    selIndex = i;
                    break;
                }
            }
            spinnerCategory.setSelection(selIndex, false);
            spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    selectedCategoryId = categories.get(position).id;
                    loadProducts();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
            loadProducts();
        });
    }

    private void loadProducts() {
        repository.getProducts(selectedCategoryId, currentQuery, list -> {
            if (!isAdded()) return;
            adapter.setItems(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
