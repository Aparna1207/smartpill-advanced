package com.example.smartpill;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class TakenReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        String medicineName = intent.getStringExtra("medicine");

        Toast.makeText(context,
                medicineName + " Taken Successfully",
                Toast.LENGTH_SHORT).show();
    }
}