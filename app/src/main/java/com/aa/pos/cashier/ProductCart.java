package com.aa.pos.cashier;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aa.pos.Configs;
import com.aa.pos.R;
import com.aa.pos.adapter.CartAdapter;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.database.DatabaseOpenHelper;
import com.aa.pos.print.OrdersActivity;
import com.aa.pos.utils.IngHelper;
import com.github.mikephil.charting.utils.Utils;
import com.usdk.apiservice.aidl.printer.ASCScale;
import com.usdk.apiservice.aidl.printer.ASCSize;
import com.usdk.apiservice.aidl.printer.AlignMode;
import com.usdk.apiservice.aidl.printer.HZScale;
import com.usdk.apiservice.aidl.printer.HZSize;
import com.usdk.apiservice.aidl.printer.OnPrintListener;
import com.usdk.apiservice.aidl.printer.PrintFormat;
import com.usdk.apiservice.aidl.printer.PrinterData;
import com.usdk.apiservice.aidl.printer.UPrinter;
import com.usdk.apiservice.aidl.printer.PrinterError;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import es.dmoral.toasty.Toasty;


public class ProductCart extends AppCompatActivity {

    CartAdapter productCartAdapter;
    LinearLayout linearLayout;

    ArrayAdapter<String> customerAdapter;

    ArrayAdapter<String> orderTypeAdapter;
    List<String> orderTypeNames;
    ArrayAdapter<String> paymentMethodAdapter;
    List<String> paymentMethodNames;

