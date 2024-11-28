package com.projects.docvend.patient;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.projects.docvend.common.Appointment;

import java.util.List;

public class AppointmentsAdapter extends RecyclerView.Adapter<AppointmentsAdapter.AppointmentViewHolder> {
    private final List<Appointment> appointments;

    public AppointmentsAdapter(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointments.get(position);
        holder.txtTitle.setText(appointment.getSymptoms());
        if (appointment.getDiagnosis() == null) {
            holder.txtDetails.setVisibility(View.GONE);
        } else {
            holder.txtDetails.setVisibility(View.VISIBLE);
        }
        holder.txtDetails.setText("Diagnosis: " + appointment.getDiagnosis() + "\nPrescription: " + appointment.getPrescription() + "\nCreated at: " + appointment.getCreated_at());
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDetails;

        AppointmentViewHolder(View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(android.R.id.text1);
            txtDetails = itemView.findViewById(android.R.id.text2);
        }
    }
}
