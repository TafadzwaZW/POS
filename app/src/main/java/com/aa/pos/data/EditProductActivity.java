package com.aa.pos.data;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.internal.view.SupportMenu;

import com.aa.pos.R;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.database.DatabaseOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import es.dmoral.toasty.Toasty;


public class EditProductActivity extends AppCompatActivity {


    private EditText editText_Name;
    public static EditText editText_Code;
    private ImageView imageView_ScanCode;
    private EditText editText_Category;
    private EditText editText_Buy;
    private EditText editText_Stock;
    private EditText editText_Price;
//    private EditText editText_Total_Qty;   // kept in layout but not used for DB
//    private EditText editText_Disc_Qty;    // kept in layout but not used for DB
//    private EditText editText_Weight;      // kept in layout but not used for DB
    private EditText editText_Weight_Unit;
    private EditText editText_Last_Update;
    private EditText editText_Information;
    private EditText editText_Supplier;

    private TextView textView_Edit_Product;
    private TextView textView_Update_Product;

    private String productID;

    private ArrayList<String> categoryNames;
    private ArrayList<String> supplierNames;
    private ArrayList<String> weightUnitNames;

    private ArrayAdapter<String> categoryAdapter;
    private ArrayAdapter<String> weightUnitAdapter;
    private ArrayAdapter<String> supplierAdapter;

    private String selectedCategoryID;
    private String selectedWeightUnitID;
    private String selectedSupplierID;

    private Calendar calendar;
    private SimpleDateFormat simpleDateFormat;
    private String datetime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        Objects.requireNonNull(getSupportActionBar()).setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(R.string.product_details);

        initViews();
        initDefaults();

        this.productID = getIntent().getExtras().getString(DatabaseOpenHelper.PRODUCT_ID);

        imageView_ScanCode.setOnClickListener(v ->
                startActivity(new Intent(EditProductActivity.this, EditProductScannerViewActivity.class))
        );

        categoryNames = new ArrayList<>();
        supplierNames = new ArrayList<>();
        weightUnitNames = new ArrayList<>();

        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();

        // Load product data
        List<HashMap<String, String>> productData = databaseAccess.getProductsInfo(this.productID);

        if (productData == null || productData.isEmpty()) {
            Toasty.error(this, R.string.failed, Toasty.LENGTH_SHORT).show();
            finish();
            return;
        }

        HashMap<String, String> product = productData.get(0);

        String product_name = product.get(DatabaseOpenHelper.PRODUCT_NAME);
        String product_code = product.get(DatabaseOpenHelper.PRODUCT_CODE);
        String product_category_id = product.get(DatabaseOpenHelper.PRODUCT_CATEGORY);
        String product_buy = product.get(DatabaseOpenHelper.PRODUCT_BUY);
        String product_stock = product.get(DatabaseOpenHelper.PRODUCT_STOCK);
        String product_price = product.get(DatabaseOpenHelper.PRODUCT_PRICE);
        String product_unit_id = product.get(DatabaseOpenHelper.PRODUCT_UNIT_ID);
        String product_last_update = product.get(DatabaseOpenHelper.PRODUCT_LAST_UPDATE);
        String product_information = product.get(DatabaseOpenHelper.PRODUCT_INFORMATION);
        String product_supplier_id = product.get(DatabaseOpenHelper.PRODUCT_SUPPLIER);

        // Debug logs
        System.out.println("product_name: " + product_name);
        System.out.println("product_code: " + product_code);
        System.out.println("product_category_id: " + product_category_id);
        System.out.println("product_buy: " + product_buy);
        System.out.println("product_stock: " + product_stock);
        System.out.println("product_price: " + product_price);
        System.out.println("product_weight_unit_id: " + product_unit_id);
        System.out.println("product_last_update: " + product_last_update);
        System.out.println("product_information: " + product_information);
        System.out.println("product_supplier_id: " + product_supplier_id);

        // Populate UI
        editText_Name.setText(product_name);
        editText_Code.setText(product_code);
        databaseAccess.open();
        editText_Category.setText(databaseAccess.getCategoryName(product_category_id));
        editText_Buy.setText(product_buy);
        editText_Stock.setText(product_stock);
        editText_Price.setText(product_price);
        databaseAccess.open();
        editText_Weight_Unit.setText(databaseAccess.getWeightUnitName(product_unit_id));
        editText_Last_Update.setText(product_last_update);
        editText_Information.setText(product_information);
        databaseAccess.open();
        editText_Supplier.setText(databaseAccess.getSupplierName(product_supplier_id));

        // Persist current IDs
        selectedCategoryID = product_category_id;
        selectedWeightUnitID = product_unit_id;  // IMPORTANT FIX
        selectedSupplierID = product_supplier_id;

        // Load dropdown data
        databaseAccess.open();
        final List<HashMap<String, String>> productCategory = databaseAccess.getProductCategory();
        for (HashMap<String, String> cat : productCategory) {
            categoryNames.add(cat.get(DatabaseOpenHelper.CATEGORY_NAME));
        }
        databaseAccess.open();

