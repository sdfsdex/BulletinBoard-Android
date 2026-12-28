package com.example.bulletinboard.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.model.CartItem;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {
    public interface OnQuantityChangeListener {
        void onChange(CartItem item, int newQuantity);
    }

    private final List<CartItem> items = new ArrayList<>();
    private final OnQuantityChangeListener listener;

    public CartAdapter(OnQuantityChangeListener listener) {
        this.listener = listener;
    }

    public void setItems(List<CartItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CartItem item = items.get(position);
        Context ctx = h.itemView.getContext();
        h.title.setText(item.title);
        h.qty.setText(String.valueOf(item.quantity));
        h.price.setText(ctx.getString(R.string.price_format, item.price * item.quantity));
        h.btnPlus.setOnClickListener(v -> listener.onChange(item, item.quantity + 1));
        h.btnMinus.setOnClickListener(v -> listener.onChange(item, item.quantity - 1));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, qty, price;
        final Button btnPlus, btnMinus;

        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvCartItemTitle);
            qty = itemView.findViewById(R.id.tvQuantity);
            price = itemView.findViewById(R.id.tvCartItemPrice);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}
