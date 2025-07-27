package com.example.myapplication.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.ProductModel;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private final Context context;
    private final List<ProductModel> productList;
    private final OnProductActionListener listener;

    public interface OnProductActionListener {
        void onEdit(ProductModel product);
        void onDelete(ProductModel product);
    }

    public ProductAdapter(Context context, List<ProductModel> productList, OnProductActionListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductModel product = productList.get(position);
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText("Price: $" + product.getPrice());
        holder.tvQuantity.setText("Qty: " + product.getQuantity());

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(product));
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Product")
                    .setMessage("Are you sure you want to delete " + product.getName() + "?")
                    .setPositiveButton("Yes", (dialog, which) -> listener.onDelete(product))
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvQuantity;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.productNameTv);
            tvPrice = itemView.findViewById(R.id.productPriceTv);
            tvQuantity = itemView.findViewById(R.id.productQuantityTv);
            btnEdit = itemView.findViewById(R.id.editBtn);
            btnDelete = itemView.findViewById(R.id.deleteBtn);
        }
    }
}
