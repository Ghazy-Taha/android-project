package com.example.myapplication.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.ProductModel;

import java.util.List;

public class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ViewHolder> {

    public interface OnAddToCartClickListener {
        void onAddToCartClicked(ProductModel product);
    }

    private final Context context;
    private final List<ProductModel> productList;
    private final OnAddToCartClickListener listener;

    public ProductsAdapter(Context context, List<ProductModel> productList, OnAddToCartClickListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.product_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductsAdapter.ViewHolder holder, int position) {
        ProductModel product = productList.get(position);
        holder.nameTv.setText(product.getName());
        holder.priceTv.setText("Price: $" + product.getPrice());
        holder.quantityTv.setText("Quantity: " + product.getQuantity());
        holder.colorTv.setText("Color: " + product.getColor());
        holder.weightTv.setText("Weight: " + product.getWeight());

        holder.addToCartBtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddToCartClicked(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTv, priceTv, quantityTv, colorTv, weightTv;
        Button addToCartBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTv = itemView.findViewById(R.id.productNameTv);
            priceTv = itemView.findViewById(R.id.productPriceTv);
            quantityTv = itemView.findViewById(R.id.productQuantityTv);
            colorTv = itemView.findViewById(R.id.productColorTv);
            weightTv = itemView.findViewById(R.id.productWeightTv);
            addToCartBtn = itemView.findViewById(R.id.addToCartBtn);
        }
    }
}
