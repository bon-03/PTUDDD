package com.example.userapp.cart;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.userapp.R;
import com.example.userapp.model.CartItem;
import com.example.userapp.model.TableModel;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import android.widget.EditText;

public class CheckoutActivity extends AppCompatActivity {

    Spinner spinnerTable;
    TextView txtCheckoutTotal;
    Button btnPlaceOrder;

    FirebaseFirestore db;
    FirebaseAuth auth;

    ArrayList<TableModel> tableList;

    EditText edtPeopleCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        spinnerTable = findViewById(R.id.spinnerTable);
        txtCheckoutTotal = findViewById(R.id.txtCheckoutTotal);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        edtPeopleCount = findViewById(R.id.edtPeopleCount);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        tableList = new ArrayList<>();

        NumberFormat format = NumberFormat.getInstance(new Locale("vi", "VN"));
        txtCheckoutTotal.setText("Tổng tiền: " + format.format(CartManager.getTotalPrice()) + " VNĐ");

        loadTables();

        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void loadTables() {
        db.collection("tables")
                .whereEqualTo("status", "empty")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    tableList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String id = doc.getId();
                        String name = doc.getString("tableName");

                        if (name != null) {
                            tableList.add(new TableModel(id, name));
                        }
                    }

                    ArrayAdapter<TableModel> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_spinner_item,
                            tableList
                    );

                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerTable.setAdapter(adapter);

                    Toast.makeText(this, "Số bàn trống: " + tableList.size(), Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi tải bàn: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void placeOrder() {
        if (CartManager.cartItems.isEmpty()) {
            Toast.makeText(this, "Giỏ hàng trống", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tableList.isEmpty()) {
            Toast.makeText(this, "Hiện không có bàn trống", Toast.LENGTH_SHORT).show();
            return;
        }

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }

        TableModel selectedTable = (TableModel) spinnerTable.getSelectedItem();

        if (selectedTable == null) {
            Toast.makeText(this, "Vui lòng chọn bàn", Toast.LENGTH_SHORT).show();
            return;
        }

        String peopleText = edtPeopleCount.getText().toString().trim();

        if (peopleText.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số lượng người", Toast.LENGTH_SHORT).show();
            return;
        }

        int peopleCount = Integer.parseInt(peopleText);

        String tableId = selectedTable.id;
        String tableName = selectedTable.tableName;
        String uid = auth.getCurrentUser().getUid();

        Map<String, Object> order = new HashMap<>();
        order.put("createdAt", Timestamp.now());
        order.put("createdBy", uid);
        order.put("updatedAt", Timestamp.now());
        order.put("updatedBy", uid);
        order.put("paidAt", null);
        order.put("paidBy", null);
        order.put("paymentMethod", "");
        order.put("status", "serving");
        order.put("tableId", tableId);
        order.put("tableName", tableName);
        order.put("totalPrice", CartManager.getTotalPrice());
        order.put("userId", uid);
        order.put("userName", "Khách hàng");

        db.collection("orders")
                .add(order)
                .addOnSuccessListener(orderRef -> {

                    for (int i = 0; i < CartManager.cartItems.size(); i++) {
                        CartItem item = CartManager.cartItems.get(i);

                        Map<String, Object> itemMap = new HashMap<>();
                        itemMap.put("foodId", item.food.id);
                        itemMap.put("foodName", item.food.name);
                        itemMap.put("price", item.food.price);
                        itemMap.put("quantity", item.quantity);
                        itemMap.put("subtotal", item.getSubtotal());
                        order.put("peopleCount", peopleCount);

                        orderRef.collection("items")
                                .document("item_" + String.format("%03d", i + 1))
                                .set(itemMap);
                    }

                    db.collection("tables")
                            .document(tableId)
                            .update(
                                    "status", "using",
                                    "currentOrderId", orderRef.getId(),
                                    "updatedAt", Timestamp.now(),
                                    "updatedBy", uid
                            );

                    CartManager.clearCart();

                    Toast.makeText(this, "Đặt món thành công", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi đặt món: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}