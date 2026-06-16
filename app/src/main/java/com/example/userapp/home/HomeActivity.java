package com.example.userapp.home;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import com.google.firebase.auth.FirebaseAuth;
import com.example.userapp.order.OrderHistoryActivity;
import com.example.userapp.reservation.ReserveTableActivity;
import com.example.userapp.profile.ProfileActivity;
import java.text.Normalizer;
import java.util.Locale;

import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.PopupMenu;
import com.example.userapp.auth.LoginActivity;


import com.example.userapp.R;
import com.example.userapp.adapter.FoodAdapter;
import com.example.userapp.cart.CartActivity;
import com.example.userapp.model.Food;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    RecyclerView recyclerFoods;
    Button btnGoCart;

    FirebaseFirestore db;
    ArrayList<Food> foodList;
    FoodAdapter adapter;

    ImageView imgAvatar;

    ArrayList<Food> allFoodList;

    EditText edtSearch;
    Button btnAll, btnFood, btnDrink, btnDessert;
    String currentCategory = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerFoods = findViewById(R.id.recyclerFoods);
        btnGoCart = findViewById(R.id.btnGoCart);

        db = FirebaseFirestore.getInstance();

        foodList = new ArrayList<>();
        adapter = new FoodAdapter(foodList);

        allFoodList = new ArrayList<>();

        recyclerFoods.setLayoutManager(new LinearLayoutManager(this));
        recyclerFoods.setAdapter(adapter);

        loadFoods();

        btnGoCart.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, CartActivity.class));
        });

        imgAvatar = findViewById(R.id.imgAvatar);

        imgAvatar.setOnClickListener(v -> showUserMenu());

        edtSearch = findViewById(R.id.edtSearch);
        btnAll = findViewById(R.id.btnAll);
        btnFood = findViewById(R.id.btnFood);
        btnDrink = findViewById(R.id.btnDrink);
        btnDessert = findViewById(R.id.btnDessert);
        btnAll.setOnClickListener(v -> {
            currentCategory = "all";
            filterFoods();
        });

        btnFood.setOnClickListener(v -> {
            currentCategory = "cat_food";
            filterFoods();
        });

        btnDrink.setOnClickListener(v -> {
            currentCategory = "cat_drink";
            filterFoods();
        });

        btnDessert.setOnClickListener(v -> {
            currentCategory = "cat_dessert";
            filterFoods();
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterFoods();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadFoods() {
        db.collection("foods")
                .whereEqualTo("available", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    foodList.clear();
                    allFoodList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Food food = new Food();

                        food.id = doc.getId();
                        food.name = doc.getString("name");
                        food.description = doc.getString("description");
                        food.imageName = doc.getString("imageName");
                        food.categoryId = doc.getString("categoryId");

                        Long priceLong = doc.getLong("price");
                        food.price = priceLong != null ? priceLong.intValue() : 0;

                        Boolean available = doc.getBoolean("available");
                        food.available = available != null && available;

                        allFoodList.add(food);
                        foodList.add(food);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(
                            HomeActivity.this,
                            "Lỗi tải món ăn: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    private void filterFoods() {
        String keyword = removeAccent(
                edtSearch.getText().toString().trim().toLowerCase(Locale.ROOT)
        );

        foodList.clear();

        for (Food food : allFoodList) {
            String foodName = food.name != null ? food.name : "";
            String foodDescription = food.description != null ? food.description : "";

            String nameSearch = removeAccent(foodName.toLowerCase(Locale.ROOT));
            String descriptionSearch = removeAccent(foodDescription.toLowerCase(Locale.ROOT));

            boolean matchCategory = currentCategory.equals("all")
                    || (food.categoryId != null && food.categoryId.equals(currentCategory));

            boolean matchSearch = nameSearch.contains(keyword)
                    || descriptionSearch.contains(keyword);

            if (matchCategory && matchSearch) {
                foodList.add(food);
            }
        }

        adapter.notifyDataSetChanged();
    }

    private String removeAccent(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
    private void filterByCategory(String categoryId) {
        foodList.clear();

        for (Food food : allFoodList) {
            if (categoryId.equals("all") || food.categoryId.equals(categoryId)) {
                foodList.add(food);
            }
        }

        adapter.notifyDataSetChanged();
    }

    private void showUserMenu() {
        PopupMenu popupMenu = new PopupMenu(this, imgAvatar);

        popupMenu.getMenu().add("Giỏ hàng");
        popupMenu.getMenu().add("Lịch sử đơn");
        popupMenu.getMenu().add("Đặt bàn");
        popupMenu.getMenu().add("Chỉnh sửa tài khoản");
        popupMenu.getMenu().add("Đăng xuất");

        popupMenu.setOnMenuItemClickListener(item -> {
            String title = item.getTitle().toString();

            if (title.equals("Giỏ hàng")) {
                startActivity(new Intent(this, CartActivity.class));
                return true;
            }

            if (title.equals("Lịch sử đơn")) {
                startActivity(new Intent(this, OrderHistoryActivity.class));
                return true;
            }

            if (title.equals("Chỉnh sửa tài khoản")) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }

            if (title.equals("Đăng xuất")) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return true;
            }

            return false;
        });

        popupMenu.show();
    }
}