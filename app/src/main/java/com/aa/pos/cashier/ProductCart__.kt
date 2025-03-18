//package com.aa.pos.cashier
//
//import android.annotation.SuppressLint
//import android.app.AlertDialog
//import android.content.Context
//import android.content.Intent
//import android.graphics.BitmapFactory
//import android.os.Bundle
//import android.os.RemoteException
//import android.text.Editable
//import android.text.Html
//import android.text.InputType
//import android.text.TextWatcher
//import android.util.Log
//import android.view.MenuItem
//import android.view.View
//import android.view.ViewGroup
//import android.widget.AdapterView.OnItemClickListener
//import android.widget.ArrayAdapter
//import android.widget.Button
//import android.widget.EditText
//import android.widget.ImageButton
//import android.widget.ImageView
//import android.widget.LinearLayout
//import android.widget.ListView
//import android.widget.TextView
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import androidx.appcompat.widget.PopupMenu
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.aa.pos.Configs
//import com.aa.pos.R
//import com.aa.pos.adapter.CartAdapter
//import com.aa.pos.database.DatabaseAccess
//import com.aa.pos.database.DatabaseOpenHelper
//import com.aa.pos.print.OrdersActivity
//import com.aa.pos.utils.IngHelper
//import com.ingenico.android.device.printer.api.OnPrintResultListener
//import com.usdk.apiservice.aidl.printer.AlignMode
//import com.usdk.apiservice.aidl.printer.ECLevel
//import com.usdk.apiservice.aidl.printer.OnPrintListener
//import com.usdk.apiservice.aidl.printer.PrintFormat
//import com.usdk.apiservice.aidl.printer.PrinterData
//import com.usdk.apiservice.aidl.printer.UPrinter
//import es.dmoral.toasty.Toasty
//import org.json.JSONArray
//import org.json.JSONException
//import org.json.JSONObject
//import java.math.BigDecimal
//import java.math.RoundingMode
//import java.text.NumberFormat
//import java.text.SimpleDateFormat
//import java.util.Date
//import java.util.Locale
//
///*
// * Created by Tafadzwa Dondo of tdondo@aa.co.zw
// */
//
//class ProductCart__ : AppCompatActivity() {
//    lateinit var productCartAdapter: CartAdapter
//    lateinit var linearLayout: LinearLayout
//
//    lateinit var customerNames: List<String>
//    lateinit var orderTypeNames: List<String>
//
//    lateinit var imgNoProduct: ImageView
//    lateinit var textView_no_product: TextView
//    lateinit var textView_total_price: TextView
//    lateinit var button_SubmitOrder: Button
//
//
//    private var printer: UPrinter? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_product_cart)
//
//        supportActionBar?.apply {
//            setHomeButtonEnabled(true)
//            setDisplayHomeAsUpEnabled(true)
//            setTitle(R.string.product_cart)
//        }
//
//        val recyclerView = findViewById<RecyclerView>(com.aa.pos.R.id.cart_recyclerview)
//        imgNoProduct = findViewById(R.id.image_no_product)
//        textView_no_product = findViewById(R.id.tv_no_product)
//        textView_total_price = findViewById(R.id.tv_total_price)
//        button_SubmitOrder = findViewById(R.id.btn_submit_order)
//        linearLayout = findViewById(R.id.linear_layout)
//
//        recyclerView.layoutManager = LinearLayoutManager(applicationContext)
//        recyclerView.setHasFixedSize(true)
//
//        textView_no_product.visibility = View.GONE
//
//        val databaseAccess = DatabaseAccess.getInstance(this)
//        databaseAccess.open()
//        val cartProductList = databaseAccess.getCartProduct()
//        if (cartProductList.isEmpty()) {
//            imgNoProduct.setImageResource(R.drawable.empty_cart)
//            imgNoProduct.visibility = View.VISIBLE
//            textView_no_product.visibility = View.VISIBLE
//            button_SubmitOrder.visibility = View.GONE
//            recyclerView.visibility = View.GONE
//            linearLayout.visibility = View.GONE
//            textView_total_price.visibility = View.GONE
//        } else {
//            imgNoProduct.visibility = View.GONE
//            val cartAdapter = CartAdapter(
//                this,
//                cartProductList,
//                textView_total_price,
//                button_SubmitOrder,
//                imgNoProduct,
//                textView_no_product
//            )
//            productCartAdapter = cartAdapter
//            recyclerView.adapter = cartAdapter
//        }
//        button_SubmitOrder.setOnClickListener {
//            dialog()
//        }
//
//        initPinpad()
//    }
//
//
//    private fun initPinpad() {
//        val deviceHelper = IngHelper.me()
//        deviceHelper.init(applicationContext)
//        deviceHelper.bindService()
//        deviceHelper.setServiceListener { version: String? ->
//            deviceHelper.register(true)
//            printer = deviceHelper.getPrinter()
//        }
//    }
//
//    @SuppressLint("SetTextI18n")
////    fun dialogWK() {
////        val databaseAccess = DatabaseAccess.getInstance(this)
////        databaseAccess.open()
////        val rate = databaseAccess.getSetting("RateUSDZIG")
////        val dialog = AlertDialog.Builder(this)
////        val dialogView = layoutInflater.inflate(R.layout.dialog_payment, null) as ViewGroup
////        dialog.setView(dialogView)
////        dialog.setCancelable(false)
////
////        val dialog_btn_close = dialogView.findViewById<ImageButton>(R.id.btn_close)
////        val dialog_btn_submit = dialogView.findViewById<Button>(R.id.btn_submit)
////
////        var dialog_payment_method = dialogView.findViewById<TextView>(R.id.dialog_payment_method)
////        var dialog_img_order_type = dialogView.findViewById<ImageButton>(R.id.img_order_type)
////
////        var dialog_select_currency = dialogView.findViewById<ImageButton>(R.id.img_select_currency)
////        var dialog_currency_text = dialogView.findViewById<TextView>(R.id.dialog_currency)
////        var shop_currency = dialog_currency_text.text.toString()
////
////        var dialog_groweer_or_phone =  dialogView.findViewById<TextView>(R.id.et_grower_number_or_phone_number)
////        var dialog_farmer_name =  dialogView.findViewById<TextView>(R.id.et_farmer_name)
////
////        var dialog_text_sub_total = dialogView.findViewById<TextView>(R.id.dialog_text_sub_total)
////        var dialog_et_cash_portion = dialogView.findViewById<EditText>(R.id.et_dialog_cash_portion)
////        var dialog_text_cash_portion = dialogView.findViewById<TextView>(R.id.textCashPortion)
////        var dialog_text_total_cost = dialogView.findViewById<TextView>(R.id.dialog_text_total_cost)
////
////
////        dialog_text_cash_portion.visibility = View.GONE
////        dialog_et_cash_portion.visibility = View.GONE
////
////        var total_cost = CartAdapter.total_price
////
////        dialog_text_sub_total.text =
////            "$shop_currency ${NumberFormat.getInstance(Locale.getDefault()).format(total_cost)}"
////
////        var calculated_total_cost = total_cost
////        dialog_text_total_cost.text = "$shop_currency ${
////            NumberFormat.getInstance(Locale.getDefault()).format(calculated_total_cost)
////        }"
////
////        dialog_select_currency.setOnClickListener { view ->
////            val popup = PopupMenu(this, view)
////            popup.menuInflater.inflate(R.menu.currency_menu, popup.menu)
////
////            popup.setOnMenuItemClickListener { item ->
////                when (item.itemId) {
////                    R.id.usd -> {
////                        dialog_currency_text.text = "USD"
////                        total_cost = CartAdapter.total_price
////                        shop_currency = dialog_currency_text.text.toString()
////                        dialog_text_sub_total.text =
////                            "$shop_currency ${NumberFormat.getInstance(Locale.getDefault()).format(total_cost)}"
////                        val calculated_total_cost = total_cost
////                        dialog_text_total_cost.text = "$shop_currency ${
////                            NumberFormat.getInstance(Locale.getDefault()).format(calculated_total_cost)
////                        }"
////                        true
////                    }
////                    R.id.zwg -> {
////                        dialog_currency_text.text = "ZWG"
////                        total_cost = CartAdapter.total_price * rate.toDouble()
////                        shop_currency = "ZWG"
////                        dialog_text_sub_total.text =
////                            "$shop_currency ${NumberFormat.getInstance(Locale.getDefault()).format(total_cost)}"
////                        val calculated_total_cost = total_cost
////                        dialog_text_total_cost.text = "$shop_currency ${
////                            NumberFormat.getInstance(Locale.getDefault()).format(calculated_total_cost)
////                        }"
////                        true
////                    }
////                    else -> false
////                }
////            }
////            popup.show()
////        }
////
////        dialog_img_order_type.setOnClickListener { view ->
////            val popup = PopupMenu(this, view)
////            popup.menuInflater.inflate(R.menu.payment_method, popup.menu)
////            popup.setOnMenuItemClickListener { item ->
////                when (item.itemId) {
////                    R.id.cash, R.id.ecocash -> {
////                        dialog_payment_method.text = when (item.itemId) {
////                            R.id.cash -> "Cash Payment"
////                            R.id.ecocash -> "Ecocash"
////                            else -> ""
////                        }
////                        dialog_text_cash_portion.apply {
////                            visibility = View.GONE
////                        }
////                        dialog_et_cash_portion.apply {
////                            visibility = View.GONE
////                        }
////                        true
////                    }
////                    R.id.cash_n_ecocash -> {
////                        dialog_payment_method.text = when (item.itemId) {
////                            R.id.cash_n_ecocash -> "Cash+Ecocash"
////                            else -> ""
////                        }
////                        dialog_text_cash_portion.apply {
////                            visibility = View.VISIBLE
////                        }
////                        dialog_et_cash_portion.apply {
////                            visibility = View.VISIBLE
////                        }
////                        true
////                    }
////                    else -> false
////                }
////            }
////            popup.show()
////        }
////
////        dialog_et_cash_portion.inputType =
////            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
////        dialog_et_cash_portion.addTextChangedListener(object : TextWatcher {
////            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
////
////            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
////                val get_discount = s.toString()
////                if (get_discount.isNotEmpty()) {
////                    val discount = get_discount.toDouble()
////                    if (discount > total_cost ) {
////                        dialog_et_cash_portion.error =
////                            getString(R.string.discount_cant_be_greater_than_total_price)
////                        dialog_et_cash_portion.requestFocus()
////                        dialog_btn_submit.visibility = View.INVISIBLE
////                        return
////                    }
////                    dialog_btn_submit.visibility = View.VISIBLE
////                    dialog_text_total_cost.text = "$shop_currency ${
////                        NumberFormat.getInstance(Locale.getDefault())
////                            .format((total_cost ) - discount)
////                    }"
////                    return
////                }
////                val calculated_total_cost = total_cost
////                dialog_text_total_cost.text = "$shop_currency ${
////                    NumberFormat.getInstance(Locale.getDefault()).format(calculated_total_cost)
////                }"
////            }
////
////            override fun afterTextChanged(s: Editable) {}
////        })
////
////        customerNames = ArrayList()
////        orderTypeNames = ArrayList()
////
////        val alertDialog = dialog.create()
////        alertDialog.show()
////
////        dialog_btn_close.setOnClickListener {
////            alertDialog.dismiss()
////        }
////
////
////        dialog_btn_submit.setOnClickListener {
////            setTransactionsConfigs()
////
////            var cash_portion: String
////            val paymentMethod = dialog_payment_method.text.toString().trim()
////            val customer_name = dialog_farmer_name.text.toString().trim()
////            var customerNumber = dialog_groweer_or_phone.text.toString().trim()
////            val cash_portion1 = dialog_et_cash_portion.text.toString().trim()
////            shop_currency = dialog_currency_text.text.toString()
////            total_cost = if (shop_currency == "USD") {
////                CartAdapter.total_price
////            } else {
////                CartAdapter.total_price * rate.toDouble()
////            }
////            var total_cost_string = total_cost.toString().trim()
////            cash_portion = if (cash_portion1.isEmpty()) {
////                "0.00"
////            } else {
////                cash_portion1
////            }
////
////
////            // Check if customerName is empty
////            if (customerNumber.isEmpty()) {
////                customerNumber = ""
//////                Toast.makeText(this, "Please enter the Phone Number or Grower Number", Toast.LENGTH_SHORT).show()
//////                return@setOnClickListener
////            }
////            val (customer_phone_number, customer_grower_number) =
////                if (customerNumber.startsWith("V") || customerNumber.startsWith("v") || customerNumber.startsWith("B") || customerNumber.startsWith("b") && customerNumber.length < 10) {
////                    "" to customerNumber
////                } else {
////                    customerNumber to ""
////                }
////
////
////            val timeStamp = SimpleDateFormat("yyMMddHHmmss", Locale.getDefault()).format(Date())
////            var databaseAccess = DatabaseAccess.getInstance(this)
////            databaseAccess.open()
////            val pos_id = databaseAccess.getSetting("pos_id")
////            val uuid = "$pos_id-$timeStamp"
////            Configs.logStaff("the uuid yedu is $uuid")
////
////
////            if (paymentMethod == "Cash Payment") {
////                cash_portion = total_cost_string
////
////                proceedOrder(
////                    uuid,
////                    paymentMethod,
////                    "",
////                    cash_portion,
////                    total_cost_string,
////                    shop_currency,
////                    rate,
////                    customer_phone_number,
////                    customer_grower_number,
////                    customer_name
////                )
////            }
////            else {
////                //ToDo processing online payments
////            }
////
////            alertDialog.dismiss()
////        }
////    }
//
//
//    fun dialog() {
//        val databaseAccess = DatabaseAccess.getInstance(this)
//        databaseAccess.open()
//        val shopData: List<HashMap<String, String>> = databaseAccess.shopInformation
//        val shop_currency = shopData[0][DatabaseOpenHelper.SHOP_CURRENCY]
//        val tax = shopData[0][DatabaseOpenHelper.SHOP_TAX]
//        val getTax = tax!!.toDouble()
//
//        val dialog = AlertDialog.Builder(this)
//        val dialogView: View = layoutInflater.inflate(R.layout.dialog_payment, null as ViewGroup?)
//        dialog.setView(dialogView)
//        dialog.setCancelable(false)
//
//        val dialog_btn_close = dialogView.findViewById<ImageButton>(R.id.btn_close)
//        val dialog_btn_submit = dialogView.findViewById<Button>(R.id.btn_submit)
//
//        val dialog_customer = dialogView.findViewById<EditText>(R.id.et_customer_name)
//        val dialog_img_order_type = dialogView.findViewById<ImageButton>(R.id.img_order_type)
//        val dialog_order_payment_method = dialogView.findViewById<TextView>(R.id.dialog_payment_method)
//        val dialog_img_order_payment_method = dialogView.findViewById<ImageButton>(R.id.img_order_type)
//
//        val dialog_text_sub_total = dialogView.findViewById<TextView>(R.id.dialog_text_sub_total)
//        val dialog_et_discount = dialogView.findViewById<EditText>(R.id.et_dialog_discount)
//        val dialog_text_total_cost = dialogView.findViewById<TextView>(R.id.dialog_text_total_cost)
//
//        val total_cost = CartAdapter.total_price
//        val sb = shop_currency +
//                " " +
//                NumberFormat.getInstance(Locale.getDefault()).format(total_cost)
//        dialog_text_sub_total.text = sb
//
//        val calculated_tax = (total_cost * getTax) / 100.0
//        val calculated_total_cost: Double = total_cost + calculated_tax
//        dialog_text_total_cost.text =
//            shop_currency + " " + NumberFormat.getInstance(Locale.getDefault())
//                .format(calculated_total_cost)
//
//        dialog_et_discount.inputType =
//            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
//        dialog_et_discount.addTextChangedListener(object : TextWatcher {
//            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
//            }
//
//            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
//                val get_discount = s.toString()
//                if (!get_discount.isEmpty()) {
//                    val discount = get_discount.toDouble()
//                    if (discount > total_cost + calculated_tax) {
//                        dialog_et_discount.error =
//                            this@ProductCart__.getString(R.string.discount_cant_be_greater_than_total_price)
//                        dialog_et_discount.requestFocus()
//                        dialog_btn_submit.visibility = View.INVISIBLE
//                        return
//                    }
//                    dialog_btn_submit.visibility = View.VISIBLE
//                    dialog_text_total_cost.text =
//                        shop_currency + " " + NumberFormat.getInstance(Locale.getDefault())
//                            .format((total_cost + calculated_tax) - discount)
//                    return
//                }
//                val calculated_total_cost: Double = (total_cost + calculated_tax) // - Utils.DOUBLE_EPSILON
//                dialog_text_total_cost.text = shop_currency + " " + NumberFormat.getInstance(Locale.getDefault())
//                        .format(calculated_total_cost)
//            }
//
//            override fun afterTextChanged(s: Editable) {
//            }
//        })
//
//        val alertDialog = dialog.create()
//        alertDialog.show()
//
//        dialog_btn_close.setOnClickListener { alertDialog.dismiss() }
//
//
//
//        dialog_btn_submit.setOnClickListener {
//            val orderType = "Pick Up"
//            val orderPaymentMethod = dialog_order_payment_method.text.toString().trim()
//            val customerName = dialog_customer.text.toString().trim()
//            val discount1 = dialog_et_discount.text.toString().trim()
//            val discount = if (discount1.isEmpty()) "0.00" else discount1
//            ProductCart().proceedOrder(orderType, orderPaymentMethod, customerName, calculated_tax, discount)
//            alertDialog.dismiss()
//        }
//
//    }
//
//    private fun setTransactionsConfigs(
//        paymentMethod: String? = null,
//        farmRegion: String? = null,
//        discount: String? = null,
//        totalCostString: String? = null,
//        shopCurrency: String? = null,
//        rate: String? = null,
//        customerPhoneNumber: String? = null,
//        customerGrowerNumber: String? = null,
//        customerName: String? = null
//    ) {
//        Configs.paymentMethod = paymentMethod
//        Configs.farmRegion = farmRegion
//        Configs.cashPortion = discount
//        Configs.total_cost_string = totalCostString
//        Configs.shop_currency = shopCurrency
//        Configs.rate = rate
//        Configs.customer_phone_number = customerPhoneNumber
//        Configs.customer_grower_number = customerGrowerNumber
//        Configs.customer_name = customerName
//    }
//
//
//    fun proceedOrderWOrking(
//        uuid: String,
//        paymentMethod: String,
//        farmRegion: String,
//        cashPortion: String,
//        total_cost: String,
//        currency: String?,
//        rate: String?,
//        customer_phone_num: String?,
//        customer_grower_num: String?,
//        customer_name: String?
//    )
//
//    {
//
//
//        val productId = DatabaseOpenHelper.PRODUCT_ID
//        val databaseAccess = DatabaseAccess.getInstance(this)
//        databaseAccess.open()
//        if (databaseAccess.getCartItemCount() > 0) {
//            databaseAccess.open()
//            val lines = databaseAccess.getCartProduct()
//            if (lines.isEmpty()) {
//                Toasty.error(this, R.string.no_product_found, Toasty.LENGTH_SHORT).show()
//                return
//            }
//
//            databaseAccess.open()
//            val merchant_id = databaseAccess.getSetting("merchant_id")
//            val terminal_id = databaseAccess.getSetting("terminal_id")
//
//            val timeStamp = SimpleDateFormat("MMMM d, yyyy HH:mm:ss", Locale.getDefault()).format(Date())
//
//            val paymentMethodObjString = createPaymentMethodObjString(total_cost,cashPortion,paymentMethod)
//
//            val obj = JSONObject()
//            try {
//                obj.put(DatabaseOpenHelper.TRAN_CURRENCY, currency) //SC
//                obj.put(DatabaseOpenHelper.TRAN_MERCHANTID, merchant_id)
//
//                try {
//                    obj.put(DatabaseOpenHelper.TRAN_PAYMENT_METHOD, paymentMethodObjString)
//                    obj.put(DatabaseOpenHelper.TRAN_RATE, rate)
//                    obj.put(DatabaseOpenHelper.TRAN_CUSTOMER_PHONE_NUMBER, customer_phone_num)
//                    obj.put(DatabaseOpenHelper.TRAN_CUSTOMER_GROWER_NUMBER, customer_grower_num)
//                    obj.put(DatabaseOpenHelper.TRAN_CUSTOMER_NAME, customer_name)
//                    obj.put(DatabaseOpenHelper.TRAN_REF_NUMBER, uuid)
//
//                    try {
//                        obj.put(DatabaseOpenHelper.TRAN_REGION, farmRegion)
//                        obj.put(DatabaseOpenHelper.TRAN_TERMINALID, terminal_id)
//                        obj.put(DatabaseOpenHelper.TRAN_TIMESTAMP, timeStamp)
//                        obj.put(DatabaseOpenHelper.TRAN_TOTAL_PRICE, total_cost)
//                        obj.put(DatabaseOpenHelper.TRAN_CASHPORTION, cashPortion)
//
//
//                        val array = JSONArray()
//                        for (i in lines.indices) {
//                            databaseAccess.open()
//                            val product_id = lines[i][productId]
//                            databaseAccess.open()
//                            var product_name = databaseAccess.getProductName(product_id)
//                            databaseAccess.open()
//
//                            val objp = JSONObject()
//                            objp.put(DatabaseOpenHelper.TRAN_LINE_QUANTITY, lines[i][DatabaseOpenHelper.CART_PRODUCT_QTY])
//                            objp.put(DatabaseOpenHelper.TRAN_REF_NUMBER, uuid)
//                            objp.put("ProductName", product_name)
//                            objp.put(DatabaseOpenHelper.TRAN_LINE_PRODUCTID, lines[i][DatabaseOpenHelper.CART_PRODUCT_CODE] )
//                            objp.put(DatabaseOpenHelper.TRAN_LINE_UNIT, "ea")
//                            objp.put(DatabaseOpenHelper.TRAN_LINE_UNIT_PRICE, lines[i][DatabaseOpenHelper.CART_PRODUCT_PRICE] )
//                            objp.put(DatabaseOpenHelper.TRAN_LINE_PACKET_NUMBER, lines[i][DatabaseOpenHelper.CART_PRODUCT_PACKET_NUMBER] )
//                            array.put(objp)
//                        }
//                        obj.put(DatabaseOpenHelper.TRAN_LINEITEMS, array)
//                    } catch (e3: JSONException) {
//                        e3.printStackTrace()
//                        saveOrderInOfflineDb(obj)
//                        return
//                    }
//                } catch (e4: JSONException) {
//                    e4.printStackTrace()
//                    saveOrderInOfflineDb(obj)
//                    return
//                }
//            } catch (e5: JSONException) {
//                e5.printStackTrace()
//                saveOrderInOfflineDb(obj)
//                return
//            }
//            saveOrderInOfflineDb(obj)
//        } else {
//            Toasty.error(this, R.string.no_product_in_cart, Toasty.LENGTH_SHORT).show()
//        }
//
//    }
//
//
//    private fun saveOrderInOfflineDbWK(obj: JSONObject) {
//        val databaseAccess = DatabaseAccess.getInstance(this)
//        databaseAccess.open()
//        databaseAccess.saveTransactionDump(obj)
//
//        try {
//            printReceiptOfMyOwnDesign("Customer Copy" , obj)
//        } catch (e: java.lang.Exception) {
//            e.printStackTrace()
//            Configs.logStaff(e.javaClass.getSimpleName() + " : " + e.message)
//        }
//    }
//
//    private fun saveOrderInOfflineDbNOW(obj: JSONObject) {
//        val timeStamp = SimpleDateFormat("yyMMdd-HHmmss", Locale.getDefault()).format(Date())
//        val databaseAccess = DatabaseAccess.getInstance(this)
//        databaseAccess.open()
//        databaseAccess.insertOrder(timeStamp, obj)
//
//        try {
//            printReceiptOfMyOwnDesign("Customer Copy" , obj)
//        } catch (e: java.lang.Exception) {
//            e.printStackTrace()
//            Configs.logStaff(e.javaClass.getSimpleName() + " : " + e.message)
//        }
////        Toasty.success(this, getString(R.string.order_done_successful), Toasty.LENGTH_SHORT).show()
////        startActivity(Intent(this, OrdersActivity::class.java))
////        finish()
//    }
//
//    private fun saveOrderInOfflineDb(obj: JSONObject) {
//        val timeStamp = SimpleDateFormat("yyMMdd-HHmmss", Locale.getDefault()).format(Date())
//        val databaseAccess = DatabaseAccess.getInstance(this)
//
//        try {
//            databaseAccess.open()
//            databaseAccess.insertOrder(timeStamp, obj)
//
//            printReceiptOfMyOwnDesign("Customer Copy", obj)
//        } catch (e: Exception) {
//            e.printStackTrace()
//            Configs.logStaff(e.javaClass.simpleName + " : " + e.message)
//        } finally {
//            databaseAccess.close()
//        }
//    }
//
//
//    private fun showAlertDialogOptionForAnotherReceipt(obj: JSONObject) {
//        if (!isFinishing) {
//            val builder = AlertDialog.Builder(this)
//            builder.setTitle("PRINT MERCHANT COPY?")
//
//            builder.setPositiveButton("Print") { _, _ ->
//                printReceiptOfMyOwnDesign("Merchant Copy", obj)
//            }
//            builder.setNegativeButton("Continue") { _, _ ->
//                Toasty.success(this, R.string.order_done_successful, Toasty.LENGTH_SHORT).show()
//                startActivity(Intent(this, OrdersActivity::class.java))
//                finish()
//            }
//            builder.show()
//        }
//        else {
//            startActivity(Intent(this, OrdersActivity::class.java))
//            finish()
//        }
//    }
//
//    @Throws(RemoteException::class)
//    private fun printReceiptOfMyOwnDesign(receiptCopy: String, obj: JSONObject) {
//        printer?.clear()
//
//
//        val logoBitmap = BitmapFactory.decodeResource(resources, R.drawable.hardware_logo);
//        if (logoBitmap != null) {
////            app.printer?.addImage(logoBitmap, PrintOptions(0, PrintOptions.Scaling.FIT))
////            app.printer?.print(printerResultListener)
//        }
//
//
//        printer!!.setPrnGray(10)
//        printer?.addText(AlignMode.CENTER, receiptCopy)
//
//        printer?.addText(AlignMode.CENTER, "")
//
//        val labels = arrayOf("MerchantId", "TerminalId", "Currency", "Time")
//        val myReceipt = ArrayList<Bundle>()
//
//        for (label in labels) {
//            val value = obj.getString(label)
//
//            // Skip if value is null, empty, or whitespace-only
//            if (value.isNullOrBlank()) {
//                continue  // Skip to next iteration
//            }
//
//            val labelBundle = Bundle().apply {
//                putString(PrinterData.TEXT, label)
//                putInt(PrinterData.ASC_SCALE, 1)
//                putInt(PrinterData.ASC_SIZE, 2)
//                putInt(PrinterData.ALIGN_MODE, AlignMode.LEFT)
//            }
//
//            val valueBundle = Bundle().apply {
//                putString(PrinterData.TEXT, value)
//                putInt(PrinterData.ASC_SCALE, 1)
//                putInt(PrinterData.ASC_SIZE, 1)
//                putInt(PrinterData.ALIGN_MODE, AlignMode.RIGHT)
//            }
//
//            myReceipt.add(labelBundle)
//            myReceipt.add(valueBundle)
//        }
//        printer?.addMixStyleText(myReceipt)
//        printer?.addText(AlignMode.CENTER, "")
//
//
//        printer?.setPrintFormat(PrintFormat.FORMAT_MOREDATAPROC, PrintFormat.VALUE_MOREDATAPROC_PRNTOEND)
//
//        val lineItems = obj.getJSONArray("LineItems")
//        val databaseAccess = DatabaseAccess.getInstance(this)
//        for (i in 0 until lineItems.length()) {
//            val item = lineItems.getJSONObject(i)
//            val quantity = item.getString("Quantity")
////            val packet = item.getString(DatabaseOpenHelper.TRAN_LINE_PACKET_NUMBER)
//            val packet = item.optString(DatabaseOpenHelper.TRAN_LINE_PACKET_NUMBER,"")
//
//            val productName = item.getString("ProductName")
//            val currency = obj.getString("Currency")
//            val unitPrice = item.getString("UnitPrice").toDouble()
//            val adjustedUnitPrice = if (currency == "ZiG") unitPrice * obj.getString(DatabaseOpenHelper.TRAN_RATE).toDouble() else unitPrice
//            var total = BigDecimal(quantity) * BigDecimal(adjustedUnitPrice)
//            total = total.setScale(2, RoundingMode.HALF_EVEN)
//
//            val textBlockList: MutableList<Bundle> = java.util.ArrayList()
//
//            val block1 = Bundle()
//            block1.putString(PrinterData.TEXT, "${i+1}.$productName($quantity)")
//            textBlockList.add(block1)
//
//            val block2 = Bundle()
//            block2.putString(PrinterData.TEXT,  total.toString())
//            textBlockList.add(block2)
//
//            val textBlockList2: MutableList<Bundle> = java.util.ArrayList()
//
//            block1.putInt(PrinterData.ALIGN_MODE, AlignMode.LEFT)
//            block2.putInt(PrinterData.ALIGN_MODE, AlignMode.RIGHT)
//            textBlockList2.add(block1)
//            textBlockList2.add(block2)
//
//            printer!!.setPrintFormat(PrintFormat.FORMAT_MOREDATAPROC, PrintFormat.VALUE_MOREDATAPROC_PRNTOEND)
//            printer?.addMixStyleText(textBlockList2)
//
//            if (packet.isNotEmpty())
//                printer?.addText(AlignMode.CENTER, "[$packet]")
//
//        }
//
//
//        printer?.addText(AlignMode.CENTER, "")
//
//        val totalP = obj.getString("TotalPrice").toDouble()
//        val roundedTotalP = BigDecimal(totalP).setScale(2, RoundingMode.CEILING).toDouble()
//
//        //Total Price
//        val textBlockList: MutableList<Bundle> = java.util.ArrayList()
//        val block1 = Bundle()
//        block1.putString(PrinterData.TEXT, "Total Price")
//        textBlockList.add(block1)
//        val block2 = Bundle()
//        block2.putString(PrinterData.TEXT, roundedTotalP.toString())
//        textBlockList.add(block2)
//        val textBlockList2: MutableList<Bundle> = java.util.ArrayList()
//        block1.putInt(PrinterData.ALIGN_MODE, AlignMode.LEFT)
//        block2.putInt(PrinterData.ALIGN_MODE, AlignMode.RIGHT)
//        textBlockList2.add(block1)
//        textBlockList2.add(block2)
//        printer?.addMixStyleText(textBlockList2)
//
//        //Discount
//        val textBlockList11: MutableList<Bundle> = java.util.ArrayList()
//        val block11 = Bundle()
//        block11.putString(PrinterData.TEXT, "Cash Portion")
//        textBlockList11.add(block11)
//        val block22 = Bundle()
//        block22.putString(PrinterData.TEXT,  obj.getString("CashPortion"))
//        textBlockList11.add(block22)
//        val textBlockList22: MutableList<Bundle> = java.util.ArrayList()
//        block11.putInt(PrinterData.ALIGN_MODE, AlignMode.LEFT)
//        block22.putInt(PrinterData.ALIGN_MODE, AlignMode.RIGHT)
//        textBlockList22.add(block11)
//        textBlockList22.add(block22)
//
//        printer?.addMixStyleText(textBlockList22)
//
//
//
//        printer?.addQrCode(AlignMode.CENTER, 240, ECLevel.ECLEVEL_H, Configs.createMainURL(applicationContext) +"r/" + obj.getString("RefNumber"))
//
//        printer?.addText(AlignMode.CENTER, "Kutsaga")
//        printer?.addText(AlignMode.CENTER, "Email:sales@kutsaga.co.zw")
//        printer?.addText(AlignMode.CENTER, "Wa:+263714980980/+263718581399")
//        printer?.addText(AlignMode.CENTER, "Call:+26386888002604")
//        printer?.addText(AlignMode.CENTER, "www.kutsaga.co.zw")
//
//        printer?.feedLine(4)
//        printer?.cutPaper()
//
//        printer?.startPrint(object : OnPrintListener.Stub() {
//            @Throws(RemoteException::class)
//            override fun onFinish() {
//                Configs.logStaff("=> onFinish")
//            }
//
//            @Throws(RemoteException::class)
//            override fun onError(error: Int) {
////                Configs.logStaff("=> onError: ${getErrorDetail(error)}")
////                Configs.logStaff("=> onError: ${getErrorDetail(error)}")
//            }
//        })
//
//        Configs.logStaff("=> after printing am showing the dialog")
//        showAlertDialogOptionForAnotherReceipt(obj)
//    }
//
//    override fun onOptionsItemSelected(item: MenuItem): Boolean {
//        if (item.itemId != android.R.id.home) {
//            return super.onOptionsItemSelected(item)
//        }
//        startActivity(Intent(this, PosActivity::class.java))
//        finish()
//        return true
//    }
//
//    private fun createPaymentMethodObjString(onlineAmount: String, cashAmount: String, paymentMethod: String?): String {
//        // Split the payment method by '+' to check if it's a combined method
//        val methods = paymentMethod?.split('+') ?: emptyList()
//
//        // If there's only one method, return it with the corresponding amount
//        if (methods.size == 1) {
//            return "${methods[0]}=${if (methods[0] == "Cash Payment") cashAmount else onlineAmount}"
//        }
//
//        // Otherwise, construct the combined payment string
//        val combinedMethods = methods.joinToString(", ") { method ->
//            "$method=${if (method == "Cash Payment" || method == "Cash") cashAmount else BigDecimal(onlineAmount).subtract(BigDecimal(cashAmount)) }"
//        }
//        Configs.logStaff("chi string ichi $combinedMethods")
//        return combinedMethods
//    }
//
//    inner class PrintResultListener : OnPrintResultListener.Stub() {
//        override fun onComplete() {
//            Log.d("aecr", "Printed! Success")
//        }
//
//        override fun onError(p0: Int) {
//            Log.d("aecr", "PrintResultListener Error = ${p0}")
//        }
//    }
//
//
//    private fun showToast(context: Context, message: String) {
//        Toast.makeText(
//            context,
//            Html.fromHtml("<font color='#00cc00' ><b>$message</b></font>"),
//            Toast.LENGTH_LONG
//        ).show()
//    }
//
//
//
//
//}