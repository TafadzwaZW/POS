package com.aa.pos.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Bundle;
import android.os.DeadObjectException;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.usdk.apiservice.aidl.DeviceServiceData;
import com.usdk.apiservice.aidl.ModuleName;
import com.usdk.apiservice.aidl.UDeviceService;
import com.usdk.apiservice.aidl.algorithm.UAlgorithm;
import com.usdk.apiservice.aidl.beeper.UBeeper;
import com.usdk.apiservice.aidl.cashbox.UCashBox;
import com.usdk.apiservice.aidl.decodeengine.UDecodeEngine;
import com.usdk.apiservice.aidl.device.UDeviceManager;
import com.usdk.apiservice.aidl.deviceadmin.UDeviceAdmin;
import com.usdk.apiservice.aidl.digled.UDigled;
import com.usdk.apiservice.aidl.dock.DockName;
import com.usdk.apiservice.aidl.dock.UBTDock;
import com.usdk.apiservice.aidl.dock.UWifiDock;
import com.usdk.apiservice.aidl.dock.ethernet.UDockEthernet;
import com.usdk.apiservice.aidl.dock.serialport.UDockPort;
import com.usdk.apiservice.aidl.emv.UEMV;
import com.usdk.apiservice.aidl.ethernet.UEthernet;
import com.usdk.apiservice.aidl.exscanner.UExScanner;
import com.usdk.apiservice.aidl.felicareader.UFelicaReader;
import com.usdk.apiservice.aidl.fiscal.UFiscal;
import com.usdk.apiservice.aidl.icreader.DriverID;
import com.usdk.apiservice.aidl.icreader.UAT1604Reader;
import com.usdk.apiservice.aidl.icreader.UAT1608Reader;
import com.usdk.apiservice.aidl.icreader.UAT24CxxReader;
import com.usdk.apiservice.aidl.icreader.UICCpuReader;
import com.usdk.apiservice.aidl.icreader.UPSamReader;
import com.usdk.apiservice.aidl.icreader.USIM4428Reader;
import com.usdk.apiservice.aidl.icreader.USIM4442Reader;
import com.usdk.apiservice.aidl.innerscanner.UInnerScanner;
import com.usdk.apiservice.aidl.led.ULed;
import com.usdk.apiservice.aidl.lki.ULKITool;
import com.usdk.apiservice.aidl.magreader.UMagReader;
import com.usdk.apiservice.aidl.magreader.industry.UIndustryMagReader;
import com.usdk.apiservice.aidl.mifare.MifareManagerType;
import com.usdk.apiservice.aidl.mifare.UDesFireManager;
import com.usdk.apiservice.aidl.mifare.UMifareKeyManager;
import com.usdk.apiservice.aidl.networkmanager.UNetWorkManager;
import com.usdk.apiservice.aidl.onguard.UOnGuard;
import com.usdk.apiservice.aidl.paramfile.UParamFile;
import com.usdk.apiservice.aidl.pinpad.DeviceName;
import com.usdk.apiservice.aidl.pinpad.KAPId;
import com.usdk.apiservice.aidl.pinpad.UPinpad;
import com.usdk.apiservice.aidl.printer.UPrinter;
import com.usdk.apiservice.aidl.resetfactory.UResetFactory;
import com.usdk.apiservice.aidl.rfreader.URFReader;
import com.usdk.apiservice.aidl.scanner.UScanner;
import com.usdk.apiservice.aidl.serialport.USerialPort;
import com.usdk.apiservice.aidl.signpanel.USignPanel;
import com.usdk.apiservice.aidl.system.USystem;
import com.usdk.apiservice.aidl.system.application.UApplication;
import com.usdk.apiservice.aidl.system.input.UInputManager;
import com.usdk.apiservice.aidl.system.keyboard.UKeyboard;
import com.usdk.apiservice.aidl.system.location.ULocation;
import com.usdk.apiservice.aidl.system.nfc.UNfc;
import com.usdk.apiservice.aidl.system.process.UProcess;
import com.usdk.apiservice.aidl.system.security.UKeyChain;
import com.usdk.apiservice.aidl.system.setting.USetting;
import com.usdk.apiservice.aidl.system.statusbar.UStatusBar;
import com.usdk.apiservice.aidl.system.storage.UStorage;
import com.usdk.apiservice.aidl.system.systemproperty.USystemProperty;
import com.usdk.apiservice.aidl.system.telephony.UTelephony;
import com.usdk.apiservice.aidl.system.usb.UUsb;
import com.usdk.apiservice.aidl.systemstatistics.USystemStatistics;
import com.usdk.apiservice.aidl.tms.UTMS;
import com.usdk.apiservice.aidl.update.UUpdate;
import com.usdk.apiservice.aidl.usbdevice.UUsbDevice;
import com.usdk.apiservice.aidl.vectorprinter.UVectorPrinter;

/**
 * The class of device service auxiliary,
 * implements the connection with the equipment service
 * and provides the interface for accessing each device.
 *
 */
public final class IngHelper implements ServiceConnection {
    private static final String TAG = "DeviceHelper";
    // The maximum number of rebinds
    private static final int MAX_RETRY_COUNT = 3;
    // Rebinding interval time
    private static final long RETRY_INTERVALS = 3000;

