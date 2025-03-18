package com.aa.pos

import android.app.Application
import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import com.ingenico.android.device.printer.api.Printer

class App : Application() {
    var printer: com.ingenico.android.device.printer.api.Printer? = null
    private val printerConnection = PrinterServiceConnection()

    override fun onCreate() {
        super.onCreate()

    }

    inner class PrinterServiceConnection : ServiceConnection {
        override fun onServiceDisconnected(name: ComponentName?) {
            printer = null
            Log.d("aecr: ", "PrinterServiceConnection onServiceDisconnected() <<<<<")

        }

        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            printer = com.ingenico.android.device.printer.api.Printer.Stub.asInterface(service)

            Log.d("aecr: ", "PrinterServiceConnection onServiceConnected() >>>>>")

            val status = printer?.status
            Log.d("aecr: ", "printer status = $status?")
        }
    }

}