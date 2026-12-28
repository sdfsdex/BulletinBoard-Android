package com.example.bulletinboard.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bulletinboard.R;
import com.example.bulletinboard.data.model.Order;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {
    public interface OnStatusChangeListener {
        void onStatusChange(Order order, String newStatus);
    }

    private static final List<String> STATUS_CODES = Arrays.asList("new", "confirmed", "completed", "cancelled");

    private final List<Order> items = new ArrayList<>();
    private final boolean adminMode;
    private final OnStatusChangeListener listener;

    public OrderAdapter(boolean adminMode, OnStatusChangeListener listener) {
        this.adminMode = adminMode;
        this.listener = listener;
    }

    public void setItems(List<Order> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Order o = items.get(position);
        Context ctx = h.itemView.getContext();
        h.title.setText(ctx.getString(R.string.order_number_format, o.id, o.totalPrice));
        h.status.setText(ctx.getString(R.string.order_status_format, localizeStatus(ctx, o.status), o.userName));

        if (adminMode && listener != null) {
            h.spinner.setVisibility(View.VISIBLE);
            List<String> labels = Arrays.asList(
                    ctx.getString(R.string.status_new),
                    ctx.getString(R.string.status_confirmed),
                    ctx.getString(R.string.status_completed),
                    ctx.getString(R.string.status_cancelled)
            );
            ArrayAdapter<String> adapter = new ArrayAdapter<>(ctx, android.R.layout.simple_spinner_item, labels);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            h.spinner.setOnItemSelectedListener(null);
            h.spinner.setAdapter(adapter);
            int idx = STATUS_CODES.indexOf(o.status);
            h.spinner.setSelection(Math.max(idx, 0), false);
            h.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    String selected = STATUS_CODES.get(pos);
                    if (!selected.equals(o.status)) {
                        listener.onStatusChange(o, selected);
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        } else {
            h.spinner.setVisibility(View.GONE);
        }
    }

    private String localizeStatus(Context ctx, String code) {
        switch (code) {
            case "confirmed": return ctx.getString(R.string.status_confirmed);
            case "completed": return ctx.getString(R.string.status_completed);
            case "cancelled": return ctx.getString(R.string.status_cancelled);
            default: return ctx.getString(R.string.status_new);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, status;
        final Spinner spinner;

        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvOrderTitle);
            status = itemView.findViewById(R.id.tvOrderStatus);
            spinner = itemView.findViewById(R.id.spinnerOrderStatus);
        }
    }
}
