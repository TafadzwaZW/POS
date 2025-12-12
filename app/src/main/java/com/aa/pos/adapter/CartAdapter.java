package com.aa.pos.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.MediaPlayer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aa.pos.R;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.database.DatabaseOpenHelper;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import es.dmoral.toasty.Toasty;

/*
 * Edited by Tafadzwa Dondo on 04/12/2025
 */

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.MyViewHolder> {

    public static Double total_price;
    private Context context;
    private List<HashMap<String, String>> cart_product;
    TextView textView_total_price;
    Button button_SubmitOrder;
    ImageView imgNoProduct;
    TextView textView_no_product;
    MediaPlayer mediaPlayer;

    public CartAdapter(Context context1, List<HashMap<String, String>> cart_product1,
                       TextView textView_total_price1, Button button_SubmitOrder1,
                       ImageView imgNoProduct1, TextView textView_no_product1) {
        this.context = context1;
        this.cart_product = cart_product1;
        this.textView_total_price = textView_total_price1;
        this.button_SubmitOrder = button_SubmitOrder1;
        this.imgNoProduct = imgNoProduct1;
        this.textView_no_product = textView_no_product1;
        this.mediaPlayer = MediaPlayer.create(context1, R.raw.delete_sound);
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.cart_product_items, parent, false));
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this.context);
        databaseAccess.open();

        // Formatter: max 2 decimals, drop trailing zeros
        DecimalFormat df = new DecimalFormat("#.##");

        final String cart_id = this.cart_product.get(position).get(DatabaseOpenHelper.PRODUCT_CART_ID);
        String product_id = this.cart_product.get(position).get(DatabaseOpenHelper.PRODUCT_ID);
        String product_name = databaseAccess.getProductName(product_id);
        String product_unit_id = this.cart_product.get(position).get(DatabaseOpenHelper.CART_PRODUCT_UNIT_ID);
        final String price = this.cart_product.get(position).get(DatabaseOpenHelper.PRODUCT_PRICE);
        String qty = this.cart_product.get(position).get(DatabaseOpenHelper.CART_PRODUCT_QTY);

        databaseAccess.open();
        String weight_unit_name = databaseAccess.getWeightUnitName(product_unit_id);

        databaseAccess.open();
        final String currency = databaseAccess.getSetting("currency");

        databaseAccess.open();
        total_price = Double.valueOf(databaseAccess.getTotalPrice());

        // Total price display
        textView_total_price.setText(context.getString(R.string.total_price) + " "
                + currency + " " + df.format(total_price));

        double parseDoublePrice = Double.parseDouble(price);
        double parseDoubleQty = Double.parseDouble(qty);

        double getPrice = parseDoubleQty * parseDoublePrice;

        holder.textView_ItemName.setText(product_name);
        holder.textView_Weight.setText(price +"/"+weight_unit_name);
        holder.textView_Price.setText(currency + " " + df.format(getPrice));
        holder.textView_QtyNumber.setText(df.format(parseDoubleQty));

        // Delete product
        holder.imgDelete.setOnClickListener(v -> {
            DatabaseAccess db = DatabaseAccess.getInstance(context);
            db.open();
            if (db.deleteProductFromCart(cart_id)) {
                Toasty.success(context, context.getString(R.string.product_removed_from_cart),
                        Toasty.LENGTH_SHORT).show();
                mediaPlayer.start();
                cart_product.remove(holder.getAdapterPosition());
                notifyItemRemoved(holder.getAdapterPosition());
                db.open();
                total_price = Double.valueOf(db.getTotalPrice());
                textView_total_price.setText(context.getString(R.string.total_price) + " "
                        + currency + " " + df.format(total_price));
            } else {
                Toasty.error(context, context.getString(R.string.failed), Toasty.LENGTH_SHORT).show();
            }
            db.open();
            int itemCount = db.getCartItemCount();
            Log.d("itemCount", "" + itemCount);
            if (itemCount <= 0) {
                textView_total_price.setVisibility(View.GONE);
                button_SubmitOrder.setVisibility(View.GONE);
                imgNoProduct.setVisibility(View.VISIBLE);
                textView_no_product.setVisibility(View.VISIBLE);
            }
        });

        // Minus quantity
        holder.textView_Minus.setOnClickListener(v -> {
            double get_qty = Double.parseDouble(holder.textView_QtyNumber.getText().toString());
            if (get_qty >= 2) {
                double get_qty1 = get_qty - 1;
                double cost = parseDoublePrice * get_qty1;
                holder.textView_Price.setText(currency + " " + df.format(cost));
                holder.textView_QtyNumber.setText(df.format(get_qty1));
                DatabaseAccess db = DatabaseAccess.getInstance(context);
                db.open();
                db.updateProductQty(cart_id, df.format(get_qty1));
                total_price = total_price - parseDoublePrice;
                textView_total_price.setText(context.getString(R.string.total_price) + " "
                        + currency + " " + df.format(total_price));
            }
        });

        // Plus quantity
        holder.textView_Plus.setOnClickListener(v -> {
            double get_qty = Double.parseDouble(holder.textView_QtyNumber.getText().toString());
            double get_qty1 = get_qty + 1;
            double cost = parseDoublePrice * get_qty1;
            holder.textView_Price.setText(currency + " " + df.format(cost));
            holder.textView_QtyNumber.setText(df.format(get_qty1));
            DatabaseAccess db = DatabaseAccess.getInstance(context);
            db.open();
            db.updateProductQty(cart_id, df.format(get_qty1));
            total_price = total_price + parseDoublePrice;
            textView_total_price.setText(context.getString(R.string.total_price) + " "
                    + currency + " " + df.format(total_price));
        });
    }

    @Override
    public int getItemCount() {
        return cart_product.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView textView_ItemName;
        TextView textView_Weight;
        TextView textView_Price;
        ImageView imgDelete;
        TextView textView_Minus;
        TextView textView_QtyNumber;
        TextView textView_Plus;

        public MyViewHolder(View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.cart_product_image);
            textView_ItemName = itemView.findViewById(R.id.tv_item_name);
            textView_Weight = itemView.findViewById(R.id.tv_weight);
            textView_Price = itemView.findViewById(R.id.tv_price);
            imgDelete = itemView.findViewById(R.id.img_delete);
            textView_Minus = itemView.findViewById(R.id.tv_minus);
            textView_QtyNumber = itemView.findViewById(R.id.tv_number);
            textView_Plus = itemView.findViewById(R.id.tv_plus);
        }
    }
}
