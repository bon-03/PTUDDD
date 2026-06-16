package com.example.userapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.userapp.R;
import com.example.userapp.model.Order;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final List<Order> orderList;

    public OrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        NumberFormat format = NumberFormat.getInstance(new Locale("vi", "VN"));

        holder.txtOrderTable.setText(order.tableName);
        holder.txtOrderStatus.setText("Trạng thái: " + order.status);
        holder.txtOrderTotal.setText("Tổng tiền: " + format.format(order.totalPrice) + " VNĐ");
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {

        TextView txtOrderTable, txtOrderStatus, txtOrderTotal;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);

            txtOrderTable = itemView.findViewById(R.id.txtOrderTable);
            txtOrderStatus = itemView.findViewById(R.id.txtOrderStatus);
            txtOrderTotal = itemView.findViewById(R.id.txtOrderTotal);
        }
    }
}