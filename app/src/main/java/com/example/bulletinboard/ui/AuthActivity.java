package com.example.bulletinboard.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.repository.BoardRepository;
import com.example.bulletinboard.data.repository.SessionManager;

public class AuthActivity extends AppCompatActivity {
    private static final String KEY_IS_REGISTER = "is_register";

    private boolean isRegisterMode = false;
    private BoardRepository repository;
    private SessionManager session;

    private TextView tvTitle, tvToggle;
    private EditText etLogin, etPassword, etFullName;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        session = new SessionManager(this);
        AppCompatDelegate.setDefaultNightMode(
                session.isDarkTheme() ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);

        if (session.getCurrentUser() != null) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_auth);
        repository = new BoardRepository(this);

        tvTitle = findViewById(R.id.tvAuthTitle);
        tvToggle = findViewById(R.id.tvToggleMode);
        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        etFullName = findViewById(R.id.etFullName);
        btnSubmit = findViewById(R.id.btnSubmit);

        if (savedInstanceState != null) {
            isRegisterMode = savedInstanceState.getBoolean(KEY_IS_REGISTER, false);
        }
        updateModeUi();

        tvToggle.setOnClickListener(v -> {
            isRegisterMode = !isRegisterMode;
            updateModeUi();
        });

        btnSubmit.setOnClickListener(v -> handleSubmit());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_IS_REGISTER, isRegisterMode);
    }

    private void updateModeUi() {
        if (isRegisterMode) {
            tvTitle.setText(R.string.auth_title_register);
            btnSubmit.setText(R.string.btn_register);
            tvToggle.setText(R.string.switch_to_login);
            etFullName.setVisibility(View.VISIBLE);
        } else {
            tvTitle.setText(R.string.auth_title_login);
            btnSubmit.setText(R.string.btn_login);
            tvToggle.setText(R.string.switch_to_register);
            etFullName.setVisibility(View.GONE);
        }
    }

    private void handleSubmit() {
        String login = etLogin.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String fullName = etFullName.getText().toString().trim();

        boolean valid = true;
        if (login.isEmpty()) {
            etLogin.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.error_empty_field));
            valid = false;
        }
        if (!valid) return;

        if (isRegisterMode) {
            repository.register(login, password, fullName, user -> {
                if (user == null) {
                    etLogin.setError(getString(R.string.error_login_exists));
                } else {
                    session.saveUser(user);
                    Toast.makeText(this, R.string.toast_register_success, Toast.LENGTH_SHORT).show();
                    openMain();
                }
            });
        } else {
            repository.login(login, password, user -> {
                if (user == null) {
                    Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show();
                } else {
                    session.saveUser(user);
                    openMain();
                }
            });
        }
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
