package com.example.smartpill;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import java.util.ArrayList;

public class ReportActivity extends AppCompatActivity {

    BarChart chart;
    RadioGroup radio;
    TextView score;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        chart = findViewById(R.id.barChart);
        radio = findViewById(R.id.radioGroup);
        score = findViewById(R.id.adherenceScore);

        loadChart("daily"); // default load

        radio.setOnCheckedChangeListener((group, id) -> {
            if (id == R.id.daily)
                loadChart("daily");
            else if (id == R.id.weekly)
                loadChart("weekly");
            else
                loadChart("monthly");
        });
    }

    @SuppressLint("SetTextI18n")
    private void loadChart(String type) {

        // ⚠️ Replace these arrays with your API response later
        int[] taken = {};
        int[] missed = {};
        int[] appt = {};

        int length = taken.length;

        // If no data, create default 7-day chart for daily report
        if (type.equals("daily")) {
            length = 7;
            taken = new int[length];
            missed = new int[length];
            appt = new int[length];
        }

        ArrayList<BarEntry> takenEntries = new ArrayList<>();
        ArrayList<BarEntry> missedEntries = new ArrayList<>();
        ArrayList<BarEntry> apptEntries = new ArrayList<>();

        int totalTaken = 0;
        int totalMissed = 0;

        for (int i = 0; i < length; i++) {
            int t = taken[i];
            int m = missed[i];
            int a = appt[i];

            takenEntries.add(new BarEntry(i, t));
            missedEntries.add(new BarEntry(i, m));
            apptEntries.add(new BarEntry(i, a));

            totalTaken += t;
            totalMissed += m;
        }

        // adherence calculation
        int adherence = (totalTaken + totalMissed == 0) ? 0
                : (int) ((totalTaken * 100.0) / (totalTaken + totalMissed));
        score.setText("Adherence: " + adherence + "%");

        // datasets
        BarDataSet takenSet = new BarDataSet(takenEntries, "Taken");
        BarDataSet missedSet = new BarDataSet(missedEntries, "Missed");
        BarDataSet apptSet = new BarDataSet(apptEntries, "Appointments");

        takenSet.setColor(getResources().getColor(R.color.green));
        missedSet.setColor(getResources().getColor(R.color.red));
        apptSet.setColor(getResources().getColor(R.color.blue));

        // combine datasets
        BarData data = new BarData(takenSet, missedSet, apptSet);
        data.setBarWidth(0.2f);

        chart.setData(data);
        chart.getDescription().setEnabled(false);

        // X axis
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);

        // Correct ValueFormatter for X-axis labels
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int day = (int) value + 1;
                return "Day " + day;
            }
        });

        // group bars
        chart.groupBars(0f, 0.3f, 0.05f);

        chart.animateY(1000);
        chart.invalidate();
    }
}