package com.example.userapp.cart;

import com.example.userapp.model.CartItem;
import com.example.userapp.model.Food;

import java.util.ArrayList;

public class CartManager {

    public static ArrayList<CartItem> cartItems = new ArrayList<>();

    public static void addToCart(Food food) {
        for (CartItem item : cartItems) {
            if (item.food.id.equals(food.id)) {
                item.quantity++;
                return;
            }
        }
        cartItems.add(new CartItem(food, 1));
    }

    public static void increaseQuantity(int position) {
        cartItems.get(position).quantity++;
    }

    public static void decreaseQuantity(int position) {
        CartItem item = cartItems.get(position);

        if (item.quantity > 1) {
            item.quantity--;
        } else {
            cartItems.remove(position);
        }
    }

    public static void removeItem(int position) {
        cartItems.remove(position);
    }

    public static int getTotalPrice() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += item.getSubtotal();
        }
        return total;
    }

    public static void clearCart() {
        cartItems.clear();
    }
}