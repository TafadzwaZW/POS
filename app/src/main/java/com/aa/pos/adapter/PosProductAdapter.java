package com.aa.pos.adapter;

import static com.aa.pos.LoginActivity.item;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.cardview.widget.CardView;
import androidx.core.internal.view.SupportMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.aa.pos.Configs;
import com.aa.pos.R;
import com.aa.pos.cashier.DetailsProduct;
import com.aa.pos.cashier.PosActivity;
import com.aa.pos.data.EditProductActivity;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.database.DatabaseOpenHelper;
import com.google.android.material.tabs.TabLayout;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import es.dmoral.toasty.Toasty;

public class PosProductAdapter extends RecyclerView.Adapter<PosProductAdapter.MyViewHolder> {

    public static int count;
    private final Context context;
    private final List<HashMap<String, String>> productData;
    MediaPlayer player;

    public PosProductAdapter(Context context1, List<HashMap<String, String>> productData1) {
        this.context = context1;
        this.productData = productData1;
        this.player = MediaPlayer.create(context1, R.raw.delete_sound);
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.pos_product_item, parent, false));
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        final double getStock;  // allow decimals
        final DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this.context);

        databaseAccess.open();
        String currency = databaseAccess.getSetting("currency");

        final String product_id = this.productData.get(position).get(DatabaseOpenHelper.PRODUCT_ID);
        String name = this.productData.get(position).get(DatabaseOpenHelper.PRODUCT_NAME);
        final String unit_id = this.productData.get(position).get(DatabaseOpenHelper.PRODUCT_UNIT_ID);
        String unit_name = databaseAccess.getWeightUnitName(unit_id);

        final String product_stock = this.productData.get(position).get(DatabaseOpenHelper.PRODUCT_STOCK);
        final String product_price = this.productData.get(position).get(DatabaseOpenHelper.PRODUCT_PRICE);
        final String product_weighted = this.productData.get(position).get(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED);


        TextView textViewStock = holder.textView_Stock;
        DecimalFormat df = new DecimalFormat("#.##"); // trim trailing zeros


        if ("true".equals(product_weighted)) {   // weighted product
            double stockValue = Double.parseDouble(product_stock);
            getStock = stockValue;

            // Distinct styling
            holder.cardView_Product.setCardBackgroundColor(Color.parseColor("#FFF9C4")); // light yellow
            holder.textView_ProductName.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_scale, 0, 0, 0);

            if (stockValue > 5.0) {
                textViewStock.setText(df.format(stockValue) + " " + unit_name);
                textViewStock.setTextColor(Color.GREEN);
            } else {
                textViewStock.setText("Low Stock " + df.format(stockValue) + " " + unit_name);
                textViewStock.setTextColor(Color.RED);
            }

        } else {   // discrete product
            int stockValue = (int) Double.parseDouble(product_stock);
            getStock = stockValue;

            // Distinct styling
            holder.cardView_Product.setCardBackgroundColor(Color.WHITE);
            holder.textView_ProductName.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_box, 0, 0, 0);

            if (stockValue > 5) {
                textViewStock.setText(String.valueOf(stockValue));
                textViewStock.setTextColor(Color.GREEN);
            } else {
                textViewStock.setText("Low Stock " + stockValue);
                textViewStock.setTextColor(Color.RED);
            }
        }

        Double price = Double.parseDouble(product_price);
        holder.textView_ProductName.setText(name);

        // Show price with unit distinction
