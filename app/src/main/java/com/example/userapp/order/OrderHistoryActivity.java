package com.example.userapp.order;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.userapp.R;
import com.example.userapp.adapter.OrderAdapter;
import com.example.userapp.model.Order;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class OrderHistoryActivity extends AppCompatActivity {

    Button btnBack;
    RecyclerView recyclerOrders;

    FirebaseFirestore db;
    FirebaseAuth auth;

    ArrayList<Order> orderList;
    OrderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        btnBack = findViewById(R.id.btnBack);
        recyclerOrders = findViewById(R.id.recyclerOrders);

        btnBack.setOnClickListener(v -> finish());

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        orderList = new ArrayList<>();
        adapter = new OrderAdapter(orderList);

        recyclerOrders.setLayoutManager(new LinearLayoutManager(this));
        recyclerOrders.setAdapter(adapter);

        loadOrders();
    }

    private void loadOrders() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("orders")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    orderList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Order order = new Order();

                        order.id = doc.getId();
                        order.tableName = doc.getString("tableName");
                        order.status = doc.getString("status");

                        Long totalLong = doc.getLong("totalPrice");
                        order.totalPrice = totalLong != null ? totalLong.intValue() : 0;

                        orderList.add(order);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải lịch sử đơn", Toast.LENGTH_SHORT).show();
                });
    }
}