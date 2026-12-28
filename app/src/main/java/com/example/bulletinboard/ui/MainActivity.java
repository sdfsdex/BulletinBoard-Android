package com.example.bulletinboard.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.repository.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    private static final String KEY_TAB = "selected_tab";
    private int currentTabId = R.id.nav_catalog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);
        if (session.getCurrentUser() == null) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        if (savedInstanceState != null) {
            currentTabId = savedInstanceState.getInt(KEY_TAB, R.id.nav_catalog);
        } else {
            showFragment(new CatalogFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            currentTabId = id;
            if (id == R.id.nav_catalog) {
                showFragment(new CatalogFragment());
                return true;
            } else if (id == R.id.nav_cart) {
                showFragment(new CartFragment());
                return true;
            } else if (id == R.id.nav_add) {
                showFragment(new AddProductFragment());
                return true;
            } else if (id == R.id.nav_profile) {
                showFragment(new ProfileFragment());
                return true;
            }
            return false;
        });

        bottomNav.setSelectedItemId(currentTabId);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, currentTabId);
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
