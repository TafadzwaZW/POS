package com.aa.pos;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.aa.pos.database.DatabaseAccess;

import es.dmoral.toasty.Toasty;

public class Configs {
    public static final String SERVER_IP = "197.221.242.114";
    public static final String SERVER_PORT  = "8446";
    public static final String URL_SUPPLIERS = "supplier.json";
    public static final String URL_CATEGORIES  = "category.json";
    public static final String URL_UNITS  = "unit.json";
    public static final String URL_PRODUCTS  = "product.json";
    public static final String URL_SETTINGS  = "settings.json";
    public static String shop_currency;
    public static String customer_name;



    public static final String URL_AUTHENTICATE_USER = "authenticate_user";
    public static final String URL_RESCUE_TRANSACTIONS = "api/save-rescue-transactions.json";
    public static final String URL_SAVING_TRANSACTIONS = "save-transactions/";
    public static final String URL_SAVING_BULK_TRANSACTIONS = "save-bulk-transactions/";
    public static final String URL_BACKUP_UPLOAD_TERMINAL_DB = "backup-upload-pos-db/";
    public static final String URL_BACKUP_DOWNLOAD_TERMINAL_DB = "backup-download-pos-db/";
    public static final String DEVICE_ID = "22303";



    public static String createMainURL(Context context) {
        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(context);
        databaseAccess.open();
        String URL =  "https://" + databaseAccess.getSetting("Server IP") + ":" + databaseAccess.getSetting("Server Port") + "/api/";
        return URL;
    }

    public static void updateReceiptCounters(Context context) {
        DatabaseAccess dbAccess = DatabaseAccess.getInstance(context);
        dbAccess.open();

        // Update values
        dbAccess.setSetting("receiptCounter", String.valueOf(Integer.parseInt(dbAccess.getSetting("receiptCounter")) + 1));
        dbAccess.setSetting("globalReceiptNumber", String.valueOf(Integer.parseInt(dbAccess.getSetting("globalReceiptNumber")) + 1));
        dbAccess.setSetting("invoiceNumber", String.valueOf(Integer.parseInt(dbAccess.getSetting("invoiceNumber")) + 1));

    }


    public static void loadAllDetails(Context context) {
        Configs.loadSuppliers(context);
        Configs.loadCategories(context);
        Configs.loadUnits(context);
        Configs.loadProducts(context);
        Configs.loadSettings(context);
    }

    public static void loadSuppliers(Context context) {
        Configs.logStaff("loading suppliers");
        StringRequest stringRequest = new StringRequest(Request.Method.GET, createMainURL(context) + URL_SUPPLIERS,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Configs.logStaff("I am loading Suppliers from the server" );

                        try {
                            // Converting the string to JSON array object
                            JSONArray array = new JSONArray(response);

                            logStaff("tawana " + array.length() + " suppliers from API");

                            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(context);
                            databaseAccess.open();

                            for (int i = 0; i < array.length(); i++) {

                                // Getting supplier object from JSON array
                                JSONObject supplier = array.getJSONObject(i);

                                String name = supplier.getString("name");
                                String address = supplier.getString("address");
                                String contact = supplier.getString("contact");
                                String fax = supplier.getString("fax");
                                String salesContact = supplier.getString("sales_contact");
                                String hpContact = supplier.getString("hp_contact");
                                String accountInfo = supplier.getString("account_info");
                                String additionalInfo = supplier.getString("additional_info");

                                // Check if the supplier exists
                                databaseAccess.open();
                                if (!databaseAccess.isSupplierExists(name)) {
                                    // Add the supplier if it does not exist
                                    if (databaseAccess.addSupplier(name, address, contact, fax, salesContact, hpContact, accountInfo, additionalInfo)) {
                                        Configs.logStaff("Supplier added: " + name);
                                    } else {
                                        Toasty.error(context, R.string.failed, Toasty.LENGTH_SHORT).show();
                                    }
                                } else {
                                    // Update the supplier if it exists
                                    if (databaseAccess.updateSupplier(name, address, contact, fax, salesContact, hpContact, accountInfo, additionalInfo)) {
                                        Configs.logStaff("Supplier updated: " + name);
                                    } else {
                                        Toasty.error(context, R.string.failed, Toasty.LENGTH_SHORT).show();
                                    }
                                }
                            }

                            databaseAccess.close();
                        } catch (JSONException e) {
                            Configs.logStaff("zvaramba failed connecting on " + createMainURL(context) + URL_SUPPLIERS);
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Configs.logStaff("failed connecting shamwari yangu on  " + Configs.createMainURL(context) + URL_SUPPLIERS);
                        System.out.println(error);
                        System.out.println("Error, " + error);
                    }
                });

//        Volley.newRequestQueue(context).add(stringRequest);

