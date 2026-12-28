package com.example.bulletinboard.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.model.CartItem;
import com.example.bulletinboard.data.model.User;
import com.example.bulletinboard.data.repository.BoardRepository;
import com.example.bulletinboard.data.repository.SessionManager;
import com.example.bulletinboard.ui.adapter.CartAdapter;

public class CartFragment extends Fragment {
    private BoardRepository repository;
    private SessionManager session;
    private CartAdapter adapter;
    private TextView tvEmpty, tvTotal;
    private Button btnCheckout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        repository = new BoardRepository(requireContext());
        session = new SessionManager(requireContext());

        tvEmpty = view.findViewById(R.id.tvCartEmpty);
        tvTotal = view.findViewById(R.id.tvCartTotal);
        btnCheckout = view.findViewById(R.id.btnCheckout);

        RecyclerView rv = view.findViewById(R.id.rvCart);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CartAdapter((item, newQty) ->
                repository.updateCartQuantity(item.id, newQty, ok -> loadCart()));
        rv.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> {
            User user = session.getCurrentUser();
            if (user == null) return;
            repository.createOrderFromCart(user.id, orderId -> {
                if (!isAdded()) return;
                if (orderId != null && orderId > 0) {
                    Toast.makeText(requireContext(), getString(R.string.toast_order_created, orderId), Toast.LENGTH_SHORT).show();
                    loadCart();
                }
            });
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        User user = session.getCurrentUser();
        if (user == null) return;
        repository.getCartItems(user.id, list -> {
            if (!isAdded()) return;
            adapter.setItems(list);
            double total = 0;
            for (CartItem item : list) total += item.price * item.quantity;
            tvTotal.setText(getString(R.string.cart_total_format, total));
            boolean empty = list.isEmpty();
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            btnCheckout.setEnabled(!empty);
        });
    }
}
