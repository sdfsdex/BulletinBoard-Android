package com.example.bulletinboard.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.model.User;
import com.example.bulletinboard.data.repository.BoardRepository;
import com.example.bulletinboard.data.repository.SessionManager;
import com.example.bulletinboard.ui.adapter.OrderAdapter;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class ProfileFragment extends Fragment {
    private BoardRepository repository;
    private SessionManager session;
    private OrderAdapter orderAdapter;
    private TextView tvNoOrders;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        repository = new BoardRepository(requireContext());
        session = new SessionManager(requireContext());
        User user = session.getCurrentUser();
        if (user == null) return;

        TextView tvName = view.findViewById(R.id.tvProfileName);
        TextView tvRole = view.findViewById(R.id.tvProfileRole);
        SwitchMaterial switchTheme = view.findViewById(R.id.switchTheme);
        Button btnAdmin = view.findViewById(R.id.btnAdminPanel);
        Button btnLogout = view.findViewById(R.id.btnLogout);
        tvNoOrders = view.findViewById(R.id.tvNoOrders);

        tvName.setText(user.fullName);
        tvRole.setText(getString(R.string.profile_role_format,
                user.isAdmin() ? getString(R.string.role_admin) : getString(R.string.role_client)));

        switchTheme.setChecked(session.isDarkTheme());
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            session.setDarkTheme(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        if (user.isAdmin()) {
            btnAdmin.setVisibility(View.VISIBLE);
            btnAdmin.setOnClickListener(v -> startActivity(new Intent(requireContext(), AdminActivity.class)));
        }

        btnLogout.setOnClickListener(v -> {
            session.clearSession();
            startActivity(new Intent(requireContext(), AuthActivity.class));
            requireActivity().finish();
        });

        RecyclerView rv = view.findViewById(R.id.rvMyOrders);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        orderAdapter = new OrderAdapter(false, null);
        rv.setAdapter(orderAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        User user = session.getCurrentUser();
        if (user == null) return;
        repository.getOrdersByUser(user.id, list -> {
            if (!isAdded()) return;
            orderAdapter.setItems(list);
            tvNoOrders.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
