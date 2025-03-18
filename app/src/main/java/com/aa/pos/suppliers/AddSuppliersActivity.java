package com.aa.pos.suppliers;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.aa.pos.R;
import com.aa.pos.database.DatabaseAccess;
import com.opencsv.CSVReader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import android.net.Uri;
import android.os.Bundle;

import es.dmoral.toasty.Toasty;

public class AddSuppliersActivity extends AppCompatActivity {

    EditText editText_Name;
    EditText editText_Address;
    EditText editText_Contact;
    EditText editText_Fax;
    EditText editText_Sales;
    EditText editText_Hp;
    EditText editText_Account;
    EditText editText_Information;
    EditText editText_LastUpdate;
    TextView textView_Add;
    Calendar calendar;
    SimpleDateFormat simpleDateFormat;
    private String datetime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_suppliers);

        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(R.string.add_suppliers);

        this.editText_Name = findViewById(R.id.et_supplier_name);
        this.editText_Address = findViewById(R.id.et_supplier_address);
        this.editText_Contact = findViewById(R.id.et_supplier_contact);
        this.editText_Fax = findViewById(R.id.et_supplier_fax);
        this.editText_Sales = findViewById(R.id.et_supplier_sales);
        this.editText_Hp = findViewById(R.id.et_supplier_hp);
        this.editText_Account = findViewById(R.id.et_supplier_account);
        this.editText_Information = findViewById(R.id.et_supplier_information);
        this.editText_LastUpdate = findViewById(R.id.et_supplier_last_update);
        this.editText_LastUpdate.setEnabled(false);
        this.textView_Add = findViewById(R.id.tv_add_supplier);

        this.textView_Add.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SimpleDateFormat")
            @Override
            public void onClick(View v) {
                calendar = Calendar.getInstance();
                simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                datetime = simpleDateFormat.format(calendar.getTime());

                String suppliers_name = AddSuppliersActivity.this.editText_Name.getText().toString().trim();
                String suppliers_address = AddSuppliersActivity.this.editText_Address.getText().toString().trim();
                String suppliers_contact = AddSuppliersActivity.this.editText_Contact.getText().toString().trim();
                String suppliers_fax = AddSuppliersActivity.this.editText_Fax.getText().toString().trim();
                String suppliers_sales = AddSuppliersActivity.this.editText_Sales.getText().toString().trim();
                String suppliers_hp = AddSuppliersActivity.this.editText_Hp.getText().toString().trim();
                String suppliers_account = AddSuppliersActivity.this.editText_Account.getText().toString().trim();
                String suppliers_information = AddSuppliersActivity.this.editText_Information.getText().toString().trim();
                String suppliers_last_update = AddSuppliersActivity.this.datetime;
                //String suppliers_last_update = AddSuppliersActivity.this.editText_LastUpdate.getText().toString().trim();

                if (suppliers_name.isEmpty()) {
                    AddSuppliersActivity.this.editText_Name.setError(AddSuppliersActivity.this.getString(R.string.enter_suppliers_name));
                    AddSuppliersActivity.this.editText_Name.requestFocus();
                } else if (suppliers_address.isEmpty()) {
                    AddSuppliersActivity.this.editText_Address.setError(AddSuppliersActivity.this.getString(R.string.enter_suppliers_address));
                    AddSuppliersActivity.this.editText_Address.requestFocus();
                } else if (suppliers_contact.isEmpty()) {
                    AddSuppliersActivity.this.editText_Contact.setError(AddSuppliersActivity.this.getString(R.string.enter_suppliers_contact));
                    AddSuppliersActivity.this.editText_Contact.requestFocus();
                } else if (suppliers_hp.isEmpty()) {
                    AddSuppliersActivity.this.editText_Hp.setError(AddSuppliersActivity.this.getString(R.string.enter_suppliers_hp));
                    AddSuppliersActivity.this.editText_Hp.requestFocus();
                } else if (suppliers_account.isEmpty()) {
                    AddSuppliersActivity.this.editText_Account.setError(AddSuppliersActivity.this.getString(R.string.enter_suppliers_account));
                    AddSuppliersActivity.this.editText_Account.requestFocus();
                } else {
                    DatabaseAccess databaseAccess = DatabaseAccess.getInstance(AddSuppliersActivity.this);
                    databaseAccess.open();
                    if (databaseAccess.addSupplier(suppliers_name, suppliers_address, suppliers_contact, suppliers_fax, suppliers_sales, suppliers_hp, suppliers_account, suppliers_information)) {
                        Toasty.success(AddSuppliersActivity.this, (int) R.string.suppliers_successfully_added, Toasty.LENGTH_SHORT).show();
                        Intent intent = new Intent(AddSuppliersActivity.this, SuppliersActivity.class);
                        //intent.addFlags(PagedChannelRandomAccessSource.DEFAULT_TOTAL_BUFSIZE);
                        AddSuppliersActivity.this.startActivity(intent);
                        return;
                    }
                    databaseAccess.close();
                    Toasty.error(AddSuppliersActivity.this, (int) R.string.failed, Toasty.LENGTH_SHORT).show();
                }
            }
        });
    }


    @Override
    public void onBackPressed() {
        startActivity(new Intent(this, SuppliersActivity.class));
        finish();
    }


    private void fileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*"); // Allow all file types
        String[] mimeTypes = {"text/csv", "text/comma-separated-values", "application/csv"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        startActivityForResult(intent, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            readCSVFromUri(uri);
        }
    }

    private void readCSVFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            CSVReader reader = new CSVReader(new InputStreamReader(inputStream));
            String[] nextLine;

            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(AddSuppliersActivity.this);
            databaseAccess.open();

            boolean isFileReadSuccessfully = false;

            while ((nextLine = reader.readNext()) != null) {
                // Access each column in the row
                String suppliersName = nextLine[0];
                String suppliersAddress = nextLine[1];
                String suppliersContact = nextLine[2];
                String suppliersFax = nextLine[3];
                String suppliersSales = nextLine[4];
                String suppliersHp = nextLine[5];
                String suppliersAccount = nextLine[6];
                String suppliersInformation = nextLine[7];
                String suppliersLastUpdate = nextLine[8];

                if (!databaseAccess.isSupplierExists(suppliersName)) {  // Check if supplier already exists
                    if (databaseAccess.addSupplier(suppliersName, suppliersAddress, suppliersContact, suppliersFax, suppliersSales, suppliersHp, suppliersAccount, suppliersInformation)) {
                        isFileReadSuccessfully = true;
                    } else {
                        Toasty.error(AddSuppliersActivity.this, R.string.failed, Toasty.LENGTH_SHORT).show();
                    }
                }
            }

            databaseAccess.close();

            if (isFileReadSuccessfully) {
                Toasty.success(AddSuppliersActivity.this, R.string.suppliers_successfully_added, Toasty.LENGTH_SHORT).show();

                Intent intent = new Intent(AddSuppliersActivity.this, SuppliersActivity.class);
                AddSuppliersActivity.this.startActivity(intent);
                AddSuppliersActivity.this.finish();
            }

        } catch (Exception e) {
            Toasty.error(AddSuppliersActivity.this, R.string.data_import_fail, Toasty.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.add_supplier_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() != R.id.menu_import_supplier) {
            System.out.println("am working from here");
            return super.onOptionsItemSelected(item);
        } else {
            fileChooser();
            return true;
        }
    }

    
}