package com.aa.pos.transactions;

import static com.aa.pos.Configs.URL_SAVING_TRANSACTIONS;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.util.Log;

import com.aa.pos.Configs;
import com.aa.pos.VolleySingleton;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.database.DatabaseOpenHelper;
import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class TransactionManager {

    // A private static variable that holds the instance of the class
    private static TransactionManager instance;

    // A private constructor that prevents other classes from instantiating the class
    private TransactionManager() {
    }

    // A public static method that returns the instance of the class, creating it if necessary
    public static TransactionManager getInstance() {
        if (instance == null) {
            instance = new TransactionManager();
        }
        return instance;
    }

    DatabaseAccess myDabas;

//downloadRescue

//    public void downloadRescueTransactions(Context context, String user, TransactionDownloadCallback callback) {
//        String urlWithParams = Configs.createMainURL(context) + Configs.URL_RESCUE_TRANSACTIONS + "?username=" + user;
//        StringRequest stringRequest = new StringRequest(Request.Method.GET, urlWithParams,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        try {
//                            JSONArray array = new JSONArray(response);
//                            for (int i = 0; i < array.length(); i++) {
//                                JSONObject tran = array.getJSONObject(i);
//                                String success = myDabas.addTransactionRecord(
//                                        tran.getString("receipt"),
//                                        "",
//                                        new BigDecimal(tran.getString("amount")),
//                                        new BigDecimal(tran.getString("amount_other")),
//                                        tran.getString("currency"),
//                                        tran.getString("tran_ref"),
//                                        tran.getString("stan"),
//                                        tran.getString("time"),
//                                        tran.getString("vehicle"),
//                                        tran.getString("batch_redu"),
//                                        tran.getString("teller")
//                                );
//
//                                if (success == "failed to save trans record")
//                                    throw new Exception("Failed to save transaction");
//                                // Log the transaction
//                                Configs.logStaff("Tran shaa retrieve - "+ success);
//                            }
//                            // Invoke the callback after all transactions are processed
//                            callback.onDownloadComplete();
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            callback.onDownloadError(e);
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            callback.onDownloadError(e);
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        System.out.println("Error, "+error);
//                        callback.onDownloadError(error);
//                    }
//                });
//        Volley.newRequestQueue(context).add(stringRequest);
//    }

    // A public method that uploads the transactions to the server
//    @SuppressLint("Range")
////    public void upLoadTransactionsBack(Context context) {
//////        myDabas = new DatabaseAccess(context);
////
////        myDabas=DatabaseAccess.getInstance(context);
////
//////        myDabas.open();
////        Cursor cursor = myDabas.getUnsyncedBakTransactions();
////        if (cursor.moveToFirst()) {
////            do {
////                saveTransaction(
////                        context,
////                        "BAK",
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol1)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol2)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol3)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol4)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol5)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol6)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol7)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol8)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol9)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol10)),
////                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol11))
////                );
////            } while (cursor.moveToNext());
////        }
////    }
//    @SuppressLint("Range")
//    public void upLoadRescueTransactions(Context context, SharedPreferences sharedPreferences, TransactionUploadCallback callback ) {
//
//        myDabas=DatabaseAccess.getInstance(context);
//
//        Cursor cursor = myDabas.retrieveUserTransactions(sharedPreferences.getString("username", null));
//        if (cursor.moveToFirst()) {
//            do {
//                saveRescueTransaction(
//                        context,
//                        "OG",
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol1)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol2)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol3)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol4)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol5)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol6)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol7)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol8)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol9)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol10)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseHelper.transcol11)),
//                        callback
//                );
//            } while (cursor.moveToNext());
//        }
//    }

