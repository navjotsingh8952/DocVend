package com.projects.docvend.doctor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.projects.docvend.R;
import com.projects.docvend.common.Appointment;

import java.util.List;

public class DocAppointmentsAdapter extends RecyclerView.Adapter<DocAppointmentsAdapter.AppointmentViewHolder> {
    private final List<Appointment> appointments;

    private final OnAppointmentClickListener listener;

    public DocAppointmentsAdapter(List<Appointment> appointments, OnAppointmentClickListener listener) {
        this.appointments = appointments;
        this.listener = listener;
    }

    public interface OnAppointmentClickListener {
        void onAppointmentClick(Appointment appointment);
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.appointment_list_item, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointments.get(position);
        Context context = holder.itemView.getContext();
        holder.tvCreatedTime.setText(context.getString(R.string.created_at_s, appointment.getCreated_at()));

        holder.tvSymptoms.setText(context.getString(R.string.symptoms_s, appointment.getSymptoms()));

        holder.tvName.setText(appointment.getName());
        if (appointment.getDiagnosis() != null) {
            holder.tvDiagnosis.setVisibility(View.VISIBLE);
            holder.tvPrescription.setVisibility(View.VISIBLE);

            holder.statusDot.setBackgroundResource(R.drawable.green_dot);
            holder.tvDiagnosis.setText(context.getString(R.string.diagonosis_s, appointment.getDiagnosis()));
            holder.tvPrescription.setText(context.getString(R.string.symptoms_s, appointment.getPrescription()));
        } else {
            holder.tvDiagnosis.setVisibility(View.GONE);
            holder.tvPrescription.setVisibility(View.GONE);

            holder.statusDot.setBackgroundResource(R.drawable.red_dot);

        }
        holder.itemView.setOnClickListener(v -> listener.onAppointmentClick(appointment));


    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvCreatedTime, tvPrescription, tvDiagnosis, tvSymptoms, tvName;
        View statusDot;

        AppointmentViewHolder(View itemView) {
            super(itemView);
            tvCreatedTime = itemView.findViewById(R.id.tvCreatedTime);
            tvPrescription = itemView.findViewById(R.id.tvPrescription);
            tvDiagnosis = itemView.findViewById(R.id.tvDiagnosis);
            tvSymptoms = itemView.findViewById(R.id.tvSymptoms);
            tvName = itemView.findViewById(R.id.tvName);
            statusDot = itemView.findViewById(R.id.statusDot);
        }
    }
}
