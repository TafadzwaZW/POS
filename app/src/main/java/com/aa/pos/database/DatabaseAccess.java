package com.aa.pos.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.github.mikephil.charting.utils.Utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class DatabaseAccess {

    private static DatabaseAccess instance;
    private SQLiteDatabase database;
    private final SQLiteOpenHelper openHelper;

    private DatabaseAccess(Context context) {
        this.openHelper = new DatabaseOpenHelper(context);
    }

    public static DatabaseAccess getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseAccess(context);
        }
        return instance;
    }

    public void open() {
        this.database = this.openHelper.getWritableDatabase();
    }

    public void close() {
        SQLiteDatabase sQLiteDatabase = this.database;
        if (sQLiteDatabase != null) {
            sQLiteDatabase.close();
        }
    }

    public String getSetting(String setting) {
        SQLiteDatabase db = this.database;
        String sql = "SELECT * FROM " + DatabaseOpenHelper.TABLE_TERMINAL_SETTINGS + " WHERE "+DatabaseOpenHelper.settingcol1+ " = '" + setting + "' ";
        Cursor cursor = db.rawQuery(sql,null);
        if (cursor.getCount() < 1) {
            cursor.close();
            return "";
        }
        cursor.moveToFirst();
        @SuppressLint("Range") String value = cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.settingcol2));
        cursor.close();
        return value;
    }

    public String setSetting(String setting, String value) {
        SQLiteDatabase db = this.database;
        ContentValues contentValues = new ContentValues();
        contentValues.put(DatabaseOpenHelper.settingcol1, setting);
        contentValues.put(DatabaseOpenHelper.settingcol2, value);

        String query = "SELECT COUNT(*) FROM " + DatabaseOpenHelper.TABLE_TERMINAL_SETTINGS + " WHERE " + DatabaseOpenHelper.settingcol1 + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{setting});
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        if (count == 0) {
            long result1 = db.insert(DatabaseOpenHelper.TABLE_TERMINAL_SETTINGS, null, contentValues);
            if (result1 == -1) {
                return "sorry wangu failed to insert " + setting;
            }
        } else {
            int rowsAffected = db.update(DatabaseOpenHelper.TABLE_TERMINAL_SETTINGS, contentValues, DatabaseOpenHelper.settingcol1 + " = ?", new String[]{setting});
            if (rowsAffected == 0) {
                return "sorry wangu failed to update  " + setting;
            }
        }

        return "congrats successful set " + setting;
    }


    public Cursor getUnsyncedInvoices() {
        SQLiteDatabase db = this.database;
        String sql = "SELECT * FROM " + DatabaseOpenHelper.TABLE_ORDER_LIST + " WHERE " + DatabaseOpenHelper.ONLINE_SYN + " = 0;";
        Cursor c = db.rawQuery(sql, null);
        return c;
    }

    public Cursor getInvoiceDetails(String invoiceId) {
        SQLiteDatabase db = this.database;
        String sql = "SELECT " +
                DatabaseOpenHelper.ORDER_DETAILS_ID + ", " +
                DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME + ", " +
                DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY + ", " +
                DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE + ", " +
                DatabaseOpenHelper.ORDER_DETAILS_ORDER_STATUS +
                " FROM " + DatabaseOpenHelper.TABLE_ORDER_DETAILS +
                " WHERE " + DatabaseOpenHelper.INVOICE_ID + " = ?;";
        return db.rawQuery(sql, new String[]{invoiceId});
    }

    public void updateInvoiceSyncStatus(String invoice_id) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.ONLINE_SYN, "1");
        long update = (long) this.database.update(DatabaseOpenHelper.TABLE_ORDER_LIST, values, DatabaseOpenHelper.INVOICE_ID+"=?", new String[]{invoice_id});
        close();
    }


    public boolean deleteInvoice(String order_id) {
        long check = (long) this.database.delete(DatabaseOpenHelper.TABLE_ORDER_LIST, DatabaseOpenHelper.ORDER_LIST_ID+"=?", new String[]{order_id});
        this.database.close();
        return check == 1;
    }


    public void saveTransactionDump(JSONObject jsonObject) {
        JSONException jsonException1;
        ContentValues contentValues;
        ContentValues values = new ContentValues();
        try {
            contentValues = values;
            contentValues.put(DatabaseOpenHelper.TRAN_CURRENCY, jsonObject.getString(DatabaseOpenHelper.TRAN_CURRENCY));
            contentValues.put(DatabaseOpenHelper.TRAN_PAYMENT_METHOD, jsonObject.getString(DatabaseOpenHelper.TRAN_PAYMENT_METHOD));
            contentValues.put(DatabaseOpenHelper.TRAN_REF_NUMBER, jsonObject.getString(DatabaseOpenHelper.TRAN_REF_NUMBER));
            contentValues.put(DatabaseOpenHelper.TRAN_REGION, jsonObject.getString(DatabaseOpenHelper.TRAN_REGION));
            contentValues.put(DatabaseOpenHelper.TRAN_TIMESTAMP, jsonObject.getString(DatabaseOpenHelper.TRAN_TIMESTAMP));
            contentValues.put(DatabaseOpenHelper.TRAN_TOTAL_PRICE, jsonObject.getString(DatabaseOpenHelper.TRAN_TOTAL_PRICE));
            contentValues.put(DatabaseOpenHelper.TRAN_CASHPORTION, jsonObject.getString(DatabaseOpenHelper.TRAN_CASHPORTION));
            contentValues.put(DatabaseOpenHelper.TRAN_RATE, jsonObject.getString(DatabaseOpenHelper.TRAN_RATE));
            contentValues.put(DatabaseOpenHelper.TRAN_CUSTOMER_PHONE_NUMBER, jsonObject.getString(DatabaseOpenHelper.TRAN_CUSTOMER_PHONE_NUMBER));
            contentValues.put(DatabaseOpenHelper.TRAN_CUSTOMER_GROWER_NUMBER, jsonObject.getString(DatabaseOpenHelper.TRAN_CUSTOMER_GROWER_NUMBER));
            contentValues.put(DatabaseOpenHelper.TRAN_CUSTOMER_NAME, jsonObject.getString(DatabaseOpenHelper.TRAN_CUSTOMER_NAME));
            contentValues.put(DatabaseOpenHelper.TRAN_LINEITEMS, jsonObject.getString(DatabaseOpenHelper.TRAN_LINEITEMS));
            this.database.insert(DatabaseOpenHelper.TABLE_TRANSACTIONS_DUMP, null, contentValues);
            this.database.delete("product_cart", null, null);
        } catch (JSONException e) {
            jsonException1 = e;
            jsonException1.printStackTrace();
            this.database.close();
        }
    }


    @SuppressLint("Recycle")
    public int addToCart(String product_id, String unit_id, String price, double qty) {
        SQLiteDatabase sqLiteDatabase = this.database;
        if (sqLiteDatabase.rawQuery("SELECT * FROM product_cart WHERE product_id='" + product_id + "'", null).getCount() >= 1) {
            return 2;
        }
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.CART_PRODUCT_ID, product_id);
        values.put(DatabaseOpenHelper.CART_PRODUCT_UNIT_ID, unit_id);
        values.put(DatabaseOpenHelper.CART_PRODUCT_PRICE, price);
        values.put(DatabaseOpenHelper.CART_PRODUCT_QTY, qty);
        long check = this.database.insert("product_cart", null, values);
        this.database.close();
        if (check == -1) {
            return -1;
        }
        return 1;
    }

    @SuppressLint("Recycle")
    public int addCounter(JSONArray countersArray, String counterType, String currency,
                          double taxPercent, int taxId, String moneyType, double value) {
        SQLiteDatabase sqLiteDatabase = this.database;

        ContentValues values = new ContentValues();
        try {
            // Store the countersArray as a JSON string
            values.put("counters_array", countersArray.toString());
        } catch (Exception e) {
            e.printStackTrace();
            return -2; // error handling JSON array
        }

        values.put(DatabaseOpenHelper.FISCAL_COUNTER_TYPE, counterType);
        values.put(DatabaseOpenHelper.FISCAL_CURRENCY, currency);
        values.put(DatabaseOpenHelper.FISCAL_TAX_PERCENT, taxPercent);
        values.put(DatabaseOpenHelper.FISCAL_TAX_ID, taxId);
        values.put(DatabaseOpenHelper.FISCAL_MONEY_TYPE, moneyType);
        values.put(DatabaseOpenHelper.FISCAL_VALUE, value);

        long check = this.database.insert(DatabaseOpenHelper.TABLE_TEMP_FISCAL_DAY_COUNTER, null, values);
        this.database.close();

        if (check == -1) {
            return -1; // insert failed
        }
        return 1; // success
    }

    public int getCartItemCount() {
        Cursor cursor = this.database.rawQuery("SELECT * FROM product_cart", null);
        int itemCount = cursor.getCount();
        cursor.close();
        this.database.close();
        return itemCount;
    }


    @SuppressLint("Range")
    public ArrayList<HashMap<String, String>> getTabProducts(String category_id) {
        ArrayList<HashMap<String, String>> product = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM products WHERE product_category = '" + category_id + "' ORDER BY product_id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.PRODUCT_ID, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_ID)));
                map.put(DatabaseOpenHelper.PRODUCT_NAME, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_NAME)));
                map.put(DatabaseOpenHelper.PRODUCT_CODE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_CODE)));
                map.put(DatabaseOpenHelper.PRODUCT_CATEGORY, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_CATEGORY)));
                map.put(DatabaseOpenHelper.PRODUCT_BUY, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_BUY)));
                map.put(DatabaseOpenHelper.PRODUCT_PRICE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_PRICE)));
                map.put(DatabaseOpenHelper.PRODUCT_STOCK, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_STOCK)));
                map.put(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED)));
                map.put(DatabaseOpenHelper.PRODUCT_UNIT_ID, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_UNIT_ID)));
                map.put(DatabaseOpenHelper.PRODUCT_LAST_UPDATE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_LAST_UPDATE)));
                map.put(DatabaseOpenHelper.PRODUCT_INFORMATION, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_INFORMATION)));
                map.put(DatabaseOpenHelper.PRODUCT_SUPPLIER, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_SUPPLIER)));

                product.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return product; // Removed database.close() to prevent premature closing
    }

    public String getProductName(String product_id) {
        String product_name = "n/a";
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM products WHERE product_id='" + product_id + "'", (String[]) null);
        if (cursor.moveToFirst()) {
            do {
                product_name = cursor.getString(1);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product_name;
    }


    public double getTotalPrice() {
        double total_price = Utils.DOUBLE_EPSILON;
        Cursor c = this.database.rawQuery("SELECT * FROM products", (String[]) null);
        Cursor cursor = this.database.rawQuery("SELECT * FROM product_cart", (String[]) null);
        if (cursor.moveToFirst() && c.moveToFirst()) {
            do {
                double price = Double.parseDouble(cursor.getString(3));
                double qty = Double.parseDouble(cursor.getString(4));
//                double qty = (double) Integer.parseInt(cursor.getString(4));
                Double.isNaN(qty);

//                double totalQty = Integer.parseInt(c.getString(7));
//                double discQty = Integer.parseInt(c.getString(8));

                double totalQty = 0.0;
                double discQty = 0.0;

                if (qty >= totalQty ){
                    double a = discQty * qty;
                    total_price += price * qty - a;
                } else {
                    total_price += price * qty;
                }

            } while (cursor.moveToNext() && c.moveToNext());
        } else {
            total_price = Utils.DOUBLE_EPSILON;
        }
        c.close();
        cursor.close();
        this.database.close();
        return total_price;
    }

    // CartAdapter
    public boolean deleteProductFromCart(String id) {
        long check = (long) this.database.delete("product_cart", "cart_id=?", new String[]{id});
        this.database.close();
        return check == 1;
    }

    // CartAdapter
    public void updateProductQty(String id, String qty) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.CART_PRODUCT_QTY, qty);
        long update = (long) this.database.update("product_cart", values, "cart_id=?", new String[]{id});
        close();
    }

    public String getTotalQty(String product_id) {
        String total_qty = "n/a";
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM products WHERE product_id='" + product_id + "'", null);
        if (cursor.moveToFirst()) {
            do {
                total_qty = cursor.getString(7);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return total_qty;
    }

    public String getDiscQty(String product_id) {
        String disc_qty = "n/a";
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM products WHERE product_id='" + product_id + "'", null);
        if (cursor.moveToFirst()) {
            do {
                disc_qty = cursor.getString(8);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return disc_qty;
    }

    // ProductCart
    public ArrayList<HashMap<String, String>> getCartProduct() {
        ArrayList<HashMap<String, String>> product = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM product_cart", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.PRODUCT_CART_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.CART_PRODUCT_ID, cursor.getString(1));
//                map.put(DatabaseOpenHelper.CART_PRODUCT_WEIGHT, cursor.getString(2));
                map.put(DatabaseOpenHelper.CART_PRODUCT_UNIT_ID, cursor.getString(2));
                map.put(DatabaseOpenHelper.CART_PRODUCT_PRICE, cursor.getString(3));
                map.put(DatabaseOpenHelper.CART_PRODUCT_QTY, cursor.getString(4));
//                map.put(DatabaseOpenHelper.CART_PRODUCT_STOCK, cursor.getString(6));
                product.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product;
    }

    // ProductCart
    public ArrayList<HashMap<String, String>> getOrderType() {
        ArrayList<HashMap<String, String>> order_type = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM order_type ORDER BY order_type_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.ORDER_TYPE_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.ORDER_TYPE_NAME, cursor.getString(1));
                order_type.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return order_type;
    }

    // ProductCart
    public ArrayList<HashMap<String, String>> getPaymentMethod() {
        ArrayList<HashMap<String, String>> payment_method = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM payment_method ORDER BY payment_method_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.PAYMENT_METHOD_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.PAYMENT_METHOD_NAME, cursor.getString(1));
                payment_method.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return payment_method;
    }

    // ProductCart
    public void insertOrderNOW(String order_id, JSONObject jsonObject) {
        JSONException jsonException;
        JSONException jsonException1;
        JSONArray jsonArray;

        String product_id;
        String pending = "Pending";
        int i;
        int updated_stock;

        ContentValues contentValues;
        ContentValues values = new ContentValues();
        ContentValues values1 = new ContentValues();
        ContentValues values2 = new ContentValues();

        try {
            String order_date = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_DATE);
            String order_time = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_TIME);
            String order_type = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_TYPE);
            String order_payment_method = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_PAYMENT_METHOD);
            String customer_name = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_NAME);
            String tax = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_TAX);
            String discount = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_DISCOUNT);

            contentValues = values;
            contentValues.put(DatabaseOpenHelper.INVOICE_ID, order_id);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_DATE, order_date);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_TIME, order_time);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_TYPE, order_type);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_PAYMENT_METHOD, order_payment_method);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_NAME, customer_name);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_TAX, tax);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_DISCOUNT, discount);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_STATUS, pending);

            this.database.insert("order_list", null, contentValues);
            this.database.delete("product_cart", null, null);
        } catch (JSONException e) {
            jsonException1 = e;
            jsonException1.printStackTrace();
            jsonArray = new JSONArray();
            try {
                jsonArray = jsonObject.getJSONArray("lines");
            } catch (JSONException e1) {
                e1.printStackTrace();
            }
            i = 0;
            while (i < jsonArray.length()) {
                Log.d("insertOrder: ", order_id);
            }
            this.database.close();
        }
        try {
            jsonArray = jsonObject.getJSONArray("lines");
            product_id = "";
            updated_stock = 0;
            i = 0;
            while (i < jsonArray.length()) {
                JSONObject jo = jsonArray.getJSONObject(i);
                String product_name = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME);
                String product_weight = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_WEIGHT);
                String product_qty = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY);
                String product_price = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE);
                String product_order_date = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_ORDER_DATE);
                try {
                    product_id = jo.getString(DatabaseOpenHelper.PRODUCT_ID);
                    updated_stock = Integer.parseInt(jo.getString(DatabaseOpenHelper.CART_PRODUCT_QTY)) - Integer.parseInt(product_qty);
                } catch (JSONException e2) {
                    jsonException = e2;
                    jsonException.printStackTrace();
                    this.database.close();
                }
                values1.put(DatabaseOpenHelper.INVOICE_ID, order_id);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME, product_name);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_WEIGHT, product_weight);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY, product_qty);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE, product_price);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_ORDER_DATE, product_order_date);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_ORDER_STATUS, pending);

                values2.put(DatabaseOpenHelper.PRODUCT_STOCK, updated_stock);

                this.database.insert("order_details", null, values1);
                this.database.update("products", values2, "product_id=?", new String[]{product_id});
                i++;
            }
        } catch (JSONException e3) {
            jsonException = e3;
            jsonException.printStackTrace();
            this.database.close();
        }
        this.database.close();
    }

    public void insertOrder(String order_id,String username, JSONObject jsonObject) {
        JSONException jsonException;
        JSONException jsonException1;
        JSONArray jsonArray;

        String product_id;
//        String pending = "Pending";
        String pending = "Completed"; //use the above kana uchida kuzochinja status kuti complete or cancel
        int i;
        double updated_stock;

        ContentValues contentValues;
        ContentValues values = new ContentValues();
        ContentValues values1 = new ContentValues();
        ContentValues values2 = new ContentValues();

        try {
            String order_date = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_DATE);
            String order_time = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_TIME);
            String order_type = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_TYPE);
            String order_payment_method = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_PAYMENT_METHOD);
            String customer_name = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_NAME);
            String customer_phone = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_PHONE);
            String tax = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_TAX);
            String discount = jsonObject.getString(DatabaseOpenHelper.ORDER_LIST_DISCOUNT);

            contentValues = values;
            contentValues.put(DatabaseOpenHelper.INVOICE_ID, order_id);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_DATE, order_date);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_TIME, order_time);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_TYPE, order_type);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_PAYMENT_METHOD, order_payment_method);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_NAME, customer_name);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_PHONE, customer_phone);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_TAX, tax);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_DISCOUNT, discount);
            contentValues.put(DatabaseOpenHelper.ORDER_LIST_STATUS, pending);
            contentValues.put(DatabaseOpenHelper.TRAN_CASHIER, username);

            this.database.insert("order_list", null, contentValues);
            this.database.delete("product_cart", null, null);
        } catch (JSONException e) {
            jsonException1 = e;
            jsonException1.printStackTrace();
            jsonArray = new JSONArray();
            try {
                jsonArray = jsonObject.getJSONArray("lines");
            } catch (JSONException e1) {
                e1.printStackTrace();
            }
            i = 0;
            while (i < jsonArray.length()) {
                Log.d("insertOrder: ", order_id);
            }
            this.database.close();
        }
        try {
            jsonArray = jsonObject.getJSONArray("lines");
            product_id = "";
            updated_stock = 0;
            i = 0;
            while (i < jsonArray.length()) {
                JSONObject jo = jsonArray.getJSONObject(i);
                String product_name = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME);
                String product_weight = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_WEIGHT);
                String product_qty = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY);
                String product_price = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE);
                String product_order_date = jo.getString(DatabaseOpenHelper.ORDER_DETAILS_ORDER_DATE);
                try {
                    product_id = jo.getString(DatabaseOpenHelper.PRODUCT_ID);
//                    updated_stock = Integer.parseInt(jo.getString(DatabaseOpenHelper.CART_PRODUCT_QTY)) - Integer.parseInt(product_qty);
                    updated_stock = Double.parseDouble(jo.getString(DatabaseOpenHelper.CART_PRODUCT_QTY)) - Double.parseDouble(product_qty);
                } catch (JSONException e2) {
                    jsonException = e2;
                    jsonException.printStackTrace();
                    this.database.close();
                }
                values1.put(DatabaseOpenHelper.INVOICE_ID, order_id);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME, product_name);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_WEIGHT, product_weight);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY, product_qty);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE, product_price);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_ORDER_DATE, product_order_date);
                values1.put(DatabaseOpenHelper.ORDER_DETAILS_ORDER_STATUS, pending);

                values2.put(DatabaseOpenHelper.PRODUCT_STOCK, updated_stock);

                this.database.insert("order_details", null, values1);
                this.database.update("products", values2, "product_id=?", new String[]{product_id});
                i++;
            }
        } catch (JSONException e3) {
            jsonException = e3;
            jsonException.printStackTrace();
            this.database.close();
        }
        this.database.close();
    }

    /*/KASIR*/

    /*DATA*/
    // ProductActivity + PosActivity
    @SuppressLint("Range")
    public ArrayList<HashMap<String, String>> getProducts() {
        ArrayList<HashMap<String, String>> product = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM products ORDER BY product_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.PRODUCT_ID, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_ID)));
                map.put(DatabaseOpenHelper.PRODUCT_NAME, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_NAME)));
                map.put(DatabaseOpenHelper.PRODUCT_CODE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_CODE)));
                map.put(DatabaseOpenHelper.PRODUCT_CATEGORY, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_CATEGORY)));
                map.put(DatabaseOpenHelper.PRODUCT_BUY, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_BUY)));
                map.put(DatabaseOpenHelper.PRODUCT_PRICE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_PRICE)));
                map.put(DatabaseOpenHelper.PRODUCT_STOCK, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_STOCK)));
                map.put(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED)));
                map.put(DatabaseOpenHelper.PRODUCT_UNIT_ID, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_UNIT_ID)));
                map.put(DatabaseOpenHelper.PRODUCT_LAST_UPDATE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_LAST_UPDATE)));
                map.put(DatabaseOpenHelper.PRODUCT_INFORMATION, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_INFORMATION)));
                map.put(DatabaseOpenHelper.PRODUCT_SUPPLIER, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.PRODUCT_SUPPLIER)));
                product.add(map);
            } while (cursor.moveToNext());
        }

        cursor.close();
        this.database.close();
        return product;
    }

    // ProductActivity + PosActivity
    public ArrayList<HashMap<String, String>> getSearchProducts(String string) {
        ArrayList<HashMap<String, String>> product = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM products WHERE product_name LIKE '%" + string + "%' OR product_code LIKE '%" + string + "%' ORDER BY product_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.PRODUCT_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.PRODUCT_NAME, cursor.getString(1));
                map.put(DatabaseOpenHelper.PRODUCT_CODE, cursor.getString(2));
                map.put(DatabaseOpenHelper.PRODUCT_CATEGORY, cursor.getString(3));
                map.put(DatabaseOpenHelper.PRODUCT_BUY, cursor.getString(4));
                map.put(DatabaseOpenHelper.PRODUCT_PRICE, cursor.getString(5));
                map.put(DatabaseOpenHelper.PRODUCT_STOCK, cursor.getString(6));
                map.put(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED, cursor.getString(7));
                map.put(DatabaseOpenHelper.PRODUCT_WEIGHT_UNIT_ID, cursor.getString(8));
                map.put(DatabaseOpenHelper.PRODUCT_LAST_UPDATE, cursor.getString(9));
                map.put(DatabaseOpenHelper.PRODUCT_INFORMATION, cursor.getString(10));
                map.put(DatabaseOpenHelper.PRODUCT_SUPPLIER, cursor.getString(11));
                product.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product;
    }


    // ProductAdapter
    public boolean deleteProduct(String product_id) {
        long check = (long) this.database.delete("products", "product_id=?", new String[]{product_id});
        //long delete = (long) this.database.delete("product_cart", "product_id=?", new String[]{product_id});
        this.database.close();
        return check == 1;
    }

    // AddProductActivity + CategoriesActivity + PosActivity
    public ArrayList<HashMap<String, String>> getProductCategory() {
        ArrayList<HashMap<String, String>> product_category = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM "+DatabaseOpenHelper.TABLE_CATEGORY+" ORDER BY "+DatabaseOpenHelper.CATEGORY_ID+" DESC", (String[]) null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.CATEGORY_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.CATEGORY_NAME, cursor.getString(1));
                product_category.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product_category;
    }

    public ArrayList<HashMap<String, String>> getWeightUnit() {
        ArrayList<HashMap<String, String>> product_weight_unit = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM product_weight", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.WEIGHT_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.WEIGHT_UID, cursor.getString(1));
                map.put(DatabaseOpenHelper.WEIGHT_UNIT, cursor.getString(2));
                product_weight_unit.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product_weight_unit;
    }

    // AddProductActivity
    public ArrayList<HashMap<String, String>> getProductSupplier() {
        ArrayList<HashMap<String, String>> product_suppliers = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM suppliers", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.SUPPLIER_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.SUPPLIER_NAME, cursor.getString(1));
                product_suppliers.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product_suppliers;
    }



    public boolean isProductExists(String product_name, String product_code) {
        String query = "SELECT COUNT(*) FROM " + DatabaseOpenHelper.TABLE_PRODUCT + " WHERE " + DatabaseOpenHelper.PRODUCT_NAME + " = ? OR " + DatabaseOpenHelper.PRODUCT_CODE + " = ?";
        Cursor cursor = this.database.rawQuery(query, new String[]{product_name, product_code});

        if (cursor != null) {
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();
            return count > 0;
        } else {
            System.out.println(product_name + " irimo nakare");
            return false;
        }
    }

    // AddProductActivity
    public boolean addProduct(
            String product_name,
            String product_code,
            String product_category,
            String product_buy,
            String is_weighted,        // "0" = false, "1" = true
            String product_stock,      // unified: can be count or weight
            String product_price,      // per unit or per kg
            String unit_id,
            String product_last_update,
            String product_information,
            String product_supplier) {

        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.PRODUCT_NAME, product_name);
        values.put(DatabaseOpenHelper.PRODUCT_CODE, product_code);
        values.put(DatabaseOpenHelper.PRODUCT_CATEGORY, product_category);
        values.put(DatabaseOpenHelper.PRODUCT_BUY, product_buy);
        values.put(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED, is_weighted);
        values.put(DatabaseOpenHelper.PRODUCT_STOCK, product_stock);
        values.put(DatabaseOpenHelper.PRODUCT_PRICE, product_price);
        values.put(DatabaseOpenHelper.PRODUCT_UNIT_ID, unit_id);
        values.put(DatabaseOpenHelper.PRODUCT_LAST_UPDATE, product_last_update);
        values.put(DatabaseOpenHelper.PRODUCT_INFORMATION, product_information);
        values.put(DatabaseOpenHelper.PRODUCT_SUPPLIER, product_supplier);

        try {
            long check = this.database.insert(DatabaseOpenHelper.TABLE_PRODUCT, null, values);
            return check != -1;
        } catch (android.database.sqlite.SQLiteConstraintException e) {
            // Gracefully handle duplicate product_name
            Log.e("DB_ERROR", "Duplicate product_name: " + product_name, e);
            return false;  // indicate failure without crashing
        } catch (Exception e) {
            // Catch any other unexpected DB errors
            Log.e("DB_ERROR", "Error inserting product", e);
            return false;
        } finally {
            this.database.close();
        }
    }


    // EditProductActivity
    public ArrayList<HashMap<String, String>> getProductsInfoDELETE(String product_id) {
        ArrayList<HashMap<String, String>> product = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM products WHERE product_id='" + product_id + "'", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.PRODUCT_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.PRODUCT_NAME, cursor.getString(1));
                map.put(DatabaseOpenHelper.PRODUCT_CODE, cursor.getString(2));
                map.put(DatabaseOpenHelper.PRODUCT_CATEGORY, cursor.getString(3));
                map.put(DatabaseOpenHelper.PRODUCT_BUY, cursor.getString(4));
                map.put(DatabaseOpenHelper.PRODUCT_PRICE, cursor.getString(5));
                map.put(DatabaseOpenHelper.PRODUCT_STOCK, cursor.getString(6));
                map.put(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED, cursor.getString(7));
                map.put(DatabaseOpenHelper.PRODUCT_UNIT_ID, cursor.getString(8));
                map.put(DatabaseOpenHelper.PRODUCT_LAST_UPDATE, cursor.getString(9));
                map.put(DatabaseOpenHelper.PRODUCT_INFORMATION, cursor.getString(10));
                map.put(DatabaseOpenHelper.PRODUCT_SUPPLIER, cursor.getString(11));
                product.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product;
    }

    public ArrayList<HashMap<String, String>> getProductsInfo(String product_id) {
        ArrayList<HashMap<String, String>> product = new ArrayList<>();
        SQLiteDatabase db = this.database;

        // ✅ Use parameterized query to avoid SQL injection
        String sql = "SELECT * FROM products WHERE product_id = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{product_id});

        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                // ✅ Use column names instead of hard-coded indexes
                map.put(DatabaseOpenHelper.PRODUCT_ID, cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_ID)));
                map.put(DatabaseOpenHelper.PRODUCT_NAME,cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_NAME)));
                map.put(DatabaseOpenHelper.PRODUCT_CODE,cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_CODE)));
                map.put(DatabaseOpenHelper.PRODUCT_CATEGORY, cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_CATEGORY)));
                map.put(DatabaseOpenHelper.PRODUCT_BUY, cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_BUY)));
                map.put(DatabaseOpenHelper.PRODUCT_PRICE, cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_PRICE)));
                map.put(DatabaseOpenHelper.PRODUCT_STOCK,cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_STOCK)));
                map.put(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED,cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_IS_WEIGHTED)));
                map.put(DatabaseOpenHelper.PRODUCT_UNIT_ID, cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_UNIT_ID)));
                map.put(DatabaseOpenHelper.PRODUCT_LAST_UPDATE,cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_LAST_UPDATE)));
                map.put(DatabaseOpenHelper.PRODUCT_INFORMATION,cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_INFORMATION)));
                map.put(DatabaseOpenHelper.PRODUCT_SUPPLIER,  cursor.getString(cursor.getColumnIndexOrThrow(DatabaseOpenHelper.PRODUCT_SUPPLIER)));
                product.add(map);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return product;
    }

    // EditProductActivity
    public String getCategoryName(String category_id) {
        String product_category = "n/a";
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM product_category WHERE category_id=" + category_id + "", null);
        if (cursor.moveToFirst()) {
            do {
                product_category = cursor.getString(1);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product_category;
    }

    public String getWeightUnitName(String weight_unit_id) {
        String weight_unit_name = "n/a";
        SQLiteDatabase sqLiteDatabase = this.database;

        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM product_weight WHERE weight_id = ?",new String[]{ weight_unit_id });

        if (cursor.moveToFirst()) {
            weight_unit_name = cursor.getString(2); // column index 2
        }

        cursor.close();
        sqLiteDatabase.close();
        return weight_unit_name;
    }

    // EditProductActivity
    public String getSupplierName(String suppliers_id) {
        String supplier_name = "n/a";
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM suppliers WHERE supplier_id=" + suppliers_id + "", null);
        if (cursor.moveToFirst()) {
            do {
                supplier_name = cursor.getString(1);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return supplier_name;
    }

    // EditProductActivity
    public boolean updateProduct(String product_name, String product_code, String product_category, String product_buy, String product_stock, String product_price, String product_total_qty, String product_disc_qty, String product_weight, String weight_unit_id, String product_last_update, String product_information, String product_supplier, String product_id) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.PRODUCT_NAME, product_name);
        values.put(DatabaseOpenHelper.PRODUCT_CODE, product_code);
        values.put(DatabaseOpenHelper.PRODUCT_CATEGORY, product_category);
        values.put(DatabaseOpenHelper.PRODUCT_BUY, product_buy);
        values.put(DatabaseOpenHelper.PRODUCT_STOCK, product_stock);
        values.put(DatabaseOpenHelper.PRODUCT_PRICE, product_price);
        values.put(DatabaseOpenHelper.PRODUCT_UNIT_ID, weight_unit_id);
        values.put(DatabaseOpenHelper.PRODUCT_LAST_UPDATE, product_last_update);
        values.put(DatabaseOpenHelper.PRODUCT_INFORMATION, product_information);
        values.put(DatabaseOpenHelper.PRODUCT_SUPPLIER, product_supplier);
        SQLiteDatabase sQLiteDatabase = this.database;
        String[] strArr = {product_id};
        this.database.isOpen();
        return ((long) sQLiteDatabase.update("products", values, "product_id=?", strArr)) != -1;
    }
    /*/DATA*/

    /*PRINT*/
    // OrderAdapter
    public boolean updateOrder(String invoiceId, String orderStatus) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(DatabaseOpenHelper.ORDER_DETAILS_ORDER_STATUS, orderStatus);
        contentValues.put(DatabaseOpenHelper.ORDER_LIST_STATUS, orderStatus);
        this.database.update("order_details", contentValues, "invoice_id=?", new String[]{invoiceId});
        long l = this.database.update("order_list", contentValues, "invoice_id=?", new String[]{invoiceId});
        this.database.close();
        return (l == 1L);
    }

    // OrdersActivity
    public ArrayList<HashMap<String, String>> getOrderList() {
        ArrayList<HashMap<String, String>> orderList = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM "+DatabaseOpenHelper.TABLE_ORDER_LIST+" ORDER BY order_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.INVOICE_ID, cursor.getString(1));
                map.put(DatabaseOpenHelper.ORDER_LIST_DATE, cursor.getString(2));
                map.put(DatabaseOpenHelper.ORDER_LIST_TIME, cursor.getString(3));
                map.put(DatabaseOpenHelper.ORDER_LIST_TYPE, cursor.getString(4));
                map.put(DatabaseOpenHelper.ORDER_LIST_PAYMENT_METHOD, cursor.getString(5));
                map.put(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_NAME, cursor.getString(6));
                map.put(DatabaseOpenHelper.ORDER_LIST_TAX, cursor.getString(8));
                map.put(DatabaseOpenHelper.ORDER_LIST_DISCOUNT, cursor.getString(9));
                map.put(DatabaseOpenHelper.ORDER_LIST_STATUS, cursor.getString(10));
                map.put(DatabaseOpenHelper.ONLINE_SYN, cursor.getString(11));
                orderList.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return orderList;
    }

    // OrdersActivity
    @SuppressLint("Range")
    public ArrayList<HashMap<String, String>> searchOrderList(String s) {
        ArrayList<HashMap<String, String>> orderList = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM order_list WHERE customer_name LIKE '%" + s + "%' OR invoice_id LIKE '%" + s + "%' OR order_date LIKE '%" + s + "%'  OR order_status LIKE '%" + s + "%' ORDER BY order_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.INVOICE_ID, cursor.getString(1));
                map.put(DatabaseOpenHelper.ORDER_LIST_DATE, cursor.getString(2));
                map.put(DatabaseOpenHelper.ORDER_LIST_TIME, cursor.getString(3));
                map.put(DatabaseOpenHelper.ORDER_LIST_TYPE, cursor.getString(4));
                map.put(DatabaseOpenHelper.ORDER_LIST_PAYMENT_METHOD, cursor.getString(5));
                map.put(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_NAME, cursor.getString(6));
                map.put(DatabaseOpenHelper.ORDER_LIST_TAX, cursor.getString(7));
                map.put(DatabaseOpenHelper.ORDER_LIST_DISCOUNT, cursor.getString(8));
                map.put(DatabaseOpenHelper.ORDER_LIST_STATUS, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_STATUS)));
                orderList.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return orderList;
    }

    // OrderDetailsActivity
    public ArrayList<HashMap<String, String>> getOrderDetailsList(String order_id) {
        ArrayList<HashMap<String, String>> orderDetailsList = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM order_details WHERE invoice_id='" + order_id + "' ORDER BY order_details_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME, cursor.getString(2));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_WEIGHT, cursor.getString(3));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY, cursor.getString(4));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE, cursor.getString(5));
                orderDetailsList.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return orderDetailsList;
    }

    // OrderDetailsActivity
    public double totalOrderPrice(String invoice_id) {
        double total_price = Utils.DOUBLE_EPSILON;
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM order_details WHERE invoice_id='" + invoice_id + "'", null);
        if (cursor.moveToFirst()) {
            do {
                double parseInt = (double) Integer.parseInt(cursor.getString(4));
                double price = Double.parseDouble(cursor.getString(5));
                Double.isNaN(parseInt);
                total_price += parseInt * price;
            } while (cursor.moveToNext());
        } else {
            total_price = Utils.DOUBLE_EPSILON;
        }
        cursor.close();
        this.database.close();
        return total_price;
    }
    /*/PRINT*/

    /*SHOP*/
    // ShopInformationActivity
    public ArrayList<HashMap<String, String>> getShopInformationOld() {
        ArrayList<HashMap<String, String>> shop_info = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM shop", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.SHOP_NAME, cursor.getString(1));
                map.put(DatabaseOpenHelper.SHOP_CONTACT, cursor.getString(2));
                map.put(DatabaseOpenHelper.SHOP_EMAIL, cursor.getString(3));
                map.put(DatabaseOpenHelper.SHOP_ADDRESS, cursor.getString(4));
                map.put(DatabaseOpenHelper.SHOP_CURRENCY, cursor.getString(5));
                map.put(DatabaseOpenHelper.SHOP_TAX, cursor.getString(6));
                shop_info.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return shop_info;
    }

    public ArrayList<HashMap<String, String>> getShopInformationDELETE() {
        ArrayList<HashMap<String, String>> shop_info = new ArrayList<>();
        HashMap<String, String> map = new HashMap<>();
        String[] keys = {
                "shop_name", "shop_phone", "shop_email", "shop_address", "currency", "Tax Percent", "shop_website"
        };
        // Loop through each key and retrieve its value from the settings table
        for (String key : keys) {
            Cursor cursor = this.database.rawQuery(
                    "SELECT " + DatabaseOpenHelper.settingcol2 + " FROM " + DatabaseOpenHelper.TABLE_TERMINAL_SETTINGS +
                            " WHERE " + DatabaseOpenHelper.settingcol1 + " = ?", new String[]{key}
            );
            if (cursor.moveToFirst()) {
                map.put(key, cursor.getString(0));
            }
            cursor.close();
        }
        // Add the map to the shop_info list
        shop_info.add(map);
        this.database.close();
        return shop_info;
    }

    // Add these methods to your DatabaseAccess class

    public HashMap<String, String> getShopInformation() {
        HashMap<String, String> map = new HashMap<>();

        // Get ALL settings from the table dynamically
        Cursor cursor = this.database.rawQuery(
                "SELECT " + DatabaseOpenHelper.settingcol1 + ", " + DatabaseOpenHelper.settingcol2 +
                        " FROM " + DatabaseOpenHelper.TABLE_TERMINAL_SETTINGS, null
        );

        if (cursor.moveToFirst()) {
            do {
                String key = cursor.getString(0);  // setting name
                String value = cursor.getString(1); // setting value
                map.put(key, value);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return map;
    }

    public boolean updateSetting(String key, String value) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.settingcol2, value);

        int rowsAffected = this.database.update(
                DatabaseOpenHelper.TABLE_TERMINAL_SETTINGS,
                values,
                DatabaseOpenHelper.settingcol1 + " = ?",
                new String[]{key}
        );

        return rowsAffected > 0;
    }
    // ShopInformationActivity
    public boolean updateShopInformation(String shop_name, String shop_contact, String shop_email, String shop_address, String shop_currency, String shop_tax, String shop_server_ip, String shop_server_port) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.SHOP_NAME, shop_name);
        values.put(DatabaseOpenHelper.SHOP_CONTACT, shop_contact);
        values.put(DatabaseOpenHelper.SHOP_EMAIL, shop_email);
        values.put(DatabaseOpenHelper.SHOP_ADDRESS, shop_address);
        values.put(DatabaseOpenHelper.SHOP_CURRENCY, shop_currency);
        values.put(DatabaseOpenHelper.SHOP_TAX, shop_tax);
        values.put(DatabaseOpenHelper.SHOP_SERVER_IP, shop_server_ip);
        values.put(DatabaseOpenHelper.SHOP_SERVER_PORT, shop_server_port);
        long check = (long) this.database.update("shop", values, "shop_id=? ", new String[]{"1"});
        this.database.close();
        return check != -1;
    }
    /*/SHOP*/




    // For discrete items (count)
    public boolean updateProductStock(String productName, int newStock) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.PRODUCT_STOCK, newStock);

        long check = this.database.update(
                DatabaseOpenHelper.TABLE_PRODUCT,
                values,
                DatabaseOpenHelper.PRODUCT_NAME + "=?",
                new String[]{productName}
        );

        this.database.close();
        return check != -1;
    }

    // For weighted items (kg)
    public boolean updateProductStockWeight(String productName, double newStockWeight) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.PRODUCT_STOCK, newStockWeight);

        long check = this.database.update(
                DatabaseOpenHelper.TABLE_PRODUCT,
                values,
                DatabaseOpenHelper.PRODUCT_NAME + "=?",
                new String[]{productName}
        );

        this.database.close();
        return check > 0; // safer: update() returns number of rows affected
    }




    public ArrayList<HashMap<String, String>> searchProductCategory(String s) {
        ArrayList<HashMap<String, String>> product_category = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM product_category WHERE category_name LIKE '%" + s + "%' ORDER BY category_id DESC ", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.CATEGORY_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.CATEGORY_NAME, cursor.getString(1));
                product_category.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product_category;
    }

    // CategoryAdapter
    public boolean deleteCategory(String category_id) {
        long check = (long) this.database.delete(DatabaseOpenHelper.TABLE_CATEGORY, "category_id=?", new String[]{category_id});
        this.database.close();
        return check == 1;
    }

    // EditCategoryActivity
    public boolean updateCategory(String category_id, String category_name) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.CATEGORY_NAME, category_name);
        long check = (long) this.database.update(DatabaseOpenHelper.TABLE_CATEGORY, values, "category_id=? ", new String[]{category_id});
        this.database.close();
        return check != -1;
    }

    // AddCategoryActivity
    public boolean addCategory(String category_name) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.CATEGORY_NAME, category_name);
        long check = this.database.insert(DatabaseOpenHelper.TABLE_CATEGORY, null, values);
        this.database.close();
        return check != -1;
    }
    public boolean addCategory(String id, String name) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.CATEGORY_ID, id);
        values.put(DatabaseOpenHelper.CATEGORY_NAME, name);
        long check = this.database.insert(DatabaseOpenHelper.TABLE_CATEGORY, null, values);
        return check != -1;
    }


    public boolean isCategoryExists(String categoryID, String categoryName) {
        String query = "SELECT COUNT(*) FROM " + DatabaseOpenHelper.TABLE_CATEGORY + " WHERE " + DatabaseOpenHelper.CATEGORY_NAME + " = ? OR " + DatabaseOpenHelper.CATEGORY_ID + " = ?";
        Cursor cursor = this.database.rawQuery(query, new String[]{categoryName, categoryID});

        if (cursor != null) {
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();
            return count > 0;
        } else {
            System.out.println(categoryName + " irimo nakare");
            return false;
        }
    }

    /*/CATEGORIES*/

    /*WEIGHT*/
    // WeightActivity
    public ArrayList<HashMap<String, String>> searchProductWeight(String s) {
        ArrayList<HashMap<String, String>> product_weight_unit = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM product_weight WHERE weight_unit LIKE '%" + s + "%' ORDER BY weight_id DESC ", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.WEIGHT_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.WEIGHT_UNIT, cursor.getString(1));
                product_weight_unit.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return product_weight_unit;
    }

    // WeightAdapter
    public boolean deleteWeight(String weight_id) {
        long check = (long) this.database.delete(DatabaseOpenHelper.TABLE_WEIGHT, "weight_id=?", new String[]{weight_id});
        this.database.close();
        return check == 1;
    }

    // AddWeightActivity
    public boolean addWeightUnit(String unit_name) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.WEIGHT_UNIT, unit_name);
        long check = this.database.insert(DatabaseOpenHelper.TABLE_WEIGHT, null, values);
        this.database.close();
        return check != -1;
    }

    public boolean addWeightUnit(String uuid, String name) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.WEIGHT_UID, uuid);
        values.put(DatabaseOpenHelper.WEIGHT_UNIT, name);
        long check = this.database.insert(DatabaseOpenHelper.TABLE_WEIGHT, null, values);
        return check != -1;
    }


    public boolean isWeightUnitExists(String uuid, String name) {
        String query = "SELECT COUNT(*) FROM " + DatabaseOpenHelper.TABLE_WEIGHT + " WHERE " + DatabaseOpenHelper.WEIGHT_UID + " = ? OR " + DatabaseOpenHelper.WEIGHT_UNIT + " = ?";
        Cursor cursor = this.database.rawQuery(query, new String[]{uuid, name});

        if (cursor != null) {
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();
            return count > 0;
        } else {
            System.out.println(name + " irimo nakare");
            return false;
        }
    }




    // EditWeightActivity
    public boolean updateWeight(String unit_id, String unit_name) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.WEIGHT_UNIT, unit_name);
        long check = (long) this.database.update(DatabaseOpenHelper.TABLE_WEIGHT, values, "weight_id=? ", new String[]{unit_id});
        this.database.close();
        return check != -1;
    }
    /*/WEIGHT*/

    /*PAYMENT_METHOD*/
    // PaymentMethodAdapter
    public boolean deletePaymentMethod(String payment_method_id) {
        long check = (long) this.database.delete("payment_method", "payment_method_id=?", new String[]{payment_method_id});
        this.database.close();
        return check == 1;
    }

    // PaymentMethodActivity
    public ArrayList<HashMap<String, String>> searchPaymentMethod(String s) {
        ArrayList<HashMap<String, String>> payment_method = new ArrayList<>();
        SQLiteDatabase sQLiteDatabase = this.database;
        Cursor cursor = sQLiteDatabase.rawQuery("SELECT * FROM payment_method WHERE payment_method_name LIKE '%" + s + "%' ORDER BY payment_method_id DESC ", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.PAYMENT_METHOD_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.PAYMENT_METHOD_NAME, cursor.getString(1));
                payment_method.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return payment_method;
    }

    // AddPaymentMethodActivity
    public boolean addPaymentMethod(String payment_method_name) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.PAYMENT_METHOD_NAME, payment_method_name);
        long check = this.database.insert("payment_method", null, values);
        this.database.close();
        return check != -1;
    }

    // EditPaymentMethodActivity
    public boolean updatePaymentMethod(String payment_method_id, String payment_method_name) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.PAYMENT_METHOD_NAME, payment_method_name);
        long check = (long) this.database.update("payment_method", values, "payment_method_id=? ", new String[]{payment_method_id});
        this.database.close();
        return check != -1;
    }
    /*/PAYMENT_METHOD*/

    /*EXPENSE*/
    // ExpenseAdapter
    public boolean deleteExpense(String expense_id) {
        long check = (long) this.database.delete("expense", "expense_id=?", new String[]{expense_id});
        this.database.close();
        return check == 1;
    }

    // ExpenseActivity + ExpenseReportActivity
    @SuppressLint("Range")
    public ArrayList<HashMap<String, String>> getAllExpense() {
        ArrayList<HashMap<String, String>> expense = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM expense ORDER BY expense_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.EXPENSE_ID, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_ID)));
                map.put(DatabaseOpenHelper.EXPENSE_NAME, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_NAME)));
                map.put(DatabaseOpenHelper.EXPENSE_NOTE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_NOTE)));
                map.put(DatabaseOpenHelper.EXPENSE_AMOUNT, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_AMOUNT)));
                map.put(DatabaseOpenHelper.EXPENSE_DATE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_DATE)));
                map.put(DatabaseOpenHelper.EXPENSE_TIME, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_TIME)));
                expense.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return expense;
    }

    // ExpenseActivity
    @SuppressLint("Range")
    public ArrayList<HashMap<String, String>> searchExpense(String s) {
        ArrayList<HashMap<String, String>> expense = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM expense WHERE expense_name LIKE '%" + s + "%' OR expense_note LIKE '%" + s + "%' ORDER BY expense_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.EXPENSE_ID, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_ID)));
                map.put(DatabaseOpenHelper.EXPENSE_NAME, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_NAME)));
                map.put(DatabaseOpenHelper.EXPENSE_NOTE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_NOTE)));
                map.put(DatabaseOpenHelper.EXPENSE_AMOUNT, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_AMOUNT)));
                map.put(DatabaseOpenHelper.EXPENSE_DATE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_DATE)));
                map.put(DatabaseOpenHelper.EXPENSE_TIME, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_TIME)));
                expense.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return expense;
    }

    // AddExpenseActivity
    public boolean addExpense(String expense_name, String expense_amount, String expense_note, String date, String time) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.EXPENSE_NAME, expense_name);
        values.put(DatabaseOpenHelper.EXPENSE_AMOUNT, expense_amount);
        values.put(DatabaseOpenHelper.EXPENSE_NOTE, expense_note);
        values.put(DatabaseOpenHelper.EXPENSE_DATE, date);
        values.put(DatabaseOpenHelper.EXPENSE_TIME, time);
        long check = this.database.insert("expense", null, values);
        this.database.close();
        return check != -1;
    }

    // EditExpenseActivity
    public boolean updateExpense(String expense_id, String expense_name, String expense_amount, String expense_note, String date, String time) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.EXPENSE_NAME, expense_name);
        values.put(DatabaseOpenHelper.EXPENSE_AMOUNT, expense_amount);
        values.put(DatabaseOpenHelper.EXPENSE_NOTE, expense_note);
        values.put(DatabaseOpenHelper.EXPENSE_DATE, date);
        values.put(DatabaseOpenHelper.EXPENSE_TIME, time);
        long check = (long) this.database.update("expense", values, "expense_id=?", new String[]{expense_id});
        this.database.close();
        return check != -1;
    }
    /*/EXPENSE*/

    /*REPORT*/
    // SalesReportActivity
    public ArrayList<HashMap<String, String>> getAllSalesItems() {
        ArrayList<HashMap<String, String>> orderDetailsList = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' ORDER BY order_details_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME, cursor.getString(2));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_WEIGHT, cursor.getString(3));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY, cursor.getString(4));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE, cursor.getString(5));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_ORDER_DATE, cursor.getString(6));
                orderDetailsList.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return orderDetailsList;
    }

    // SalesReportActivity + SalesGraphActivity
    public double getTotalOrderPrice(String type) {
        Cursor cursor;
        double total_price = Utils.DOUBLE_EPSILON;
        switch (type) {
            case DatabaseOpenHelper.DAILY:
                String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());
                SQLiteDatabase sqLiteDatabase = this.database;
                cursor = sqLiteDatabase.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' AND product_order_date='" + currentDate + "' ORDER BY order_details_id DESC", null);
                break;
            case DatabaseOpenHelper.MONTHLY:
                String currentMonth = new SimpleDateFormat("MM", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' AND strftime('%m', product_order_date) = '" + currentMonth + "' ", null);
                break;
            case DatabaseOpenHelper.YEARLY:
                String currentYear = new SimpleDateFormat("yyyy", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' AND strftime('%Y', product_order_date) = '" + currentYear + "' ", null);
                break;
            default:
                cursor = this.database.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' ", null);
                break;
        }
        if (cursor.moveToFirst()) {
            do {
                double parseInt = (double) Integer.parseInt(cursor.getString(4));
                double price = Double.parseDouble(cursor.getString(5));
                Double.isNaN(parseInt);
                total_price += parseInt * price;
            } while (cursor.moveToNext());
        } else {
            total_price = Utils.DOUBLE_EPSILON;
        }
        cursor.close();
        this.database.close();
        return total_price;
    }

    // SalesReportActivity + SalesGraphActivity
    @SuppressLint("Range")
    public double getTotalTax(String type) {
        Cursor cursor;
        double total_tax = Utils.DOUBLE_EPSILON;
        switch (type) {
            case DatabaseOpenHelper.DAILY:
                String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());
                SQLiteDatabase sqLiteDatabase = this.database;
                cursor = sqLiteDatabase.rawQuery("SELECT * FROM order_list WHERE order_status='Completed' AND order_date='" + currentDate + "' ORDER BY order_id DESC", null);
                break;
            case DatabaseOpenHelper.MONTHLY:
                String currentMonth = new SimpleDateFormat("MM", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM order_list WHERE order_status='Completed' AND strftime('%m', order_date) = '" + currentMonth + "' ", null);
                break;
            case DatabaseOpenHelper.YEARLY:
                String currentYear = new SimpleDateFormat("yyyy", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM order_list WHERE order_status='Completed' AND strftime('%Y', order_date) = '" + currentYear + "' ", null);
                break;
            default:
                cursor = this.database.rawQuery("SELECT * FROM order_list WHERE order_status='Completed' ", null);
                break;
        }
        if (cursor.moveToFirst()) {
            do {
                total_tax += Double.parseDouble(cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_TAX)));
            } while (cursor.moveToNext());
        } else {
            total_tax = Utils.DOUBLE_EPSILON;
        }
        cursor.close();
        this.database.close();
        return total_tax;
    }

    // SalesReportActivity + SalesGraphActivity
    public double getTotalDiscount(String type) {
        Cursor cursor;
        double total_discount = Utils.DOUBLE_EPSILON;
        switch (type) {
            case DatabaseOpenHelper.DAILY:
                String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());
                SQLiteDatabase sqLiteDatabase = this.database;
                cursor = sqLiteDatabase.rawQuery("SELECT * FROM order_list WHERE order_status='Completed' AND order_date='" + currentDate + "' ORDER BY order_id DESC", null);
                break;
            case DatabaseOpenHelper.MONTHLY:
                String currentMonth = new SimpleDateFormat("MM", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM order_list WHERE order_status='Completed' AND strftime('%m', order_date) = '" + currentMonth + "' ", null);
                break;
            case DatabaseOpenHelper.YEARLY:
                String currentYear = new SimpleDateFormat("yyyy", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM order_list WHERE order_status='Completed' AND strftime('%Y', order_date) = '" + currentYear + "' ", null);
                break;
            default:
                cursor = this.database.rawQuery("SELECT * FROM order_list WHERE order_status='Completed'", null);
                break;
        }
        if (cursor.moveToFirst()) {
            do {
                total_discount += Double.parseDouble(cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_DISCOUNT)));
            } while (cursor.moveToNext());
        } else {
            total_discount = Utils.DOUBLE_EPSILON;
        }
        cursor.close();
        this.database.close();
        return total_discount;
    }

    // SalesReportActivity
    public ArrayList<HashMap<String, String>> getSalesReport(String type) {
        ArrayList<HashMap<String, String>> orderDetailsList = new ArrayList<>();
        Cursor cursor = null;
        switch (type) {
            case "all":
                cursor = this.database.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' ORDER BY order_details_id DESC", null);
                break;
            case DatabaseOpenHelper.DAILY:
                String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());
                SQLiteDatabase sqLiteDatabase = this.database;
                cursor = sqLiteDatabase.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' AND product_order_date='" + currentDate + "' ORDER BY order_Details_id DESC", null);
                break;
            case DatabaseOpenHelper.MONTHLY:
                String currentMonth = new SimpleDateFormat("MM", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' AND strftime('%m', product_order_date) = '" + currentMonth + "' ", null);
                break;
            case DatabaseOpenHelper.YEARLY:
                String currentYear = new SimpleDateFormat("yyyy", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' AND strftime('%Y', product_order_date) = '" + currentYear + "' ", null);
                break;
        }
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME, cursor.getString(2));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_WEIGHT, cursor.getString(3));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY, cursor.getString(4));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE, cursor.getString(5));
                map.put(DatabaseOpenHelper.ORDER_DETAILS_ORDER_DATE, cursor.getString(6));
                orderDetailsList.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return orderDetailsList;
    }

    // ExpenseReportActivity + ExpenseGraphActivity
    public double getTotalExpense(String type) {
        Cursor cursor;
        double total_cost = Utils.DOUBLE_EPSILON;
        switch (type) {
            case DatabaseOpenHelper.DAILY:
                String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());
                SQLiteDatabase sqLiteDatabase = this.database;
                cursor = sqLiteDatabase.rawQuery("SELECT * FROM expense WHERE expense_date='" + currentDate + "' ORDER BY expense_id DESC", null);
                break;
            case DatabaseOpenHelper.MONTHLY:
                String currentMonth = new SimpleDateFormat("MM", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM expense WHERE strftime('%m', expense_date) = '" + currentMonth + "' ", null);
                break;
            case DatabaseOpenHelper.YEARLY:
                String currentYear = new SimpleDateFormat("yyyy", Locale.ENGLISH).format(new Date());
                cursor = this.database.rawQuery("SELECT * FROM expense WHERE strftime('%Y', expense_date) = '" + currentYear + "' ", null);
                break;
            default:
                cursor = this.database.rawQuery("SELECT * FROM expense", null);
                break;
        }
        if (cursor.moveToFirst()) {
            do {
                total_cost += Double.parseDouble(cursor.getString(3));
            } while (cursor.moveToNext());
        } else {
            total_cost = Utils.DOUBLE_EPSILON;
        }
        cursor.close();
        this.database.close();
        return total_cost;
    }

    // ExpenseReportActivity
    @SuppressLint("Range")
    public ArrayList<HashMap<String, String>> getExpenseReport(String type) {
        ArrayList<HashMap<String, String>> orderDetailsList = new ArrayList<>();
        Cursor cursor = null;
        switch (type) {
            case "all":
                cursor = this.database.rawQuery("SELECT * FROM expense ORDER BY expense_id DESC", null);
                break;
            case DatabaseOpenHelper.DAILY:
                String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());
                SQLiteDatabase sqLiteDatabase = this.database;
                Log.d("DAILY", currentDate);
                cursor = sqLiteDatabase.rawQuery("SELECT * FROM expense WHERE expense_date='" + currentDate + "' ORDER BY expense_id DESC", null);
                break;
            case DatabaseOpenHelper.MONTHLY:
                String currentMonth = new SimpleDateFormat("MM", Locale.ENGLISH).format(new Date());
                Log.d("MONTHLY", currentMonth);
                cursor = this.database.rawQuery("SELECT * FROM expense WHERE strftime('%m', expense_date) = '" + currentMonth + "' ", null);
                break;
            case DatabaseOpenHelper.YEARLY:
                String currentYear = new SimpleDateFormat("yyyy", Locale.ENGLISH).format(new Date());
                Log.d("YEARLY", currentYear);
                cursor = this.database.rawQuery("SELECT * FROM expense WHERE strftime('%Y', expense_date) = '" + currentYear + "' ", null);
                break;
        }
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.EXPENSE_ID, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_ID)));
                map.put(DatabaseOpenHelper.EXPENSE_NAME, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_NAME)));
                map.put(DatabaseOpenHelper.EXPENSE_NOTE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_NOTE)));
                map.put(DatabaseOpenHelper.EXPENSE_AMOUNT, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_AMOUNT)));
                map.put(DatabaseOpenHelper.EXPENSE_DATE, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_DATE)));
                map.put(DatabaseOpenHelper.EXPENSE_TIME, cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.EXPENSE_TIME)));
                orderDetailsList.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return orderDetailsList;
    }

    // SalesGraphActivity
    public float getMonthlySalesAmount(String month, String getYear) {
        float total_price = 0.0f;
        Cursor cursor = this.database.rawQuery("SELECT * FROM order_details WHERE order_status='Completed' AND strftime('%m', product_order_date) = '" + month + "' AND strftime('%Y', product_order_date) = '" + getYear + "'  ", null);
        if (cursor.moveToFirst()) {
            do {
                total_price += ((float) Integer.parseInt(cursor.getString(4))) * Float.parseFloat(cursor.getString(5));
            } while (cursor.moveToNext());
        } else {
            total_price = 0.0f;
        }
        cursor.close();
        this.database.close();
        Log.d("total_price", "" + total_price);
        return total_price;
    }

    // ExpenseGraphActivity
    public float getMonthlyExpenseAmount(String month, String getYear) {
        float total_cost = 0.0f;
        Cursor cursor = this.database.rawQuery("SELECT * FROM expense WHERE strftime('%m', expense_date) = '" + month + "' AND strftime('%Y', expense_date) = '" + getYear + "'  ", null);
        if (cursor.moveToFirst()) {
            do {
                total_cost += Float.parseFloat(cursor.getString(3));
            } while (cursor.moveToNext());
        } else {
            total_cost = 0.0f;
        }
        cursor.close();
        this.database.close();
        Log.d("total_price", "" + total_cost);
        return total_cost;
    }
    /*/REPORT*/

    /*CUSTOMERS*/
    // CustomersActivity + ProductCart
    public ArrayList<HashMap<String, String>> getCustomers() {
        ArrayList<HashMap<String, String>> customer = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM customers ORDER BY customer_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.CUSTOMER_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.CUSTOMER_NAME, cursor.getString(1));
                map.put(DatabaseOpenHelper.CUSTOMER_ADDRESS, cursor.getString(2));
                map.put(DatabaseOpenHelper.CUSTOMER_HP, cursor.getString(3));
                map.put(DatabaseOpenHelper.CUSTOMER_WA, cursor.getString(4));
                map.put(DatabaseOpenHelper.CUSTOMER_ACCOUNT, cursor.getString(5));
                map.put(DatabaseOpenHelper.CUSTOMER_INFORMATION, cursor.getString(6));
                map.put(DatabaseOpenHelper.CUSTOMER_LAST_UPDATE, cursor.getString(7));
                customer.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return customer;
    }

    // CustomersActivity
    public ArrayList<HashMap<String, String>> searchCustomers(String s) {
        ArrayList<HashMap<String, String>> customer = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM customers WHERE customer_name LIKE '%" + s + "%' ORDER BY customer_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.CUSTOMER_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.CUSTOMER_NAME, cursor.getString(1));
                map.put(DatabaseOpenHelper.CUSTOMER_ADDRESS, cursor.getString(2));
                map.put(DatabaseOpenHelper.CUSTOMER_HP, cursor.getString(3));
                map.put(DatabaseOpenHelper.CUSTOMER_WA, cursor.getString(4));
                map.put(DatabaseOpenHelper.CUSTOMER_ACCOUNT, cursor.getString(5));
                map.put(DatabaseOpenHelper.CUSTOMER_INFORMATION, cursor.getString(6));
                map.put(DatabaseOpenHelper.CUSTOMER_LAST_UPDATE, cursor.getString(7));
                customer.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return customer;
    }

    // CustomerAdapter
    public boolean deleteCustomer(String customer_id) {
        long check = (long) this.database.delete("customers", "customer_id=?", new String[]{customer_id});
        this.database.close();
        return check == 1;
    }

    // AddCustomersActivity
    public boolean addCustomer(String customer_name, String customer_address, String customer_hp, String customer_wa, String customer_account, String customer_information, String customer_last_update) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.CUSTOMER_NAME, customer_name);
        values.put(DatabaseOpenHelper.CUSTOMER_ADDRESS, customer_address);
        values.put(DatabaseOpenHelper.CUSTOMER_HP, customer_hp);
        values.put(DatabaseOpenHelper.CUSTOMER_WA, customer_wa);
        values.put(DatabaseOpenHelper.CUSTOMER_ACCOUNT, customer_account);
        values.put(DatabaseOpenHelper.CUSTOMER_INFORMATION, customer_information);
        values.put(DatabaseOpenHelper.CUSTOMER_LAST_UPDATE, customer_last_update);
        long check = this.database.insert("customers", null, values);
        this.database.close();
        return check != -1;
    }

    // EditCustomersActivity
    public boolean updateCustomer(String customer_id, String customer_name, String customer_address, String customer_hp, String customer_wa, String customer_account, String customer_information, String customer_last_update) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.CUSTOMER_NAME, customer_name);
        values.put(DatabaseOpenHelper.CUSTOMER_ADDRESS, customer_address);
        values.put(DatabaseOpenHelper.CUSTOMER_HP, customer_hp);
        values.put(DatabaseOpenHelper.CUSTOMER_WA, customer_wa);
        values.put(DatabaseOpenHelper.CUSTOMER_ACCOUNT, customer_account);
        values.put(DatabaseOpenHelper.CUSTOMER_INFORMATION, customer_information);
        values.put(DatabaseOpenHelper.CUSTOMER_LAST_UPDATE, customer_last_update);
        long check = (long) this.database.update("customers", values, " customer_id=? ", new String[]{customer_id});
        this.database.close();
        return check != -1;
    }
    /*/CUSTOMERS*/

    /*SUPPLIERS*/
    // SuppliersActivity
    public ArrayList<HashMap<String, String>> getSuppliers() {
        ArrayList<HashMap<String, String>> supplier = new ArrayList<>();
        Cursor cursor = this.database.rawQuery("SELECT * FROM suppliers ORDER BY supplier_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.SUPPLIER_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.SUPPLIER_NAME, cursor.getString(1));
                map.put(DatabaseOpenHelper.SUPPLIER_ADDRESS, cursor.getString(2));
                map.put(DatabaseOpenHelper.SUPPLIER_CONTACT, cursor.getString(3));
                map.put(DatabaseOpenHelper.SUPPLIER_FAX, cursor.getString(4));
                map.put(DatabaseOpenHelper.SUPPLIER_SALES, cursor.getString(5));
                map.put(DatabaseOpenHelper.SUPPLIER_HP, cursor.getString(6));
                map.put(DatabaseOpenHelper.SUPPLIER_ACCOUNT, cursor.getString(7));
                map.put(DatabaseOpenHelper.SUPPLIER_INFORMATION, cursor.getString(8));
                map.put(DatabaseOpenHelper.SUPPLIER_LAST_UPDATE, cursor.getString(9));
                supplier.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return supplier;
    }

    // SuppliersActivity
    public ArrayList<HashMap<String, String>> searchSuppliers(String s) {
        ArrayList<HashMap<String, String>> customer = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = this.database;
        Cursor cursor = sqLiteDatabase.rawQuery("SELECT * FROM suppliers WHERE supplier_name LIKE '%" + s + "%' ORDER BY supplier_id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put(DatabaseOpenHelper.SUPPLIER_ID, cursor.getString(0));
                map.put(DatabaseOpenHelper.SUPPLIER_NAME, cursor.getString(1));
                map.put(DatabaseOpenHelper.SUPPLIER_ADDRESS, cursor.getString(2));
                map.put(DatabaseOpenHelper.SUPPLIER_CONTACT, cursor.getString(3));
                map.put(DatabaseOpenHelper.SUPPLIER_FAX, cursor.getString(4));
                map.put(DatabaseOpenHelper.SUPPLIER_SALES, cursor.getString(5));
                map.put(DatabaseOpenHelper.SUPPLIER_HP, cursor.getString(6));
                map.put(DatabaseOpenHelper.SUPPLIER_ACCOUNT, cursor.getString(7));
                map.put(DatabaseOpenHelper.SUPPLIER_INFORMATION, cursor.getString(8));
                map.put(DatabaseOpenHelper.SUPPLIER_LAST_UPDATE, cursor.getString(9));
                customer.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        this.database.close();
        return customer;
    }

    // SupplierAdapter
    public boolean deleteSupplier(String customer_id) {
        long check = (long) this.database.delete("suppliers", "supplier_id=?", new String[]{customer_id});
        this.database.close();
        return check == 1;
    }

    public boolean isSupplierExists(String supplierName) {
        String query = "SELECT COUNT(*) FROM suppliers WHERE "+DatabaseOpenHelper.SUPPLIER_NAME+" = ?";
        Cursor cursor = this.database.rawQuery(query, new String[]{supplierName});

        if (cursor != null) {
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();
            return count > 0;
        } else {
            System.out.println(supplierName + " arimo nakare");
            return false;
        }
    }

    // AddSuppliersActivity
    public boolean addSupplier(String suppliers_name, String suppliers_address, String suppliers_contact, String suppliers_fax, String suppliers_sales, String suppliers_hp, String suppliers_account, String suppliers_information) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.SUPPLIER_NAME, suppliers_name);
        values.put(DatabaseOpenHelper.SUPPLIER_ADDRESS, suppliers_address);
        values.put(DatabaseOpenHelper.SUPPLIER_CONTACT, suppliers_contact);
        values.put(DatabaseOpenHelper.SUPPLIER_FAX, suppliers_fax);
        values.put(DatabaseOpenHelper.SUPPLIER_SALES, suppliers_sales);
        values.put(DatabaseOpenHelper.SUPPLIER_HP, suppliers_hp);
        values.put(DatabaseOpenHelper.SUPPLIER_ACCOUNT, suppliers_account);
        values.put(DatabaseOpenHelper.SUPPLIER_INFORMATION, suppliers_information);
//        values.put(DatabaseOpenHelper.SUPPLIER_LAST_UPDATE, suppliers_last_update);
        long check = this.database.insert("suppliers", null, values);
//        this.database.close();
        return check != -1;
    }

    public boolean updateSupplier(String suppliers_name, String suppliers_address, String suppliers_contact, String suppliers_fax, String suppliers_sales, String suppliers_hp, String suppliers_account, String suppliers_information) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.SUPPLIER_NAME, suppliers_name);
        values.put(DatabaseOpenHelper.SUPPLIER_ADDRESS, suppliers_address);
        values.put(DatabaseOpenHelper.SUPPLIER_CONTACT, suppliers_contact);
        values.put(DatabaseOpenHelper.SUPPLIER_FAX, suppliers_fax);
        values.put(DatabaseOpenHelper.SUPPLIER_SALES, suppliers_sales);
        values.put(DatabaseOpenHelper.SUPPLIER_HP, suppliers_hp);
        values.put(DatabaseOpenHelper.SUPPLIER_ACCOUNT, suppliers_account);
        values.put(DatabaseOpenHelper.SUPPLIER_INFORMATION, suppliers_information);
        long check = (long) this.database.update("suppliers", values, DatabaseOpenHelper.SUPPLIER_NAME+"=?", new String[]{suppliers_name});
        this.database.close();
        return check != -1;
    }

    public boolean updateSupplier(String id, String suppliers_name, String suppliers_address, String suppliers_contact, String suppliers_fax, String suppliers_sales, String suppliers_hp, String suppliers_account, String suppliers_information) {
        ContentValues values = new ContentValues();
        values.put(DatabaseOpenHelper.SUPPLIER_NAME, suppliers_name);
        values.put(DatabaseOpenHelper.SUPPLIER_ADDRESS, suppliers_address);
        values.put(DatabaseOpenHelper.SUPPLIER_CONTACT, suppliers_contact);
        values.put(DatabaseOpenHelper.SUPPLIER_FAX, suppliers_fax);
        values.put(DatabaseOpenHelper.SUPPLIER_SALES, suppliers_sales);
        values.put(DatabaseOpenHelper.SUPPLIER_HP, suppliers_hp);
        values.put(DatabaseOpenHelper.SUPPLIER_ACCOUNT, suppliers_account);
        values.put(DatabaseOpenHelper.SUPPLIER_INFORMATION, suppliers_information);
//        values.put(DatabaseOpenHelper.SUPPLIER_LAST_UPDATE, suppliers_last_update);
        long check = (long) this.database.update("suppliers", values, "supplier_id=?", new String[]{id});
        this.database.close();
        return check != -1;
    }


}