        Volley.newRequestQueue(context, new CustomHttpStack()).add(stringRequest);
        VolleySingleton.getInstance(context).getRequestQueue().getCache().remove(createMainURL(context) + URL_SUPPLIERS);

    }
    public static void loadCategories(Context context) {
        StringRequest stringRequest = new StringRequest(Request.Method.GET, createMainURL(context) + URL_CATEGORIES,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Configs.logStaff("I am loading Categories from the server");

                        try {
                            // Converting the string to JSON array object
                            JSONArray array = new JSONArray(response);

                            logStaff("Found " + array.length() + " categories from API");

                            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(context);
                            databaseAccess.open();

                            for (int i = 0; i < array.length(); i++) {

                                // Getting category object from JSON array
                                JSONObject category = array.getJSONObject(i);

                                String id = category.getString("id");
                                String name = category.getString("name");

                                // Check if the category exists
                                databaseAccess.open();
                                if (!databaseAccess.isCategoryExists(id, name)) {
                                    // Add the category if it does not exist
                                    if (databaseAccess.addCategory(id, name)) {
                                        Configs.logStaff("Category added: " + name);
                                    } else {
                                        Toasty.error(context, R.string.failed, Toasty.LENGTH_SHORT).show();
                                    }
                                } else {
                                    // Update the category if it exists
                                    if (databaseAccess.updateCategory(id, name)) {
                                        Configs.logStaff("Category updated: " + name);
                                    } else {
                                        Toasty.error(context, R.string.failed, Toasty.LENGTH_SHORT).show();
                                    }
                                }
                            }

                            databaseAccess.close();
                        } catch (JSONException e) {
                            Configs.logStaff("Failed to parse categories from " + createMainURL(context) + URL_CATEGORIES);
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Configs.logStaff("Failed to connect to " + Configs.createMainURL(context) + URL_CATEGORIES);
                        System.out.println("Error, " + error);
                    }
                });

//        Volley.newRequestQueue(context).add(stringRequest);

        Volley.newRequestQueue(context, new CustomHttpStack()).add(stringRequest);
        VolleySingleton.getInstance(context).getRequestQueue().getCache().remove(createMainURL(context) + URL_CATEGORIES);
    }
    public static void loadUnits(Context context) {
        StringRequest stringRequest = new StringRequest(Request.Method.GET, createMainURL(context) + URL_UNITS,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Configs.logStaff("Loading weight units from the server");

                        try {
                            // Convert the response to a JSON array
                            JSONArray array = new JSONArray(response);

                            logStaff("Found " + array.length() + " weight units from API");

                            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(context);
                            databaseAccess.open();

                            for (int i = 0; i < array.length(); i++) {
                                JSONObject weightUnit = array.getJSONObject(i);
                                String id = weightUnit.getString("id");
                                String name = weightUnit.getString("name");

                                // Check if the weight unit already exists
                                if (!databaseAccess.isWeightUnitExists(id, name)) {
                                    // Add the weight unit if it doesn't exist
                                    if (databaseAccess.addWeightUnit(id, name)) {
                                        Configs.logStaff("Weight unit added: " + name);
                                    } else {
                                        Toasty.error(context, R.string.failed, Toasty.LENGTH_SHORT).show();
                                    }
                                } else {
                                    System.out.println("Weight unit already exists: " + name);
                                }
                            }

                            databaseAccess.close();
                        } catch (JSONException e) {
                            Configs.logStaff("Failed to parse weight units from " + createMainURL(context) + URL_UNITS);
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Configs.logStaff("Failed to connect to " + Configs.createMainURL(context) + URL_UNITS);
                        Configs.logStaff(error.getMessage());
                        System.out.println("Error, " + error);
                    }
                });

