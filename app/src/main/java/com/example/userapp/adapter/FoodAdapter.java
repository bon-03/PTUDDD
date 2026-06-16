package com.example.userapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.userapp.R;
import com.example.userapp.model.Food;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    private final List<Food> foodList;

    public FoodAdapter(List<Food> foodList) {
        this.foodList = foodList;
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        Food food = foodList.get(position);

        holder.txtFoodName.setText(food.name);
        holder.txtFoodDescription.setText(food.description);

        NumberFormat format = NumberFormat.getInstance(new Locale("vi", "VN"));
        holder.txtFoodPrice.setText(format.format(food.price) + " VNĐ");

        int imageResId = holder.itemView.getContext()
                .getResources()
                .getIdentifier(
                        food.imageName,
                        "drawable",
                        holder.itemView.getContext().getPackageName()
                );

        if (imageResId != 0) {
            holder.imgFood.setImageResource(imageResId);
        } else {
            holder.imgFood.setImageResource(R.mipmap.ic_launcher);
        }

        holder.btnAddToCart.setOnClickListener(v -> {
            com.example.userapp.cart.CartManager.addToCart(food);
            Toast.makeText(v.getContext(), "Đã thêm " + food.name, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class FoodViewHolder extends RecyclerView.ViewHolder {

        ImageView imgFood;
        TextView txtFoodName, txtFoodDescription, txtFoodPrice;
        Button btnAddToCart;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);

            imgFood = itemView.findViewById(R.id.imgFood);
            txtFoodName = itemView.findViewById(R.id.txtFoodName);
            txtFoodDescription = itemView.findViewById(R.id.txtFoodDescription);
            txtFoodPrice = itemView.findViewById(R.id.txtFoodPrice);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}