    private static IngHelper me = new IngHelper();

    private Context context;
    private ServiceReadyListener serviceListener;

    private int retry = 0;
    private volatile boolean isBinded = false;
    private UDeviceService deviceService;

    public static IngHelper me() {
        return me;
    }

    public void init(Context context) {
        this.context = context;
    }

    public void setServiceListener(ServiceReadyListener listener) {
        serviceListener = listener;
        if (isBinded) {
            notifyReady();
        }
    }

    public void bindService() {
        if (isBinded) {
            return;
        }

        Intent service = new Intent("com.usdk.apiservice");
        service.setPackage("com.usdk.apiservice");
        boolean bindSucc = context.bindService(service, me, Context.BIND_AUTO_CREATE);

        // If the binding fails, it is rebinded
        if (!bindSucc && retry++ < MAX_RETRY_COUNT) {
            Log.e(TAG, "=> bind fail, rebind (" + retry +")");
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    bindService();
                }
            }, RETRY_INTERVALS);
        }
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        Log.d(TAG, "=> onServiceConnected");

        retry = 0;
        isBinded = true;

        deviceService = UDeviceService.Stub.asInterface(service);
        debugLog(true);

        notifyReady();
    }

    private void notifyReady() {
        if (serviceListener != null) {
            try {
                serviceListener.onReady(deviceService.getVersion());
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        Log.e(TAG, "=> onServiceDisconnected");

        deviceService = null;
        isBinded = false;
//        DeviceServiceLimited.unbind(context);
        bindService();
    }

    public void unbindService() {
        if (isBinded) {
            Log.e(TAG, "=> unbindService");
            context.unbindService(this);
//            DeviceServiceLimited.unbind(context);
            isBinded = false;
        }
    }

    public void register(boolean useEpayModule) throws IllegalStateException {
        try {
            Bundle param = new Bundle();
            param.putBoolean(DeviceServiceData.USE_EPAY_MODULE, useEpayModule);
            deviceService.register(param, new Binder());
        } catch (RemoteException | SecurityException e) {
            e.printStackTrace();
            throw new IllegalStateException(e.getMessage());
        }
    }

    public void unregister() throws IllegalStateException {
        try {
            deviceService.unregister(null);
        } catch (RemoteException e) {
            e.printStackTrace();
            throw new IllegalStateException(e.getMessage());
        }
    }

    public void debugLog(boolean open) {
        try {
            Bundle logOption = new Bundle();
            logOption.putBoolean(DeviceServiceData.COMMON_LOG, open);
            logOption.putBoolean(DeviceServiceData.MASTERCONTROL_LOG, open);
            deviceService.debugLog(logOption);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public UBeeper getBeeper() throws IllegalStateException {
        IBinder iBinder = new IBinderCreator(){
            @Override
            IBinder create() throws RemoteException {
                return deviceService.getBeeper();
            }
        }.start();
        return UBeeper.Stub.asInterface(iBinder);
    }

    public UPinpad getPinpad(final KAPId kapId, final int keySystem, final String deviceName) throws IllegalStateException {
        IBinder iBinder = new IBinderCreator(){
            @Override
            IBinder create() throws RemoteException {
                return deviceService.getPinpad(kapId, keySystem, deviceName);
            }
        }.start();
        return UPinpad.Stub.asInterface(iBinder);
    }

    public UPrinter getPrinter() throws IllegalStateException {
        IBinder iBinder = new IBinderCreator(){
            @Override
            IBinder create() throws RemoteException {
                return deviceService.getPrinter();
            }
        }.start();
        return UPrinter.Stub.asInterface(iBinder);
    }

    public UParamFile getParamFile(final String moduleName, final String fileName) throws IllegalStateException {
        IBinder binder = new IBinderCreator() {
            @Override
            IBinder create() throws RemoteException, SecurityException {
                return deviceService.getParamFile(moduleName, fileName);
            }
        }.start();
        return UParamFile.Stub.asInterface(binder);
    }

    public USystem getSystem() throws IllegalStateException {
        IBinder iBinder = new IBinderCreator(){
            @Override
            IBinder create() throws RemoteException {
                return deviceService.getSystem();
            }
        }.start();
        return USystem.Stub.asInterface(iBinder);
    }

    public UApplication getApplication() throws IllegalStateException {
        IBinder iBinder = new IBinderCreator(){
            @Override
            IBinder create() throws RemoteException {
                return getSystem().getApplication();
            }
        }.start();
        return UApplication.Stub.asInterface(iBinder);
    }

    abstract class IBinderCreator {
        IBinder start() throws IllegalStateException {
            if (deviceService == null) {
                bindService();
                throw new IllegalStateException("Servic unbound,please retry latter!");
            }
            try {
                return create();

            } catch (DeadObjectException e) {
                deviceService = null;
                throw new IllegalStateException("Service process has stopped,please retry latter!");

            } catch (RemoteException | SecurityException e) {
                throw new IllegalStateException(e.getMessage(), e);
            }
        }

        abstract IBinder create() throws RemoteException;
    }

    public interface ServiceReadyListener {
        void onReady(String version) throws RemoteException;
    }

}
