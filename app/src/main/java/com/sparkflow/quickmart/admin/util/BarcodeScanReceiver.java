package com.sparkflow.quickmart.admin.util;

public interface BarcodeScanReceiver {
    void onBarcodeScanned(String barcode);
}
