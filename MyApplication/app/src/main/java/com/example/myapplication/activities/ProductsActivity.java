package com.example.myapplication.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapters.ProductsAdapter;
import com.example.myapplication.models.ProductModel;
import com.example.myapplication.utils.CartManager;
import com.example.myapplication.utils.SharedPrefManager;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ProductsActivity extends AppCompatActivity {

    private RecyclerView recyclerViewProducts;
    private ProductsAdapter adapter;
    private final List<ProductModel> productList = new ArrayList<>();
    private FirebaseFirestore db;
    private String userEmail;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        Toolbar toolbar = findViewById(R.id.toolBar);
        setSupportActionBar(toolbar);
        setTitle("Products");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        userEmail = SharedPrefManager.getInstance(this).getEmail();

        CartManager.getInstance().loadCart(this, userEmail);

        adapter = new ProductsAdapter(this, productList, product -> {
            int availableQuantity = product.getQuantity();
            if (availableQuantity > 0) {
                // הוסף את כל הכמות לסל בבת אחת
                ProductModel productToAdd = new ProductModel(
                        product.getId(),
                        product.getName(),
                        product.getPrice(),
                        product.getColor(),
                        product.getWeight(),
                        availableQuantity
                );

                CartManager.getInstance().addProduct(productToAdd);

                // עדכן את הכמות במוצר לריק בתצוגת המוצרים
                product.setQuantity(0);
                adapter.notifyDataSetChanged();

                CartManager.getInstance().saveCart(this, userEmail);
                Toast.makeText(this, product.getName() + " added to cart (" + availableQuantity + " items)", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Out of stock!", Toast.LENGTH_SHORT).show();
            }
        });

        recyclerViewProducts = findViewById(R.id.recyclerViewProducts);
        recyclerViewProducts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewProducts.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadProductsFromFirestore();
    }

    private void loadProductsFromFirestore() {
        db.collection("Products")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(ProductsActivity.this, "Error loading products: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    productList.clear();
                    if (value != null) {
                        for (var doc : value.getDocuments()) {
                            ProductModel product = doc.toObject(ProductModel.class);
                            if (product != null) {
                                productList.add(product);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}