    ImageView imgNoProduct;
    TextView textView_no_product;
    TextView textView_total_price;
    Button button_SubmitOrder;
    private UPrinter printer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_cart);

        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(R.string.product_cart);

        RecyclerView recyclerView = findViewById(R.id.cart_recyclerview);
        this.imgNoProduct = findViewById(R.id.image_no_product);
        this.textView_no_product = findViewById(R.id.tv_no_product);
        this.textView_total_price = findViewById(R.id.tv_total_price);
        this.button_SubmitOrder = findViewById(R.id.btn_submit_order);
        this.linearLayout = findViewById(R.id.linear_layout);

        recyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        recyclerView.setHasFixedSize(true);

        this.textView_no_product.setVisibility(View.GONE);

        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();
        List<HashMap<String, String>> cartProductList = databaseAccess.getCartProduct();
        if (cartProductList.isEmpty()) {
            this.imgNoProduct.setImageResource(R.drawable.empty_cart);
            this.imgNoProduct.setVisibility(View.VISIBLE);
            this.textView_no_product.setVisibility(View.VISIBLE);
            this.button_SubmitOrder.setVisibility(View.GONE);
            recyclerView.setVisibility(View.GONE);
            this.linearLayout.setVisibility(View.GONE);
            this.textView_total_price.setVisibility(View.GONE);
        } else {
            this.imgNoProduct.setVisibility(View.GONE);
            CartAdapter cartAdapter = new CartAdapter(this, cartProductList, this.textView_total_price, this.button_SubmitOrder, this.imgNoProduct, this.textView_no_product);
            this.productCartAdapter = cartAdapter;
            recyclerView.setAdapter(cartAdapter);
        }

        this.button_SubmitOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ProductCart.this.dialog();
            }
        });


        initPrinter();
    }

    private void initPrinter() {
        IngHelper deviceHelper = IngHelper.me();
        deviceHelper.init(getApplicationContext());
        deviceHelper.bindService();
        deviceHelper.setServiceListener(new IngHelper.ServiceReadyListener() {
            @Override
            public void onReady(String version) {
                deviceHelper.register(true);
                printer = deviceHelper.getPrinter();
            }
        });
    }


    @SuppressLint("SetTextI18n")
    public void dialog() {
        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();


        HashMap<String, String> shopData = databaseAccess.getShopInformation();
        final String shop_currency = shopData.get("currency");
        String tax = shopData.get("Tax Percent");

//        double getTax = Double.parseDouble(tax);
        double getTax = 0;

        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_payment, (ViewGroup) null);
        dialog.setView(dialogView);
        dialog.setCancelable(false);

        ImageButton dialog_btn_close = dialogView.findViewById(R.id.btn_close);
        final Button dialog_btn_submit = dialogView.findViewById(R.id.btn_submit);

        final EditText dialog_currency = dialogView.findViewById(R.id.dialog_currency);

        final TextView dialog_phone = dialogView.findViewById(R.id.et_phone_number);
        final TextView dialog_customer = dialogView.findViewById(R.id.et_customer_name);
        ImageButton dialog_img_order_type = dialogView.findViewById(R.id.img_order_type);
        final TextView dialog_order_payment_method = dialogView.findViewById(R.id.dialog_payment_method);
        ImageButton dialog_img_order_payment_method = dialogView.findViewById(R.id.img_order_type);

        TextView dialog_text_sub_total = dialogView.findViewById(R.id.dialog_text_sub_total);
        final EditText dialog_et_discount = dialogView.findViewById(R.id.et_dialog_discount);
        final TextView dialog_text_total_cost = dialogView.findViewById(R.id.dialog_text_total_cost);

        final double total_cost = CartAdapter.total_price;
        String sb = shop_currency +
                " " +
                NumberFormat.getInstance(Locale.getDefault()).format(total_cost);
        dialog_text_sub_total.setText(sb);

        final double calculated_tax = (total_cost * getTax) / 100.0d;
        double calculated_total_cost = (total_cost + calculated_tax) - Utils.DOUBLE_EPSILON;
        dialog_text_total_cost.setText(shop_currency + " " + NumberFormat.getInstance(Locale.getDefault()).format(calculated_total_cost));

        dialog_et_discount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        //dialog_et_discount.setKeyListener(DigitsKeyListener.getInstance("0123456789.,"));
        dialog_et_discount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String get_discount = s.toString();
                if (!get_discount.isEmpty()) {
                    double discount = Double.parseDouble(get_discount);
                    if (discount > total_cost + calculated_tax) {
                        dialog_et_discount.setError(ProductCart.this.getString(R.string.discount_cant_be_greater_than_total_price));
                        dialog_et_discount.requestFocus();
                        dialog_btn_submit.setVisibility(View.INVISIBLE);
                        return;
                    }
                    dialog_btn_submit.setVisibility(View.VISIBLE);
                    dialog_text_total_cost.setText(shop_currency + " " + NumberFormat.getInstance(Locale.getDefault()).format((total_cost + calculated_tax) - discount));
                    return;
                }
                double calculated_total_cost = (total_cost + calculated_tax) - Utils.DOUBLE_EPSILON;
                dialog_text_total_cost.setText(shop_currency + " " + NumberFormat.getInstance(Locale.getDefault()).format(calculated_total_cost));
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        this.orderTypeNames = new ArrayList();
        databaseAccess.open();
        List<HashMap<String, String>> order_type = databaseAccess.getOrderType();
        for (int i1 = 0; i1 < order_type.size(); i1++) {
            this.orderTypeNames.add(order_type.get(i1).get(DatabaseOpenHelper.ORDER_TYPE_NAME));
        }

        dialog_img_order_type.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ProductCart.this.orderTypeAdapter = new ArrayAdapter<>(ProductCart.this, android.R.layout.simple_list_item_1);
                ProductCart.this.orderTypeAdapter.addAll(ProductCart.this.orderTypeNames);
                AlertDialog.Builder dialog = new AlertDialog.Builder(ProductCart.this);
                View dialogView = ProductCart.this.getLayoutInflater().inflate(R.layout.dialog_list_search, (ViewGroup) null);
                dialog.setView(dialogView);
                dialog.setCancelable(false);
                ListView dialog_list = dialogView.findViewById(R.id.dialog_list);
                ((TextView) dialogView.findViewById(R.id.dialog_title)).setText(R.string.select_order_type);
                dialog_list.setVerticalScrollBarEnabled(true);
                dialog_list.setAdapter(ProductCart.this.orderTypeAdapter);
                ((EditText) dialogView.findViewById(R.id.dialog_input)).addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        ProductCart.this.orderTypeAdapter.getFilter().filter(s);
                    }

                    @Override
                    public void afterTextChanged(Editable s) {

                    }
                });
                final AlertDialog alertDialog = dialog.create();
                ((Button) dialogView.findViewById(R.id.dialog_button)).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        alertDialog.dismiss();
                    }
                });
                alertDialog.show();
                dialog_list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        alertDialog.dismiss();
                    }
                });
            }
        });

        this.paymentMethodNames = new ArrayList();
        databaseAccess.open();
        List<HashMap<String, String>> payment_method = databaseAccess.getPaymentMethod();
        for (int i2 = 0; i2 < payment_method.size(); i2++) {
            this.paymentMethodNames.add(payment_method.get(i2).get(DatabaseOpenHelper.PAYMENT_METHOD_NAME));
        }




        dialog_currency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCurrenciesDialog(v);                
            }
        });

        dialog_img_order_payment_method.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ProductCart.this.paymentMethodAdapter = new ArrayAdapter<>(ProductCart.this, android.R.layout.simple_list_item_1);
                ProductCart.this.paymentMethodAdapter.addAll(ProductCart.this.paymentMethodNames);
                AlertDialog.Builder dialog = new AlertDialog.Builder(ProductCart.this);
                View dialogView = ProductCart.this.getLayoutInflater().inflate(R.layout.dialog_list_search, (ViewGroup) null);
                dialog.setView(dialogView);
                dialog.setCancelable(false);
                ListView dialog_list = dialogView.findViewById(R.id.dialog_list);
                ((TextView) dialogView.findViewById(R.id.dialog_title)).setText(R.string.select_payment_method);
                dialog_list.setVerticalScrollBarEnabled(true);
                dialog_list.setAdapter(ProductCart.this.paymentMethodAdapter);
                ((EditText) dialogView.findViewById(R.id.dialog_input)).addTextChangedListener(new TextWatcher() {
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                    }

                    public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                        ProductCart.this.paymentMethodAdapter.getFilter().filter(charSequence);
                    }

                    public void afterTextChanged(Editable s) {

                    }
                });
                final AlertDialog alertDialog = dialog.create();
                ((Button) dialogView.findViewById(R.id.dialog_button)).setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        alertDialog.dismiss();
                    }
                });
                alertDialog.show();
                dialog_list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                        alertDialog.dismiss();
                        dialog_order_payment_method.setText(ProductCart.this.paymentMethodAdapter.getItem(position));
                    }
                });
            }
        });

        final AlertDialog alertDialog = dialog.create();
        alertDialog.show();

        dialog_btn_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertDialog.dismiss();
            }
        });

        dialog_btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String discount;
                String order_type = "Pick Up";
                String order_payment_method = dialog_order_payment_method.getText().toString().trim();
                String currency_used = dialog_currency.getText().toString().trim();
                String customer_name = dialog_customer.getText().toString().trim();
                String customer_phone = dialog_phone.getText().toString().trim();
                String discount1 = dialog_et_discount.getText().toString().trim();
                if (discount1.isEmpty()) {
                    discount = "0.00";
                } else {
                    discount = discount1;
                }
                ProductCart.this.proceedOrder(order_type, order_payment_method, customer_name, customer_phone, calculated_tax, discount, currency_used);
                alertDialog.dismiss();
            }
        });
    }

    private void showCurrenciesDialog(final View v) {
        final String[] array = new String[]{
                "USD", "ZWG"
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Payment Currency");
        builder.setSingleChoiceItems(array, -1, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                ((EditText) v).setText(array[i]);
                dialogInterface.dismiss();
            }
        });
        builder.show();
    }

    public void proceedOrder(String type, String payment_method, String customer_name, String customer_phone, double calculated_tax, String discount, String currency_used) {
        JSONException e;
        String productId = DatabaseOpenHelper.PRODUCT_ID;
        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();
        if (databaseAccess.getCartItemCount() > 0) {
            databaseAccess.open();
            List<HashMap<String, String>> lines = databaseAccess.getCartProduct();
            if (lines.isEmpty()) {
                Toasty.error(this, (int) R.string.no_product_found, Toasty.LENGTH_SHORT).show();
                return;
            }
            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(new Date());
            String currentTime = new SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).format(new Date());
            String timeStamp = new SimpleDateFormat("yyMMdd-HHmmss", Locale.getDefault()).format(new Date()); // NoInvoice
            Log.d("Time", timeStamp);
            JSONObject obj = new JSONObject();
            try {
                obj.put(DatabaseOpenHelper.ORDER_LIST_DATE, currentDate);
                obj.put(DatabaseOpenHelper.ORDER_LIST_TIME, currentTime);
                obj.put(DatabaseOpenHelper.ORDER_LIST_TYPE, type);
                try {
                    obj.put(DatabaseOpenHelper.ORDER_LIST_PAYMENT_METHOD, payment_method);
                    obj.put(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_NAME, customer_name);
                    obj.put(DatabaseOpenHelper.ORDER_LIST_CUSTOMER_PHONE, customer_phone);
                    try {
                        obj.put(DatabaseOpenHelper.ORDER_LIST_TAX, calculated_tax);
                        obj.put(DatabaseOpenHelper.ORDER_LIST_DISCOUNT, discount);
                        obj.put(DatabaseOpenHelper.ORDER_LIST_PAYMENT_CURRENCY, currency_used);
                        System.out.println("currency_used - "+currency_used);
                        JSONArray array = new JSONArray();
                        int i = 0;
                        while (i < lines.size()) {
                            databaseAccess.open();
                            String product_id = lines.get(i).get(productId);
                            databaseAccess.open();
                            String product_name = databaseAccess.getProductName(product_id);
                            databaseAccess.open();
                            String weight_unit = databaseAccess.getWeightUnitName(lines.get(i).get(DatabaseOpenHelper.CART_PRODUCT_UNIT_ID));

//                            String userName = Configs.getLoggedUserType(getApplicationContext());

                            JSONObject objp = new JSONObject();
                            try {
                                objp.put(productId, product_id);
                                objp.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME, product_name);
                                objp.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_WEIGHT, weight_unit);
                                objp.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY, lines.get(i).get(DatabaseOpenHelper.CART_PRODUCT_QTY));
//                                objp.put(DatabaseOpenHelper.CART_PRODUCT_STOCK, lines.get(i).get(DatabaseOpenHelper.CART_PRODUCT_STOCK));
                                objp.put(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE, lines.get(i).get(DatabaseOpenHelper.CART_PRODUCT_PRICE));
                                objp.put(DatabaseOpenHelper.ORDER_DETAILS_ORDER_DATE, currentDate);
                                array.put(objp);
                                i++;
                            } catch (JSONException e2) {
                                e = e2;
                                e.printStackTrace();
                                saveOrderInOfflineDb(obj);
                                return;
                            }
                        }
                        obj.put("lines", array);
                    } catch (JSONException e3) {
                        e = e3;
                        e.printStackTrace();
                        saveOrderInOfflineDb(obj);
                        return;
                    }
                } catch (JSONException e4) {
                    e = e4;
                    e.printStackTrace();
                    saveOrderInOfflineDb(obj);
                    return;
                }
            } catch (JSONException e5) {
                e = e5;
                e.printStackTrace();
                saveOrderInOfflineDb(obj);
                return;
            }
            saveOrderInOfflineDb(obj);
            return;
        }
        Toasty.error(this, (int) R.string.no_product_in_cart, Toasty.LENGTH_SHORT).show();
    }

    private void saveOrderInOfflineDb(JSONObject obj) {
        String timeStamp = new SimpleDateFormat("yyMMdd-HHmmss", Locale.getDefault()).format(new Date());
        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        String username = Configs.getLoggedUsername(getApplicationContext());
        Configs.logStaff("logged user is "+username);
        databaseAccess.open();
        databaseAccess.insertOrder(timeStamp,username, obj);

        try {
            printReceiptOfMyOwnDesign("Customer Copy" , obj);
        } catch (RemoteException e) {
            Configs.logStaff("Error on printing receipt");
            throw new RuntimeException(e);
        } catch (Exception e) {
            Configs.logStaff("Error on printing receipt");
            throw new RuntimeException(e);
        }

        Toasty.success(this, (int) R.string.order_done_successful, Toasty.LENGTH_SHORT).show();
        startActivity(new Intent(this, OrdersActivity.class));
        finish();
    }

    private void printReceiptOfMyOwnDesign(String receiptCopy, JSONObject obj) throws RemoteException, JSONException {

        DecimalFormat df = new DecimalFormat("#.##"); // up to 2 decimals, drops trailing zeros

        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();

        HashMap<String, String> shopData = databaseAccess.getShopInformation();
//        List<HashMap<String, String>> shopData = databaseAccess.getShopInformation();

        String name = shopData.get(DatabaseOpenHelper.SHOP_NAME);
        String contact = shopData.get(DatabaseOpenHelper.SHOP_CONTACT);
        String email = shopData.get(DatabaseOpenHelper.SHOP_EMAIL);
        String address = shopData.get(DatabaseOpenHelper.SHOP_ADDRESS);
        String website = shopData.get(DatabaseOpenHelper.SHOP_WEBSITE);





        String currency_used = obj.getString(DatabaseOpenHelper.ORDER_LIST_PAYMENT_CURRENCY);

        if (printer != null) {
            printer.clear();

            // Set printer gray level
            printer.setPrnGray(10);



            printer.addText(AlignMode.CENTER, name);
            printer.addText(AlignMode.CENTER, "");

            // Add receipt copy header
            printer.addText(AlignMode.CENTER, receiptCopy);
            printer.addText(AlignMode.CENTER, "");

            // Print basic transaction details
            String[] labels = {"OrderDate", "OrderTime", "OrderType", "PaymentMethod", "CustomerName", "Tax", "Discount"};
            List<Bundle> myReceipt = new ArrayList<>();

            for (String label : labels) {
                String value = obj.optString(label, "");

                // Skip if value is null, empty, or whitespace-only
                if (value.isEmpty()) {
                    continue;
                }

                Bundle labelBundle = new Bundle();
                labelBundle.putString(PrinterData.TEXT, label);
                labelBundle.putInt(PrinterData.ASC_SCALE, 1);
                labelBundle.putInt(PrinterData.ASC_SIZE, 2);
                labelBundle.putInt(PrinterData.ALIGN_MODE, AlignMode.LEFT);

                Bundle valueBundle = new Bundle();
                valueBundle.putString(PrinterData.TEXT, value);
                valueBundle.putInt(PrinterData.ASC_SCALE, 1);
                valueBundle.putInt(PrinterData.ASC_SIZE, 1);
                valueBundle.putInt(PrinterData.ALIGN_MODE, AlignMode.RIGHT);

                myReceipt.add(labelBundle);
                myReceipt.add(valueBundle);
            }

            printer.addText(AlignMode.CENTER, "");


            JSONArray lineItems = obj.getJSONArray("lines");
            double totalPrice = 0.0; // Initialize total price

            for (int i = 0; i < lineItems.length(); i++) {
                JSONObject item = lineItems.getJSONObject(i);
                String productName = item.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_NAME);
                String quantity = item.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_QTY);
                String weight = item.getString(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_WEIGHT);
                double price = item.getDouble(DatabaseOpenHelper.ORDER_DETAILS_PRODUCT_PRICE);

                // Calculate subtotal for this item
                double subtotal = price *  Double.parseDouble(quantity);
                totalPrice += subtotal; // Add to total price

                String description = productName + " x" + df.format(Double.parseDouble(quantity)) + " " + weight;

                // Split the description into multiple lines if it exceeds the maximum length
                List<String> descriptionLines = splitDescriptionIntoLines(description, 24); // Adjust max length as needed

                // Print each line of the description
                for (int j = 0; j < descriptionLines.size(); j++) {
                    List<Bundle> textBlockList = new ArrayList<>();

                    // Description block
                    Bundle block1 = new Bundle();
                    block1.putString(PrinterData.TEXT, descriptionLines.get(j));
                    block1.putInt(PrinterData.ASC_SCALE, 1); // Adjust scale if needed
                    block1.putInt(PrinterData.ASC_SIZE, 1); // Adjust size if needed
                    block1.putInt(PrinterData.ALIGN_MODE, AlignMode.LEFT);
                    textBlockList.add(block1);

                    // Add subtotal only on the last line
                    if (j == descriptionLines.size() - 1) {
                        Bundle block2 = new Bundle();
                        block2.putString(PrinterData.TEXT,  currency_used +  String.format("%.2f", subtotal)); // Format subtotal to 2 decimal places
                        block2.putInt(PrinterData.ASC_SCALE, 1); // Adjust scale if needed
                        block2.putInt(PrinterData.ASC_SIZE, 1); // Adjust size if needed
                        block2.putInt(PrinterData.ALIGN_MODE, AlignMode.RIGHT);
                        textBlockList.add(block2);
                    }

                    // Add the mixed style text to the printer
                    printer.addMixStyleText(textBlockList);
                }
            }


            printer.addText(AlignMode.CENTER, "");

            // Print tax and discount
            double tax = obj.getDouble(DatabaseOpenHelper.ORDER_LIST_TAX);
            String discount = obj.getString(DatabaseOpenHelper.ORDER_LIST_DISCOUNT);

            List<Bundle> taxDiscountBlock = new ArrayList<>();
            Bundle taxLabel = new Bundle();
            taxLabel.putString(PrinterData.TEXT, "Tax");
            taxLabel.putInt(PrinterData.ALIGN_MODE, AlignMode.LEFT);
            taxDiscountBlock.add(taxLabel);

            Bundle taxValue = new Bundle();
            taxValue.putString(PrinterData.TEXT, currency_used + String.format("%.2f",   tax) ); // Format tax to 2 decimal places
            taxValue.putInt(PrinterData.ALIGN_MODE, AlignMode.RIGHT);
            taxDiscountBlock.add(taxValue);

            Bundle discountLabel = new Bundle();
            discountLabel.putString(PrinterData.TEXT, "Discount");
            discountLabel.putInt(PrinterData.ALIGN_MODE, AlignMode.LEFT);
            taxDiscountBlock.add(discountLabel);

            Bundle discountValue = new Bundle();
            discountValue.putString(PrinterData.TEXT, currency_used + discount);
            discountValue.putInt(PrinterData.ALIGN_MODE, AlignMode.RIGHT);
            taxDiscountBlock.add(discountValue);

            printer.addMixStyleText(taxDiscountBlock);


            printer.addText(AlignMode.CENTER, "");


            // Print total price
            List<Bundle> totalPriceBlock = new ArrayList<>();
            Bundle totalLabel = new Bundle();
            totalLabel.putString(PrinterData.TEXT, "Total Price");
            totalLabel.putInt(PrinterData.ALIGN_MODE, AlignMode.LEFT);
            totalPriceBlock.add(totalLabel);

            Bundle totalValue = new Bundle();
            totalValue.putString(PrinterData.TEXT, currency_used+String.format("%.2f", totalPrice)  ); // Format total price to 2 decimal places
            totalValue.putInt(PrinterData.ALIGN_MODE, AlignMode.RIGHT);
            totalPriceBlock.add(totalValue);

            printer.addMixStyleText(totalPriceBlock);

            // Print footer details
            printer.addText(AlignMode.CENTER, ""); // Add an empty line for spacing
            printer.addText(AlignMode.CENTER, "Thank you for your purchase!");

            if (email != null && !email.trim().isEmpty())
                printer.addText(AlignMode.CENTER, "Contact us: " + email);
            if (contact != null && !contact.trim().isEmpty())
                printer.addText(AlignMode.CENTER, "Phone: " + contact);
            if (website != null && !website.trim().isEmpty())
                printer.addText(AlignMode.CENTER, "Website: " + website);


            // Feed lines and cut paper
            printer.feedLine(4);
            printer.cutPaper();

            // Start printing
            printer.startPrint(new OnPrintListener.Stub() {
                @Override
                public void onFinish() throws RemoteException {
                    Configs.logStaff("=> onFinish");
                }

                @Override
                public void onError(int error) throws RemoteException {
                    Configs.logStaff("=> onError: " + getErrorMessage(error));
                }
            });

            // Show dialog for another receipt
