package com.example.smartpill;
import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class MissedDoseReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        String medicineName = intent.getStringExtra("medicine");

        // 🔥 Multiple caretaker numbers (semicolon separated)
        String caretakerNumbers =
                "9842509337;7339431162";

        FusedLocationProviderClient fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(context);

        if (ActivityCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(context,
                    "Location permission not granted",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    String message;

                    if (location != null) {

                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        message =
                                "🚨 Missed Medicine Alert!\n\n" +
                                        "Medicine: " + medicineName + "\n\n" +
                                        "Location:\n" +
                                        "https://maps.google.com/?q="
                                        + latitude + "," + longitude;

                    } else {

                        message =
                                "🚨 Missed Medicine Alert!\n\n" +
                                        "Medicine: " + medicineName +
                                        "\n\n(Location unavailable)";
                    }

                    // 🔥 Open default SMS app
                    Intent smsIntent = new Intent(Intent.ACTION_VIEW);
                    smsIntent.setData(
                            Uri.parse("sms:" + caretakerNumbers));

                    smsIntent.putExtra("sms_body", message);
                    smsIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                    context.startActivity(smsIntent);
                });
    }
}