        final List<HashMap<String, String>> weightUnit = databaseAccess.getWeightUnit();
        for (HashMap<String, String> w : weightUnit) {
            weightUnitNames.add(w.get(DatabaseOpenHelper.WEIGHT_UNIT));
        }
        databaseAccess.open();

        final List<HashMap<String, String>> productSupplier = databaseAccess.getProductSupplier();
        for (HashMap<String, String> s : productSupplier) {
            supplierNames.add(s.get(DatabaseOpenHelper.SUPPLIER_NAME));
        }

        databaseAccess.close();

        // Category selection
        editText_Category.setOnClickListener(v -> {
            showSelectionDialog(
                    getString(R.string.product_category),
                    categoryNames,
                    selectedItem -> {
                        editText_Category.setText(selectedItem);
                        String category_id = "0";
                        for (int i = 0; i < categoryNames.size(); i++) {
                            if (categoryNames.get(i).equalsIgnoreCase(selectedItem)) {
                                category_id = productCategory.get(i).get(DatabaseOpenHelper.CATEGORY_ID);
                                break;
                            }
                        }
                        selectedCategoryID = category_id;
                        Log.d(DatabaseOpenHelper.CATEGORY_ID, category_id);
                    }
            );
        });

        // Weight unit selection
        editText_Weight_Unit.setOnClickListener(v -> {
            showSelectionDialog(
                    getString(R.string.product_weight_unit),
                    weightUnitNames,
                    selectedItem -> {
                        editText_Weight_Unit.setText(selectedItem);
                        String weight_unit_id = "0";
                        for (int i = 0; i < weightUnitNames.size(); i++) {
                            if (weightUnitNames.get(i).equalsIgnoreCase(selectedItem)) {
                                weight_unit_id = weightUnit.get(i).get(DatabaseOpenHelper.WEIGHT_ID);
                                break;
                            }
                        }
                        selectedWeightUnitID = weight_unit_id;
                        Log.d(DatabaseOpenHelper.WEIGHT_UNIT, selectedWeightUnitID);
                    }
            );
        });

        // Supplier selection
        editText_Supplier.setOnClickListener(v -> {
            showSelectionDialog(
                    getString(R.string.suppliers),
                    supplierNames,
                    selectedItem -> {
                        editText_Supplier.setText(selectedItem);
                        String supplier_id = "0";
                        for (int i = 0; i < supplierNames.size(); i++) {
                            if (supplierNames.get(i).equalsIgnoreCase(selectedItem)) {
                                supplier_id = productSupplier.get(i).get(DatabaseOpenHelper.SUPPLIER_ID);
                                break;
                            }
                        }
                        selectedSupplierID = supplier_id;
                    }
            );
        });

        // Enable edit mode
        textView_Edit_Product.setOnClickListener(v -> {
            getSupportActionBar().setTitle(R.string.edit_product);

            setEditable(true);
            // Last update should not be manually editable
            editText_Last_Update.setEnabled(false);

            setTextColor(SupportMenu.CATEGORY_MASK);

            textView_Edit_Product.setVisibility(View.GONE);
            textView_Update_Product.setVisibility(View.VISIBLE);
        });

