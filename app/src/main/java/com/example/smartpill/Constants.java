package com.example.smartpill;
public class Constants {
    // Change to your PC IP
    public static final String BASE_URL_REAL_DEVICE = "http://192.168.16.15:3000";
    // Emulator special IP
    public static final String BASE_URL_EMULATOR = "http://10.0.2.2:3000";
    // Use this depending on running device
    public static String getBaseUrl(boolean isEmulator){
        return isEmulator ? BASE_URL_EMULATOR : BASE_URL_REAL_DEVICE;
    }
}