//            showAlertDialogOptionForAnotherReceipt(obj);
        }
    }


    private List<String> splitDescriptionIntoLines(String description, int maxLength) {
        List<String> lines = new ArrayList<>();
        while (description.length() > maxLength) {
            int breakPoint = description.lastIndexOf(' ', maxLength); // Break at the last space within the limit
            if (breakPoint < 0) {
                breakPoint = maxLength; // If no space is found, force break at maxLength
            }
            lines.add(description.substring(0, breakPoint));
            description = description.substring(breakPoint).trim();
        }
        lines.add(description); // Add the remaining part
        return lines;
    }
    private void showAlertDialogOptionForAnotherReceiptDEL(final JSONObject obj) {
        if (!isFinishing()) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("PRINT MERCHANT COPY?");

            builder.setPositiveButton("Print", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        printReceiptOfMyOwnDesign("Merchant Copy", obj);
                    } catch (RemoteException | JSONException e) {
                        e.printStackTrace();
                    }
                }
            });

            builder.setNegativeButton("Continue", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    Toasty.success(getApplicationContext(), R.string.order_done_successful, Toasty.LENGTH_SHORT).show();
                    startActivity(new Intent(getApplicationContext(), OrdersActivity.class));
                    finish();
                }
            });

            builder.show();
        } else {
            startActivity(new Intent(this, OrdersActivity.class));
            finish();
        }
    }


    private void startPrinterDEL(JSONObject obj) throws RemoteException {

        printer.setPrnGray(10);

        printer.setAscScale(ASCScale.SC1x1);
        printer.setAscSize(ASCSize.DOT24x12);
        printer.addText(AlignMode.LEFT, "English:Scale1x1,Dot24x12");

        printer.setHzScale(HZScale.SC1x1);
        printer.setHzSize(HZSize.DOT24x24);
        printer.addText(AlignMode.LEFT, "Zoom factor 1x1, lattice 24x24");

        printer.setPrintFormat(PrintFormat.FORMAT_MOREDATAPROC, PrintFormat.VALUE_MOREDATAPROC_PRNTOEND);
        printer.addText(AlignMode.LEFT, "Setting Print format for printing all the contents until the end!");
        printer.setPrintFormat(PrintFormat.FORMAT_MOREDATAPROC, PrintFormat.VALUE_MOREDATAPROC_PRNONELINE);
        printer.addText(AlignMode.LEFT, "Setting Print format for printing only one line, more than one line does not print!");

        printer.setPrintFormat(PrintFormat.FORMAT_ZEROSPECSET, PrintFormat.VALUE_ZEROSPECSET_SPECIALZERO);
        printer.addText(AlignMode.LEFT, "Zero print style: 0 ");
        printer.setPrintFormat(PrintFormat.FORMAT_ZEROSPECSET, PrintFormat.VALUE_ZEROSPECSET_DEFAULTZERO);
        printer.addText(AlignMode.LEFT, "Zero print style: 0 ");

        printer.setPrintFormat(PrintFormat.FORMAT_FONTMODE, PrintFormat.VALUE_FONTMODE_DEFAULT);
        printer.addText(AlignMode.LEFT, ">>>>>>> gray0, 5, 10, default");
        printer.feedLine(5);

        printer.startPrint(new OnPrintListener.Stub() {
            @Override
            public void onFinish() throws RemoteException {
                Configs.logStaff("=> onFinish | sheetNo = zvapera");
            }

            @Override
            public void onError(int error) throws RemoteException {
                Configs.logStaff("=> onError: " + getErrorMessage(error));
            }
        });
    }



    public String getErrorMessage(int error) {
        String message;
        switch (error) {
            case PrinterError.ERROR_NOT_INIT: message = "ERROR_NOT_INIT"; break;
            case PrinterError.ERROR_PARAM: message = "ERROR_PARAM"; break;
            case PrinterError.ERROR_BMBLACK: message = "ERROR_BMBLACK"; break;
            case PrinterError.ERROR_BUFOVERFLOW: message = "ERROR_BUFOVERFLOW"; break;
            case PrinterError.ERROR_BUSY: message = "ERROR_BUSY"; break;
            case PrinterError.ERROR_COMMERR: message = "ERROR_COMMERR"; break;
            case PrinterError.ERROR_CUTPOSITIONERR: message = "ERROR_CUTPOSITIONERR"; break;
            case PrinterError.ERROR_HARDERR: message = "ERROR_HARDERR"; break;
            case PrinterError.ERROR_LIFTHEAD: message = "ERROR_LIFTHEAD"; break;
            case PrinterError.ERROR_LOWTEMP: message = "ERROR_LOWTEMP"; break;
            case PrinterError.ERROR_LOWVOL: message = "ERROR_LOWVOL"; break;
            case PrinterError.ERROR_MOTORERR: message = "ERROR_MOTORERR"; break;
            case PrinterError.ERROR_NOBM: message = "ERROR_NOBM"; break;
            case PrinterError.ERROR_OVERHEAT: message = "ERROR_OVERHEAT"; break;
            case PrinterError.ERROR_PAPERENDED: message = "ERROR_PAPERENDED"; break;
            case PrinterError.ERROR_PAPERENDING: message = "ERROR_PAPERENDING"; break;
            case PrinterError.ERROR_PAPERJAM: message = "ERROR_PAPERJAM"; break;
            case PrinterError.ERROR_PENOFOUND: message = "ERROR_PENOFOUND"; break;
            case PrinterError.ERROR_WORKON: message = "ERROR_WORKON"; break;
            default:
                message = "paita error of : "+ error;
        }
        return message;
    }


    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != android.R.id.home) {
            return super.onOptionsItemSelected(item);
        }
        startActivity(new Intent(this, PosActivity.class));
        finish();
        return true;
    }
}