package com.example.myapplication.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapters.CartAdapter;
import com.example.myapplication.models.ProductModel;
import com.example.myapplication.utils.CartManager;
import com.example.myapplication.utils.SharedPrefManager;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.List;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerViewCart;
    private CartAdapter cartAdapter;
    private Button btnCheckout;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("My Cart");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        userEmail = SharedPrefManager.getInstance(this).getEmail();

        recyclerViewCart = findViewById(R.id.recyclerViewCart);
        recyclerViewCart.setLayoutManager(new LinearLayoutManager(this));

        CartManager.getInstance().loadCart(this, userEmail);

        List<ProductModel> cartList = CartManager.getInstance().getCart();
        cartAdapter = new CartAdapter(this, cartList);
        recyclerViewCart.setAdapter(cartAdapter);

        btnCheckout = findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(v -> {
            if (cartList.isEmpty()) {
                Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
            } else {
                updateProductsQuantity(cartList);
            }
        });
    }

    private void updateProductsQuantity(List<ProductModel> cartList) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        for (ProductModel product : cartList) {
            DocumentReference productRef = db.collection("Products").document(product.getId());

            int purchasedQuantity = product.getQuantity();

            db.runTransaction(transaction -> {
                DocumentSnapshot snapshot = transaction.get(productRef);
                Long currentQuantity = snapshot.getLong("quantity");
                if (currentQuantity == null) {
                    throw new FirebaseFirestoreException("Product not found", FirebaseFirestoreException.Code.ABORTED);
                }

                long newQuantity = currentQuantity - purchasedQuantity;
                if (newQuantity < 0) {
                    newQuantity = 0;
                }

                transaction.update(productRef, "quantity", newQuantity);
                return null;
            }).addOnSuccessListener(aVoid -> {
                // No UI update here individually
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to update stock: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
        }

        // Clear cart after updating all quantities
        CartManager.getInstance().clearCart();
        CartManager.getInstance().saveCart(this, userEmail);
        cartAdapter.notifyDataSetChanged();
        Toast.makeText(this, "Order confirmed! Thank you for your purchase.", Toast.LENGTH_LONG).show();
    }
}

