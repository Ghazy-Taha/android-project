package com.example.myapplication.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapters.ProductAdapter;
import com.example.myapplication.models.ProductModel;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity implements ProductAdapter.OnProductActionListener {

    EditText codeEt, nameEt, priceEt, colorEt, weightEt, quantityEt;
    RecyclerView recyclerViewProducts;

    FirebaseFirestore db;
    List<ProductModel> productList;
    ProductAdapter adapter;

    private boolean isEditing = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("Admin Panel");
        }

        codeEt = findViewById(R.id.codeEt);
        nameEt = findViewById(R.id.nameEt);
        priceEt = findViewById(R.id.priceEt);
        colorEt = findViewById(R.id.colorEt);
        weightEt = findViewById(R.id.weightEt);
        quantityEt = findViewById(R.id.quantityEt);
        recyclerViewProducts = findViewById(R.id.recyclerViewProducts);

        db = FirebaseFirestore.getInstance();

        productList = new ArrayList<>();
        adapter = new ProductAdapter(this, productList, this);
        recyclerViewProducts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewProducts.setAdapter(adapter);

        findViewById(R.id.addProductBtn).setOnClickListener(v -> {
            if (isEditing) {
                updateProduct();
            } else {
                addProduct();
            }
        });

        loadProducts();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadProducts() {
        db.collection("Products")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(AdminActivity.this, "Error loading products: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    productList.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            ProductModel product = doc.toObject(ProductModel.class);
                            if (product != null) {
                                productList.add(product);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void addProduct() {
        String id = codeEt.getText().toString().trim();
        String name = nameEt.getText().toString().trim();
        String priceStr = priceEt.getText().toString().trim();
        String color = colorEt.getText().toString().trim();
        String weight = weightEt.getText().toString().trim();
        String quantityStr = quantityEt.getText().toString().trim();

        if (TextUtils.isEmpty(id) || TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(quantityStr)) {
            Toast.makeText(this, "Please fill all required fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        int quantity;

        try {
            price = Double.parseDouble(priceStr);
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price or quantity!", Toast.LENGTH_SHORT).show();
            return;
        }

        ProductModel product = new ProductModel(id, name, price, color, weight, quantity);

        db.collection("Products").document(id).set(product)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Product Added Successfully!", Toast.LENGTH_SHORT).show();
                    clearForm();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateProduct() {
        String id = codeEt.getText().toString().trim();
        String name = nameEt.getText().toString().trim();
        String priceStr = priceEt.getText().toString().trim();
        String color = colorEt.getText().toString().trim();
        String weight = weightEt.getText().toString().trim();
        String quantityStr = quantityEt.getText().toString().trim();

        if (TextUtils.isEmpty(id) || TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(quantityStr)) {
            Toast.makeText(this, "Please fill all required fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        int quantity;

        try {
            price = Double.parseDouble(priceStr);
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price or quantity!", Toast.LENGTH_SHORT).show();
            return;
        }

        ProductModel product = new ProductModel(id, name, price, color, weight, quantity);

        db.collection("Products").document(id).set(product)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Product Updated Successfully!", Toast.LENGTH_SHORT).show();
                    clearForm();
                    isEditing = false;
                    findViewById(R.id.addProductBtn).setEnabled(true);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void clearForm() {
        codeEt.setText("");
        codeEt.setEnabled(true);
        nameEt.setText("");
        priceEt.setText("");
        colorEt.setText("");
        weightEt.setText("");
        quantityEt.setText("");
    }

    @Override
    public void onEdit(ProductModel product) {
        codeEt.setText(product.getId());
        codeEt.setEnabled(false);
        nameEt.setText(product.getName());
        priceEt.setText(String.valueOf(product.getPrice()));
        colorEt.setText(product.getColor());
        weightEt.setText(product.getWeight());
        quantityEt.setText(String.valueOf(product.getQuantity()));
        isEditing = true;
    }

    @Override
    public void onDelete(ProductModel product) {
        db.collection("Products").document(product.getId())
                .delete()
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Product Deleted Successfully!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error deleting product: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}

