package com.aa.pos.print;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.aa.pos.CashierDashboard;
import com.aa.pos.Configs;
import com.aa.pos.DashboardActivity;
import com.aa.pos.R;
import com.aa.pos.adapter.OrderAdapter;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.transactions.TransactionManager;

import java.util.HashMap;
import java.util.List;

import es.dmoral.toasty.Toasty;

import static com.aa.pos.LoginActivity.item;

import org.json.JSONException;

/*
 * Created by Ahmad Abu Hasan on 07/10/2021
 */

public class OrdersActivity extends AppCompatActivity {

    EditText editText_Search;
    TextView textView_NoProducts;
    ImageView imgNoProduct;
    private RecyclerView recyclerView;
    private OrderAdapter orderAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(R.string.order_history);

        this.editText_Search = findViewById(R.id.et_search_order);
        this.textView_NoProducts = findViewById(R.id.tv_no_order);
        this.imgNoProduct = findViewById(R.id.image_no_product);
        this.recyclerView = findViewById(R.id.order_recyclerview);

        this.recyclerView.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        this.recyclerView.setHasFixedSize(true);

        this.textView_NoProducts.setVisibility(View.GONE);
        this.imgNoProduct.setVisibility(View.GONE);

        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();
        List<HashMap<String, String>> transactions = databaseAccess.getOrderList();


        if (transactions.size() <= 0) {
            Toasty.info(this, (int) R.string.no_order_found, Toasty.LENGTH_SHORT).show();
            this.recyclerView.setVisibility(View.GONE);
            this.imgNoProduct.setVisibility(View.VISIBLE);
            this.imgNoProduct.setImageResource(R.drawable.not_found);
            this.textView_NoProducts.setVisibility(View.VISIBLE);
        } else {
            OrderAdapter orderAdapter1 = new OrderAdapter(this, transactions);
            this.orderAdapter = orderAdapter1;
            this.recyclerView.setAdapter(orderAdapter1);
        }

        this.editText_Search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                DatabaseAccess databaseAccess = DatabaseAccess.getInstance(OrdersActivity.this);
                databaseAccess.open();
                List<HashMap<String, String>> searchOrder = databaseAccess.searchOrderList(s.toString());
                if (searchOrder.size() <= 0) {
                    OrdersActivity.this.recyclerView.setVisibility(View.GONE);
                    OrdersActivity.this.imgNoProduct.setVisibility(View.VISIBLE);
                    OrdersActivity.this.imgNoProduct.setImageResource(R.drawable.no_data);
                    return;
                }
                OrdersActivity.this.recyclerView.setVisibility(View.VISIBLE);
                OrdersActivity.this.imgNoProduct.setVisibility(View.GONE);
                OrdersActivity.this.recyclerView.setAdapter(new OrderAdapter(OrdersActivity.this, searchOrder));

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });



//        TransactionManager.getInstance().upLoadTransactions(getApplicationContext());

        TransactionManager.getInstance().bulkUploadTransactions(getApplicationContext());
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != android.R.id.home) {
            return super.onOptionsItemSelected(item);
        }
        onBackPressed();
        return true;
    }

    public void onBackPressed() {
        String userType = Configs.getLoggedUserType(getApplicationContext());
        if (userType.equals("Till Cashier")) {
            startActivity(new Intent(this, CashierDashboard.class));
        } else if (userType.equals("Administrator")) {
            startActivity(new Intent(this, DashboardActivity.class));
        }
        finish();
    }
}