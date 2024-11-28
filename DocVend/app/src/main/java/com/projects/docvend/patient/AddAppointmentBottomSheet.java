package com.projects.docvend.patient;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.projects.docvend.R;

public class AddAppointmentBottomSheet extends BottomSheetDialogFragment {

    private final AppointmentSubmitListener listener;

    // Listener to handle submission of appointment data
    public interface AppointmentSubmitListener {
        void onAppointmentSubmit(String symptoms);
    }

    public AddAppointmentBottomSheet(AppointmentSubmitListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_add_appointment, container, false);

        EditText etSymptoms = view.findViewById(R.id.etSymptoms);
        Button btnSubmit = view.findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            String symptoms = etSymptoms.getText().toString().trim();

            if (symptoms.isEmpty()) {
                Toast.makeText(getContext(), "Please enter symptoms", Toast.LENGTH_SHORT).show();
            } else {
                listener.onAppointmentSubmit(symptoms);
                dismiss(); // Close the bottom sheet after submission
            }
        });

        return view;
    }
}
