package com.example.userapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.userapp.R;
import com.example.userapp.cart.CartManager;
import com.example.userapp.model.CartItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final List<CartItem> cartItems;
    private final Runnable updateTotalCallback;

    public CartAdapter(List<CartItem> cartItems, Runnable updateTotalCallback) {
        this.cartItems = cartItems;
        this.updateTotalCallback = updateTotalCallback;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);

        NumberFormat format = NumberFormat.getInstance(new Locale("vi", "VN"));

        holder.txtCartName.setText(item.food.name);
        holder.txtCartPrice.setText("Giá: " + format.format(item.food.price) + " VNĐ");
        holder.txtCartQuantity.setText(String.valueOf(item.quantity));
        holder.txtCartSubtotal.setText("Thành tiền: " + format.format(item.getSubtotal()) + " VNĐ");

        int imageResId = holder.itemView.getContext()
                .getResources()
                .getIdentifier(
                        item.food.imageName,
                        "drawable",
                        holder.itemView.getContext().getPackageName()
                );

        if (imageResId != 0) {
            holder.imgCartFood.setImageResource(imageResId);
        } else {
            holder.imgCartFood.setImageResource(R.mipmap.ic_launcher);
        }

        holder.btnPlus.setOnClickListener(v -> {
            CartManager.increaseQuantity(holder.getAdapterPosition());
            notifyDataSetChanged();
            updateTotalCallback.run();
        });

        holder.btnMinus.setOnClickListener(v -> {
            CartManager.decreaseQuantity(holder.getAdapterPosition());
            notifyDataSetChanged();
            updateTotalCallback.run();
        });

        holder.btnRemove.setOnClickListener(v -> {
            CartManager.removeItem(holder.getAdapterPosition());
            notifyDataSetChanged();
            updateTotalCallback.run();
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {

        ImageView imgCartFood;
        TextView txtCartName, txtCartPrice, txtCartQuantity, txtCartSubtotal;
        TextView btnPlus, btnMinus;
        Button btnRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);

            imgCartFood = itemView.findViewById(R.id.imgCartFood);
            txtCartName = itemView.findViewById(R.id.txtCartName);
            txtCartPrice = itemView.findViewById(R.id.txtCartPrice);
            txtCartQuantity = itemView.findViewById(R.id.txtCartQuantity);
            txtCartSubtotal = itemView.findViewById(R.id.txtCartSubtotal);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}