        // Handle update
        textView_Update_Product.setOnClickListener(v -> {
            calendar = Calendar.getInstance();
            simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy - HH:mm:ss");
            datetime = simpleDateFormat.format(calendar.getTime());

            String updated_product_name = editText_Name.getText().toString().trim();
            String updated_product_code = editText_Code.getText().toString().trim();
            String updated_category_id = selectedCategoryID;
            String updated_buy = editText_Buy.getText().toString().trim();
            String updated_stock = editText_Stock.getText().toString().trim();
            String updated_price = editText_Price.getText().toString().trim();
            String updated_weight_unit_id = selectedWeightUnitID;
            String updated_last_update = datetime;
            String updated_information = editText_Information.getText().toString().trim();
            String updated_supplier_id = selectedSupplierID;

            if (updated_product_name.isEmpty()) {
                editText_Name.setError(getString(R.string.product_name_cannot_be_empty));
                editText_Name.requestFocus();
                return;
            }

            if (updated_category_id == null || updated_category_id.isEmpty() || "0".equals(updated_category_id)) {
                editText_Category.setError(getString(R.string.product_category_cannot_be_empty));
                editText_Category.requestFocus();
                return;
            }

            if (updated_stock.isEmpty()) {
                editText_Stock.setError(getString(R.string.product_stock_cannot_be_empty));
                editText_Stock.requestFocus();
                return;
            }

            if (updated_price.isEmpty()) {
                editText_Price.setError(getString(R.string.product_price_cannot_be_empty));
                editText_Price.requestFocus();
                return;
            }

            if (updated_supplier_id == null || updated_supplier_id.isEmpty() || "0".equals(updated_supplier_id)) {
                editText_Supplier.setError(getString(R.string.product_supplier_cannot_be_empty));
                editText_Supplier.requestFocus();
                return;
            }

            DatabaseAccess da = DatabaseAccess.getInstance(EditProductActivity.this);
            da.open();

            // Since we're in Option A, we no longer pass total_qty, disc_qty, or weight
            boolean updated = da.updateProduct(
                    updated_product_name,
                    updated_product_code,
                    updated_category_id,
                    updated_buy,
                    updated_stock,
                    updated_price,
                    null,  // total_qty removed
                    null,  // disc_qty removed
                    null,  // weight removed
                    updated_weight_unit_id,
                    updated_last_update,
                    updated_information,
                    updated_supplier_id,
                    EditProductActivity.this.productID
            );

            da.close();

            if (updated) {
                Toasty.success(EditProductActivity.this, R.string.update_successfully, Toasty.LENGTH_SHORT).show();
                Intent intent = new Intent(EditProductActivity.this, ProductActivity.class);
                startActivity(intent);
            } else {
                Toasty.error(EditProductActivity.this, R.string.failed, Toasty.LENGTH_SHORT).show();
            }
        });
    }

    private void initViews() {
        editText_Name = findViewById(R.id.et_product_name);
        editText_Code = findViewById(R.id.et_product_code);
        imageView_ScanCode = findViewById(R.id.img_scan_code);
        editText_Category = findViewById(R.id.et_product_category);
        editText_Buy = findViewById(R.id.et_buy);
        editText_Stock = findViewById(R.id.et_product_stock);
        editText_Price = findViewById(R.id.et_product_price);
//        editText_Total_Qty = findViewById(R.id.et_product_total_qty);
//        editText_Disc_Qty = findViewById(R.id.et_product_disc_qty);
//        editText_Weight = findViewById(R.id.et_product_weight);
        editText_Weight_Unit = findViewById(R.id.et_product_weight_unit);
        editText_Last_Update = findViewById(R.id.et_product_last_update);
        editText_Information = findViewById(R.id.et_product_information);
        editText_Supplier = findViewById(R.id.et_product_supplier);
        textView_Edit_Product = findViewById(R.id.tv_edit_product);
        textView_Update_Product = findViewById(R.id.tv_update_product);
    }

    private void initDefaults() {
        setEditable(false);
        editText_Last_Update.setEnabled(false);
        textView_Update_Product.setVisibility(View.GONE);
    }

    private void setEditable(boolean enabled) {
        editText_Name.setEnabled(enabled);
        editText_Code.setEnabled(enabled);
        imageView_ScanCode.setEnabled(enabled);
        editText_Category.setEnabled(enabled);
        editText_Buy.setEnabled(enabled);
        editText_Stock.setEnabled(enabled);
        editText_Price.setEnabled(enabled);
//        editText_Total_Qty.setEnabled(enabled);
//        editText_Disc_Qty.setEnabled(enabled);
//        editText_Weight.setEnabled(enabled);
        editText_Weight_Unit.setEnabled(enabled);
        editText_Information.setEnabled(enabled);
        editText_Supplier.setEnabled(enabled);
    }

    private void setTextColor(int color) {
        editText_Name.setTextColor(color);
        editText_Code.setTextColor(color);
        editText_Category.setTextColor(color);
        editText_Buy.setTextColor(color);
        editText_Stock.setTextColor(color);
        editText_Price.setTextColor(color);
//        editText_Total_Qty.setTextColor(color);
//        editText_Disc_Qty.setTextColor(color);
//        editText_Weight.setTextColor(color);
        editText_Weight_Unit.setTextColor(color);
        editText_Last_Update.setTextColor(color);
        editText_Information.setTextColor(color);
        editText_Supplier.setTextColor(color);
    }

    private void showSelectionDialog(String title,
                                     List<String> items,
                                     final java.util.function.Consumer<String> onSelected) {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        adapter.addAll(items);

        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_list_search, null);
        dialog.setView(dialogView);
        dialog.setCancelable(false);

        ListView dialog_list = dialogView.findViewById(R.id.dialog_list);
        TextView dialog_title = dialogView.findViewById(R.id.dialog_title);
        EditText dialog_input = dialogView.findViewById(R.id.dialog_input);
        Button dialog_button = dialogView.findViewById(R.id.dialog_button);

        dialog_title.setText(title);
        dialog_list.setVerticalScrollBarEnabled(true);
        dialog_list.setAdapter(adapter);

        dialog_input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        AlertDialog alertDialog = dialog.create();
        dialog_button.setOnClickListener(v -> alertDialog.dismiss());
        alertDialog.show();

        dialog_list.setOnItemClickListener((parent, view, position, id) -> {
            alertDialog.dismiss();
            String selectedItem = adapter.getItem(position);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                onSelected.accept(selectedItem);
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