//    private void saveRescueTransaction(final Context context, String table, final String receipt_num, final String tran_type, final String tran_amount, final String amount_other,
//                                       final String tran_currency, final String tran_ref, final String stan, final String tran_time, final String sys_name,
//                                       final String batch_redu, final String tran_teller, final TransactionUploadCallback callback) {
//        myDabas = new DatabaseHelper(context);
//        String url = "api/save-rescue-transactions/";
//        StringRequest stringRequest = new StringRequest(Request.Method.POST, Configs.createMainURL(context) + url,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        try {
//                            JSONObject obj = new JSONObject(response);
//                            if (!obj.getBoolean("error")) {
//                                callback.onUploadComplete();
//                            }
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        callback.onUploadError(error);
//                    }
//                }) {
//
//            @Override
//            protected Map<String, String> getParams() throws AuthFailureError {
//                Map<String, String> params = new HashMap<>();
//                params.put("receipt", receipt_num);
//                params.put("amount", tran_amount);
//                params.put("currency", tran_currency);
//                params.put("time", tran_time);
//                params.put("tran_type", tran_type);
//                params.put("amount_other", amount_other);
//                params.put("tran_ref", tran_ref);
//                params.put("stan", stan);
//                params.put("vehicle", sys_name);
//                params.put("batch_redu", batch_redu);
//                params.put("teller", tran_teller);
//                return params;
//            }
//        };
//
//        Volley.newRequestQueue(context).add(stringRequest);
//        VolleySingleton.getInstance(context).getRequestQueue().getCache().remove( Configs.createMainURL(context) + url);
//
//    }

    @SuppressLint("Range")
    public void upLoadTransactions(Context context) {
//        myDabas=DatabaseAccess.getInstance(context);
//        Cursor cursor = myDabas.getUnsyncedInvoices();
//        if (cursor.moveToFirst()) {
//            do {
//                saveTransaction(
//                        context,
//                        "OG",
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_ID)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.INVOICE_ID)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_DATE)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_TIME)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_TYPE)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_PAYMENT_METHOD)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_NAME)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_PHONE)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_TAX)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_DISCOUNT)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_STATUS)),
//                        cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.TRAN_CASHIER))
//                );
//            } while (cursor.moveToNext());
//        }
    }
    private void saveTransactionOLD(final Context context, String table,
                                 String order_id, String invoice_id, String order_date, String order_time, String order_type, String order_payment_method, String customer_name,
                                 String customer_phone, String tax, String discount, String order_status, String cashier) {
        myDabas = DatabaseAccess.getInstance(context);

        // Create JSON object with parameters
        JSONObject params = new JSONObject();
        try {
            params.put("order_id", order_id);
            params.put("invoice_id", invoice_id);
            params.put("order_date", order_date);
            params.put("order_time", order_time);
            params.put("order_type", order_type);
            params.put("order_payment_method", order_payment_method);
            params.put("customer_name", customer_name);
            params.put("customer_phone", customer_phone);
            params.put("tax", tax);
            params.put("discount", discount);
            params.put("order_status", order_status);
            params.put("cashier", cashier);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, Configs.createMainURL(context) + URL_SAVING_TRANSACTIONS, params,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Configs.logStaff("saved happeooooooooooo");
                        try {
                            if (!response.getBoolean("error")) {
                                if (table.equals("OG"))
                                    myDabas.updateInvoiceSyncStatus(order_id);
                                else if (table.equals("BAK"))
                                    myDabas.deleteInvoice(order_id);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Configs.logStaff("failed connecting shamwari yangu on  " + Configs.createMainURL(context) + URL_SAVING_TRANSACTIONS);
                        Configs.logStaff("Error on volley sending transactions " + error.getMessage());
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        // Add the request to the Volley request queue
        Volley.newRequestQueue(context).add(jsonObjectRequest);
        VolleySingleton.getInstance(context).getRequestQueue().getCache().remove(Configs.createMainURL(context) + URL_SAVING_TRANSACTIONS);
    }

    @SuppressLint("Range")
    public void bulkUploadTransactions(Context context) {

        DecimalFormat df = new DecimalFormat("#.##"); // max 2 decimals

        myDabas = DatabaseAccess.getInstance(context);
        myDabas.open();
        Cursor cursor = myDabas.getUnsyncedInvoices();

        if (cursor == null || cursor.getCount() == 0) {
            // No unsynced invoices → don’t send request
            cursor.close();
            Configs.logStaff("No unsynced invoices, skipping bulk upload.");
            return;
        }

        JSONArray invoicesArray = new JSONArray();

        if (cursor.moveToFirst()) {
            do {
                JSONObject invoiceObj = new JSONObject();
                try {
                    String order_id = cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_ID));
                    String invoice_id = cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.INVOICE_ID));

                    // Invoice header
                    invoiceObj.put("order_id", order_id);
                    invoiceObj.put("invoice_id", invoice_id);
                    invoiceObj.put("order_date", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_DATE)));
                    invoiceObj.put("order_time", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_TIME)));
                    invoiceObj.put("order_type", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_TYPE)));
                    invoiceObj.put("order_payment_method", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_PAYMENT_METHOD)));
                    invoiceObj.put("customer_name", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_NAME)));
                    invoiceObj.put("customer_phone", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_PHONE)));
                    invoiceObj.put("tax", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_TAX)));
                    invoiceObj.put("discount", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_DISCOUNT)));
                    invoiceObj.put("order_status", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.ORDER_LIST_STATUS)));
                    invoiceObj.put("cashier", cursor.getString(cursor.getColumnIndex(DatabaseOpenHelper.TRAN_CASHIER)));

                    // Line items
                    JSONArray itemsArray = new JSONArray();
                    Cursor detailsCursor = myDabas.getInvoiceDetails(invoice_id);
                    if (detailsCursor.moveToFirst()) {
                        do {
                            JSONObject item = new JSONObject();
                            item.put("order_details_id", detailsCursor.getString(detailsCursor.getColumnIndex(DatabaseOpenHelper.ORDER_DETAILS_ID)));
                            item.put("product_name", detailsCursor.getString(detailsCursor.getColumnIndex(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME)));
                            item.put("product_qty", detailsCursor.getString(detailsCursor.getColumnIndex(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY)));
                            item.put("product_qty", df.format(Double.parseDouble(detailsCursor.getString(detailsCursor.getColumnIndex(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY))) ));
                            item.put("product_price", detailsCursor.getString(detailsCursor.getColumnIndex(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE)));
                            item.put("order_status", detailsCursor.getString(detailsCursor.getColumnIndex(DatabaseOpenHelper.ORDER_DETAILS_ORDER_STATUS)));
                            itemsArray.put(item);
                        } while (detailsCursor.moveToNext());
                    }
                    detailsCursor.close();

                    invoiceObj.put("items", itemsArray);

                    invoicesArray.put(invoiceObj);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } while (cursor.moveToNext());
        }
        cursor.close();




        // Only send if invoicesArray has data
        if (invoicesArray.length() > 0) {
            // Send bulk JSON
            JSONObject payload = new JSONObject();
            try {
                payload.put("invoices", invoicesArray);
            } catch (JSONException e) {
                e.printStackTrace();
            }

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    Configs.createMainURL(context) + Configs.URL_SAVING_BULK_TRANSACTIONS,
                    payload,
                    response -> {
                        try {
                            System.out.println("Bulk upload success: " + response.toString());

                            // Update invoice sync status
                            JSONArray savedInvoices = response.getJSONArray("saved");
                            for (int i = 0; i < savedInvoices.length(); i++) {
                                String savedOrderId = savedInvoices.getString(i);
                                myDabas.open();
                                myDabas.updateInvoiceSyncStatus(savedOrderId);
                            }


                            // ✅ Update product stock levels
                            JSONArray updatedProducts = response.getJSONArray("updated_products");
                            for (int j = 0; j < updatedProducts.length(); j++) {
                                JSONObject productObj = updatedProducts.getJSONObject(j);
                                String productName = productObj.getString("product_name");
                                boolean isWeighted = productObj.getBoolean("is_weighted");

                                if (isWeighted) {
                                    double newStock = productObj.getDouble("new_stock");
                                    myDabas.open();
                                    boolean u = myDabas.updateProductStockWeight(productName, newStock);
                                    Configs.logStaff("Update " + productName + " with : "+newStock +" :" + u);
                                } else {
                                    int newStock = productObj.getInt("new_stock");
                                    myDabas.open();
                                    boolean u = myDabas.updateProductStock(productName, newStock);
                                    Configs.logStaff("Update " + productName + " with : "+newStock +" :"+ u);
                                }
                            }



                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    },
                    error -> Configs.logStaff("Bulk upload failed: " + error.getMessage())
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            Volley.newRequestQueue(context).add(jsonObjectRequest);
        }
    }



}