//        if ("true".equals(product_weighted)) {
//            holder.textView_Price.setText(currency + " " + df.format(price) + " /" + unit_name);
//        } else {
//            holder.textView_Price.setText(currency + " " + df.format(price) + " /unit");
//        }
        holder.textView_Price.setText(currency + " " + df.format(price) + " /" + unit_name);



        // Card click
        holder.cardView_Product.setOnClickListener(v -> {
            String userType = Configs.getLoggedUserType(context);
            player.start();
            Intent intent;
            if (userType.equals("Cashier")) {
                intent = new Intent(context, DetailsProduct.class);
            } else {
                intent = new Intent(context, EditProductActivity.class);
            }
            intent.putExtra(DatabaseOpenHelper.PRODUCT_ID, product_id);
            context.startActivity(intent);
        });

        // Add to cart
        holder.button_AddToCart.setOnClickListener(v -> {
            if (getStock <= 0) {
                Toasty.warning(context, R.string.stock_is_low_please_update_stock, Toasty.LENGTH_SHORT).show();
                return;
            }

            boolean isWeighted = "true".equals(product_weighted);

            if (isWeighted) {
                // Inflate dialog
                View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_weighted_product, null);
                AlertDialog dialog = new AlertDialog.Builder(context)
                        .setView(dialogView)
                        .setCancelable(true)
                        .create();

                TabLayout tabLayout = dialogView.findViewById(R.id.tabLayout);
                LinearLayout layoutKgs = dialogView.findViewById(R.id.layoutKgs);
                LinearLayout layoutAmount = dialogView.findViewById(R.id.layoutAmount);
                AppCompatEditText inputKgs = dialogView.findViewById(R.id.inputKgs);
                AppCompatEditText  inputAmount = dialogView.findViewById(R.id.inputAmount);
                TextView tvCalculatedPrice = dialogView.findViewById(R.id.tvCalculatedPrice);
                TextView tvDeducedWeight = dialogView.findViewById(R.id.tvDeducedWeight);
                AppCompatButton  btnConfirm = dialogView.findViewById(R.id.btnConfirm);
                AppCompatButton btnCancel = dialogView.findViewById(R.id.btnCancel);

                // Setup tabs
                tabLayout.addTab(tabLayout.newTab().setText("Enter KGs"));
                tabLayout.addTab(tabLayout.newTab().setText("Enter Amount"));
                tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                    @Override public void onTabSelected(TabLayout.Tab tab) {
                        if (tab.getPosition() == 0) {
                            layoutKgs.setVisibility(View.VISIBLE);
                            layoutAmount.setVisibility(View.GONE);
                        } else {
                            layoutKgs.setVisibility(View.GONE);
                            layoutAmount.setVisibility(View.VISIBLE);
                        }
                    }
                    @Override public void onTabUnselected(TabLayout.Tab tab) {}
                    @Override public void onTabReselected(TabLayout.Tab tab) {}
                });


                inputKgs.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        double pricePerKg = Double.parseDouble(product_price);
                        double weight = s.length() > 0 ? Double.parseDouble(s.toString()) : 0;
                        double total = weight * pricePerKg;
                        tvCalculatedPrice.setText("Price: " + currency + " " + new DecimalFormat("#.##").format(total));
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });


                inputAmount.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {

                        double pricePerKg = Double.parseDouble(product_price);
                        double amount = s.length() > 0 ? Double.parseDouble(s.toString()) : 0;
                        tvDeducedWeight.setText("Weight: " + new DecimalFormat("#.##").format(amount / pricePerKg) + " " + unit_name);

                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });


                btnConfirm.setOnClickListener(btn -> {
                    double pricePerKg = Double.parseDouble(product_price);
                    double finalWeight = 0.0, finalAmount = 0.0;

                    if (layoutKgs.getVisibility() == View.VISIBLE) {
                        String weightStr = inputKgs.getText().toString().trim();
                        if (weightStr.isEmpty()) {
                            Toasty.warning(context, "Please enter weight", Toasty.LENGTH_SHORT).show();
                            return; // stop here
                        }
                        finalWeight = Double.parseDouble(weightStr);
                        finalAmount = finalWeight * pricePerKg;

                    } else if (layoutAmount.getVisibility() == View.VISIBLE) {
                        String amountStr = inputAmount.getText().toString().trim();
                        if (amountStr.isEmpty()) {
                            Toasty.warning(context, "Please enter amount", Toasty.LENGTH_SHORT).show();
                            return; // stop here
                        }
                        finalAmount = Double.parseDouble(amountStr);
                        finalWeight = finalAmount / pricePerKg;
                    }

                    // proceed only if valid input
                    databaseAccess.open();
                    int check = databaseAccess.addToCart(product_id, unit_id, String.valueOf(pricePerKg),finalWeight);

                    databaseAccess.open();
                    int count = databaseAccess.getCartItemCount();
                    if (count == 0) {
                        PosActivity.textView_Count.setVisibility(View.INVISIBLE);
                    } else {
                        PosActivity.textView_Count.setVisibility(View.VISIBLE);
                        PosActivity.textView_Count.setText(String.valueOf(count));
                    }

                    if (check == 1) {
                        Toasty.success(context, R.string.product_added_to_cart, Toasty.LENGTH_SHORT).show();
                        player.start();
                        dialog.dismiss();
                    } else if (check == 2) {
                        Toasty.info(context, R.string.product_already_added_to_cart, Toasty.LENGTH_SHORT).show();
                    } else {
                        Toasty.error(context, R.string.product_added_to_cart_failed_try_again, Toasty.LENGTH_SHORT).show();
                    }
                });


                btnCancel.setOnClickListener(btn -> dialog.dismiss());
                dialog.show();

            } else {
                databaseAccess.open();
                int check = databaseAccess.addToCart(product_id,  unit_id, product_price, 1);
                databaseAccess.open();
                int count = databaseAccess.getCartItemCount();
                if (count == 0) {
                    PosActivity.textView_Count.setVisibility(View.INVISIBLE);
                } else {
                    PosActivity.textView_Count.setVisibility(View.VISIBLE);
                    PosActivity.textView_Count.setText(String.valueOf(count));
                }
                if (check == 1) {
                    Toasty.success(context, R.string.product_added_to_cart, Toasty.LENGTH_SHORT).show();
                    player.start();
                } else if (check == 2) {
                    Toasty.info(context, R.string.product_already_added_to_cart, Toasty.LENGTH_SHORT).show();
                } else {
                    Toasty.error(context, R.string.product_added_to_cart_failed_try_again, Toasty.LENGTH_SHORT).show();
                }
            }
        });








    }

    @Override
    public int getItemCount() {
        return productData.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        CardView cardView_Product;
        TextView textView_ProductName;
        TextView textView_Stock;
        TextView textView_Weight;
        TextView textView_Price;
        Button button_AddToCart;

        public MyViewHolder(View itemView) {
            super(itemView);
            cardView_Product = itemView.findViewById(R.id.card_product);
            textView_ProductName = itemView.findViewById(R.id.tv_product_name);
            textView_Stock = itemView.findViewById(R.id.tv_stock);
            textView_Weight = itemView.findViewById(R.id.tv_weight);
            textView_Price = itemView.findViewById(R.id.tv_price);
            button_AddToCart = itemView.findViewById(R.id.btn_add_to_cart);
        }
    }
}
