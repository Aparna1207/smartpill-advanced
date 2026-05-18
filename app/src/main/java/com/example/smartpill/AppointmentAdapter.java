package com.example.smartpill;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AppointmentAdapter
        extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {

    List<Appointment> list;

    public AppointmentAdapter(List<Appointment> list) {
        this.list = list;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvTime, tvDateCircle;

        public ViewHolder(View view) {
            super(view);

            tvTitle = view.findViewById(R.id.tvTitle);
            tvTime = view.findViewById(R.id.tvTime);
            tvDateCircle = view.findViewById(R.id.tvDateCircle);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        Appointment a = list.get(position);

        holder.tvTitle.setText(a.title);
        holder.tvTime.setText(a.status);

        // Show only day number inside circle
        holder.tvDateCircle.setText(
                a.date.substring(8)
        );
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}