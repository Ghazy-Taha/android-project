package com.example.myapplication.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.myapplication.models.ProductModel;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private final List<ProductModel> cartList = new ArrayList<>();

    private CartManager() {}

    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public boolean addProduct(ProductModel product) {
        cartList.add(product);
        return true;
    }

    public List<ProductModel> getCart() {
        return cartList;
    }

    public void clearCart() {
        cartList.clear();
    }

    // Save cart with user email to differentiate carts per user
    public void saveCart(Context context, String userEmail) {
        SharedPreferences prefs = context.getSharedPreferences("cart_prefs_" + userEmail, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(cartList);
        editor.putString("cart_items", json);
        editor.apply();
    }

    // Load cart with user email to differentiate carts per user
    public void loadCart(Context context, String userEmail) {
        SharedPreferences prefs = context.getSharedPreferences("cart_prefs_" + userEmail, Context.MODE_PRIVATE);
        String json = prefs.getString("cart_items", null);
        if (json != null) {
            Gson gson = new Gson();
            List<ProductModel> savedCart = gson.fromJson(json, new TypeToken<List<ProductModel>>(){}.getType());
            cartList.clear();
            if (savedCart != null) {
                cartList.addAll(savedCart);
            }
        }
    }
}
