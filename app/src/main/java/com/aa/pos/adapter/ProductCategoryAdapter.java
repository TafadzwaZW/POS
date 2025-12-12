package com.aa.pos.adapter;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.aa.pos.Configs;
import com.aa.pos.R;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.database.DatabaseOpenHelper;
import com.aa.pos.settings.categories.EditCategoryActivity;

import java.util.HashMap;
import java.util.List;

public class ProductCategoryAdapter extends RecyclerView.Adapter<ProductCategoryAdapter.MyViewHolder> {

    private final List<HashMap<String, String>> categoryData;
    private final Context context;
    private final MediaPlayer mediaPlayer;
    private final RecyclerView recyclerView;
    private final ImageView imgNoProduct;
    private final TextView textView_NoProducts;

    public ProductCategoryAdapter(Context context, List<HashMap<String, String>> categoryData,
                                  RecyclerView recyclerView, ImageView imgNoProduct,
                                  TextView textView_NoProducts) {
        this.context = context;
        this.categoryData = categoryData;
        this.recyclerView = recyclerView;
        this.mediaPlayer = MediaPlayer.create(context, R.raw.delete_sound);
        this.imgNoProduct = imgNoProduct;
        this.textView_NoProducts = textView_NoProducts;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.product_category_item, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        HashMap<String, String> category = categoryData.get(position);
        holder.textView_CategoryName.setText(category.get(DatabaseOpenHelper.CATEGORY_NAME));

        // Log UUID for debugging
        Configs.logStaff("Category UUID: " + category.get(DatabaseOpenHelper.CATEGORY_ID));
    }

    @Override
    public int getItemCount() {
        return categoryData.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        CardView cardCategory;
        TextView textView_CategoryName;

        public MyViewHolder(View itemView) {
            super(itemView);
            cardCategory = itemView.findViewById(R.id.card_category);
            textView_CategoryName = itemView.findViewById(R.id.tv_category_name);

            // Set click listeners
            cardCategory.setOnClickListener(this);
            itemView.setOnLongClickListener(v -> {
                openEditActivity();
                return true;
            });
        }

        @Override
        public void onClick(View v) {
            mediaPlayer.start();
            int position = getAdapterPosition();
            if (position == RecyclerView.NO_POSITION) return;

            String categoryID = categoryData.get(position).get(DatabaseOpenHelper.CATEGORY_ID);
            loadProductsForCategory(categoryID);
        }

        private void openEditActivity() {
            int position = getAdapterPosition();
            if (position == RecyclerView.NO_POSITION) return;

            Intent intent = new Intent(context, EditCategoryActivity.class);
            intent.putExtra(DatabaseOpenHelper.CATEGORY_ID,
                    categoryData.get(position).get(DatabaseOpenHelper.CATEGORY_ID));
            intent.putExtra(DatabaseOpenHelper.CATEGORY_NAME,
                    categoryData.get(position).get(DatabaseOpenHelper.CATEGORY_NAME));
            context.startActivity(intent);
        }

        private void loadProductsForCategory(String categoryID) {
            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(context);
            databaseAccess.open();
            List<HashMap<String, String>> productList = databaseAccess.getTabProducts(categoryID);
            databaseAccess.close();

            if (productList.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                imgNoProduct.setVisibility(View.VISIBLE);
                textView_NoProducts.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                imgNoProduct.setVisibility(View.GONE);
                textView_NoProducts.setVisibility(View.GONE);
                recyclerView.setAdapter(new PosProductAdapter(context, productList));
            }
        }
    }

    // Clean up media player when adapter is no longer needed
    public void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
    }
}