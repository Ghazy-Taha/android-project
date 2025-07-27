package com.example.myapplication.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.myapplication.R;
import com.example.myapplication.utils.CartManager;
import com.example.myapplication.utils.SharedPrefManager;

public class HomeActivity extends AppCompatActivity {

    TextView welcomeText;
    Button viewProductsBtn, viewCartBtn, logoutBtn;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // אפשר להסתיר את כפתור החזרה במסך הבית (רצוי)
        if(getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setTitle("Home");
        }

        welcomeText = findViewById(R.id.welcomeText);
        viewProductsBtn = findViewById(R.id.viewProductsBtn);
        viewCartBtn = findViewById(R.id.viewCartBtn);
        logoutBtn = findViewById(R.id.logoutBtn);

        String email = SharedPrefManager.getInstance(this).getEmail();
        welcomeText.setText("Welcome!\nName: Ghazy Taha\nField: Practical Software Engineering\nEmail: " + email);

        viewProductsBtn.setOnClickListener(v -> startActivity(new Intent(this, ProductsActivity.class)));
        viewCartBtn.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        logoutBtn.setOnClickListener(v -> {
            SharedPrefManager.getInstance(this).clear();
            CartManager.getInstance().clearCart(); // ניקוי העגלה
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    // אם תרצה שתהיה תגובה לכפתור החזרה (אם הפעלת אותו)
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed(); // חזרה אחורה
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
