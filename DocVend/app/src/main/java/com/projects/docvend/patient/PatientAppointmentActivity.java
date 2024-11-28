package com.projects.docvend.patient;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.projects.docvend.R;


public class PatientAppointmentActivity extends AppCompatActivity {
    private EditText editSymptoms;
    private Button btnSubmitAppointment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_appointment);

        editSymptoms = findViewById(R.id.editSymptoms);
        btnSubmitAppointment = findViewById(R.id.btnSubmitAppointment);

        btnSubmitAppointment.setOnClickListener(view -> submitAppointment());
    }

    private void submitAppointment() {
        String symptoms = editSymptoms.getText().toString();

        if (symptoms.isEmpty()) {
            editSymptoms.setError("Please describe your symptoms");
        }

    }
}