//        Volley.newRequestQueue(context).add(stringRequest);
        Volley.newRequestQueue(context, new CustomHttpStack()).add(stringRequest);
        VolleySingleton.getInstance(context).getRequestQueue().getCache().remove(createMainURL(context) + URL_CATEGORIES);
    }
    public static void loadProducts(Context context) {
        StringRequest stringRequest = new StringRequest(Request.Method.GET, createMainURL(context) + URL_PRODUCTS,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            // Convert the response to a JSON array
                            JSONArray array = new JSONArray(response);

                            logStaff("Found " + array.length() + " products from API");

                            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(context);
                            databaseAccess.open();

                            for (int i = 0; i < array.length(); i++) {
                                // Get each product object from the JSON array
                                JSONObject product = array.getJSONObject(i);

                                logStaff(product.toString());
                                String id = product.getString("id");
                                String name = product.getString("name");
                                String code = product.getString("code");
                                String category = product.getString("category");
                                String buy = product.getString("buy");
                                String is_weighted = product.getString("is_weighted");
                                String stock = product.getString("stock");
                                String price = product.getString("price");
                                String unitId = product.getString("unit");
                                String lastUpdate = product.getString("last_update");
                                String information = product.getString("information");
                                String supplier = product.getString("supplier");

                                // Check if the product already exists
                                databaseAccess.open();
                                if (!databaseAccess.isProductExists(name, code)) {
                                    if (databaseAccess.addProduct(name, code, category, buy, String.valueOf(is_weighted), stock, price, unitId, lastUpdate, information, supplier)) {
                                        Configs.logStaff("Product added: " + name);
                                    } else {
                                        Toasty.error(context, R.string.failed, Toasty.LENGTH_SHORT).show();
                                    }
                                } else {
                                    System.out.println("Product already exists: " + name);

                                    if (is_weighted.equals("true")) {   // weighted product
                                        double newStock = Double.parseDouble(stock);
                                        boolean u = databaseAccess.updateProductStockWeight(name, newStock);
                                        Configs.logStaff("Update " + name + " stock_weight: " + u);
                                    } else {                  // discrete product
                                        int newStock = (int) Double.parseDouble(stock); // safe cast
                                        boolean u = databaseAccess.updateProductStock(name, newStock);
                                        Configs.logStaff("Update " + name + " stock: " + u);
                                    }

                                }
                            }

                            databaseAccess.close();
                        } catch (JSONException e) {
                            Configs.logStaff("Failed to parse products from " + createMainURL(context) + URL_PRODUCTS);
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Configs.logStaff("Failed to connect to " + Configs.createMainURL(context) + URL_PRODUCTS);
                        Configs.logStaff(error.getMessage());
                        System.out.println("Error, " + error);
                    }
                });

//        Volley.newRequestQueue(context).add(stringRequest);

        Volley.newRequestQueue(context, new CustomHttpStack()).add(stringRequest);
        VolleySingleton.getInstance(context).getRequestQueue().getCache().remove(createMainURL(context) + URL_PRODUCTS);
    }
    public static void loadSettings(Context context) {
        StringRequest stringRequest = new StringRequest(Request.Method.GET, createMainURL(context) + URL_SETTINGS,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Configs.logStaff("Loading settings from the server");

                        try {
                            // Convert the response to a JSON array
                            JSONArray array = new JSONArray(response);

                            logStaff("Found " + array.length() + " settings from API");

                            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(context);
                            databaseAccess.open();

                            for (int i = 0; i < array.length(); i++) {
                                JSONObject setting = array.getJSONObject(i);
                                String settingKey = setting.getString("setting");
                                String settingValue = setting.getString("value");
                                // Use the setSetting method to insert or update the setting
                                String result = databaseAccess.setSetting(settingKey, settingValue);
                                Configs.logStaff(result);
                            }
                            databaseAccess.close();
                        } catch (JSONException e) {
                            Configs.logStaff("Failed to parse settings from " + createMainURL(context) + URL_SETTINGS);
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Configs.logStaff("Failed to connect to " + Configs.createMainURL(context) + URL_SETTINGS);
                        System.out.println(error);
                        System.out.println("Error, " + error);
                    }
                });
//        Volley.newRequestQueue(context).add(stringRequest);

        Volley.newRequestQueue(context, new CustomHttpStack()).add(stringRequest);
        VolleySingleton.getInstance(context).getRequestQueue().getCache().remove(createMainURL(context) + URL_SETTINGS);
    }

    public static String logStaff(String msg) {
        System.out.println("Logged Msg : " + msg);
        return null;
    }

    public static void logStaff(Context context, String msg) {
        String logMessage = System.lineSeparator() + getTimestamp() + " -> " + msg;

        System.out.println(logMessage);

        File path = context.getExternalFilesDir(null);
        File file = new File(path, "log-messages.txt");
        Path filePath = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            filePath = file.toPath();
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Files.write(filePath, logMessage.getBytes(StandardCharsets.UTF_8),
                        Files.exists(filePath) ? StandardOpenOption.APPEND : StandardOpenOption.CREATE);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String getTimestamp() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        return dateFormat.format(new Date());
    }

    public static String getLoggedUsername(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("Login", 0);
        return sharedPreferences.getString("username", "");
    }

    public static String getLoggedUserType(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("Login", 0);
        return sharedPreferences.getString("role", "");
    }

}
