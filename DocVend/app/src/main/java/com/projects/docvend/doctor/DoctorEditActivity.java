package com.projects.docvend.doctor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.projects.docvend.R;
import com.projects.docvend.common.IotApiService;
import com.projects.docvend.common.RetrofitClient;
import com.projects.docvend.models.ApiResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DoctorEditActivity extends AppCompatActivity {
    private TextView tvName, tvEmail, btnDispense;

    private EditText etSymptoms, etDiagnosis, etPrescription;
    private Button btnSave;
    String id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_edit);

        tvName = findViewById(R.id.tvName);
        etSymptoms = findViewById(R.id.etSymptoms);
        etDiagnosis = findViewById(R.id.etDiagnosis);
        etPrescription = findViewById(R.id.etPrescription);
        tvEmail = findViewById(R.id.tvEmail);
        btnSave = findViewById(R.id.btnSave);

        // Get intent data
        Intent intent = getIntent();
        id = intent.getStringExtra("id");
        String name = intent.getStringExtra("name");
        String email = intent.getStringExtra("email");
        tvName.setText(name);
        tvEmail.setText(email);
        etSymptoms.setText(intent.getStringExtra("symptoms"));
        etDiagnosis.setText(intent.getStringExtra("diagnosis"));
        etPrescription.setText(intent.getStringExtra("prescription"));

        btnSave.setOnClickListener(v -> {
            submitAppointment();
        });


    }

    private void submitAppointment() {

        String updatedSymptoms = etSymptoms.getText().toString();
        String updatedDiagnosis = etDiagnosis.getText().toString();
        String updatedPrescription = etPrescription.getText().toString();
        AppointmentUpdateRequest request = new AppointmentUpdateRequest(
                id,
                updatedSymptoms,
                updatedDiagnosis,
                updatedPrescription
        );

        // Make the API call
        IotApiService apiService = RetrofitClient.getIotApiService();
        Call<ApiResponse> call = apiService.updateAppointment(request);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getApplicationContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getApplicationContext(), "Failed to submit appointment", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}