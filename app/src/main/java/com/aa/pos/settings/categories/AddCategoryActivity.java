package com.aa.pos.settings.categories;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.aa.pos.R;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.suppliers.SuppliersActivity;
import com.opencsv.CSVReader;
//import com.itextpdf.text.io.PagedChannelRandomAccessSource;

import java.io.InputStream;
import java.io.InputStreamReader;

import es.dmoral.toasty.Toasty;

/*
 * Created by Ahmad Abu Hasan on 28/01/2021
 */

public class AddCategoryActivity extends AppCompatActivity {

    EditText editText_Category;
    TextView textView_Add;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(R.string.add_category);

        this.editText_Category = findViewById(R.id.et_category_name);
        this.textView_Add = findViewById(R.id.tv_add_category);

        this.textView_Add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String category_name = AddCategoryActivity.this.editText_Category.getText().toString().trim();
                if (category_name.isEmpty()) {
                    AddCategoryActivity.this.editText_Category.setError(AddCategoryActivity.this.getString(R.string.enter_category_name));
                    AddCategoryActivity.this.editText_Category.requestFocus();
                    return;
                }
                DatabaseAccess databaseAccess = DatabaseAccess.getInstance(AddCategoryActivity.this);
                databaseAccess.open();
                if (databaseAccess.addCategory(category_name)) {
                    Toasty.success(AddCategoryActivity.this, (int) R.string.category_added_successfully, Toasty.LENGTH_SHORT).show();
                    Intent intent = new Intent(AddCategoryActivity.this, CategoriesActivity.class);
                    //intent.addFlags(PagedChannelRandomAccessSource.DEFAULT_TOTAL_BUFSIZE);
                    AddCategoryActivity.this.startActivity(intent);
                    return;
                }
                Toasty.error(AddCategoryActivity.this, (int) R.string.failed, Toasty.LENGTH_SHORT).show();
            }
        });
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

            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(AddCategoryActivity.this);
            databaseAccess.open();

            boolean isFileReadSuccessfully = false;

            while ((nextLine = reader.readNext()) != null)
                if (!databaseAccess.isCategoryExists(nextLine[0],nextLine[1]))
                    if (databaseAccess.addCategory(nextLine[0], nextLine[1]))
                        isFileReadSuccessfully = true;
                    else
                        Toasty.error(AddCategoryActivity.this, R.string.failed, Toasty.LENGTH_SHORT).show();
                else
                    System.out.println("Category already exists");


            databaseAccess.close();

            if (isFileReadSuccessfully) {
                Toasty.success(AddCategoryActivity.this, R.string.suppliers_successfully_added, Toasty.LENGTH_SHORT).show();

                Intent intent = new Intent(AddCategoryActivity.this, CategoriesActivity.class);
                AddCategoryActivity.this.startActivity(intent);
                AddCategoryActivity.this.finish();
            }

        } catch (Exception e) {
            Toasty.error(AddCategoryActivity.this, R.string.data_import_fail, Toasty.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }





}