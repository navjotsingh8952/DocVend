package com.projects.docvend.doctor;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.projects.docvend.R;
import com.projects.docvend.common.Appointment;
import com.projects.docvend.common.Constants;
import com.projects.docvend.common.IotApiService;
import com.projects.docvend.common.RetrofitClient;
import com.projects.docvend.login.LoginActivity;
import com.projects.docvend.models.ResponseModel;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DoctorActivity extends AppCompatActivity {
    private final Context context = DoctorActivity.this;
    private RecyclerView recyclerAppointments;

    private ProgressDialog progressDialog;
    private boolean isApiCallRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor);
        initializations();
    }

    private void initializations() {
        recyclerAppointments = findViewById(R.id.recyclerAppointments);
        recyclerAppointments.setLayoutManager(new LinearLayoutManager(this));

        getDataFromServer();
        findViewById(R.id.cvDispenseMedicine).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showPrescriptionDialog();
            }
        });
    }


    private void getDataFromServer() {
        IotApiService iotApiService = RetrofitClient.getIotApiService();
        Call<List<Appointment>> call = iotApiService.getAllAppointments();

        call.enqueue(new Callback<List<Appointment>>() {
            @Override
            public void onResponse(Call<List<Appointment>> call, Response<List<Appointment>> response) {
                List<Appointment> appointments = response.body();
                DocAppointmentsAdapter adapter = (DocAppointmentsAdapter) recyclerAppointments.getAdapter();
                if (appointments != null) {
                    if (Constants.appointmentList == null || Constants.appointmentList.isEmpty()) {
                        // Simulate fetching old appointments from API
                        Constants.appointmentList = appointments;
                        adapter = new DocAppointmentsAdapter(appointments, appointment -> {
                            Intent intent = new Intent(context, DoctorEditActivity.class);
                            intent.putExtra("symptoms", appointment.getSymptoms());
                            intent.putExtra("diagnosis", appointment.getDiagnosis());
                            intent.putExtra("prescription", appointment.getPrescription());
                            intent.putExtra("email", appointment.getEmail());
                            intent.putExtra("name", appointment.getName());
                            intent.putExtra("id", appointment.getId());
                            startActivity(intent);
                        });
                        recyclerAppointments.setAdapter(adapter);
                    } else if (adapter == null) {
                        adapter = new DocAppointmentsAdapter(appointments, appointment -> {
                            Intent intent = new Intent(context, DoctorEditActivity.class);
                            intent.putExtra("symptoms", appointment.getSymptoms());
                            intent.putExtra("diagnosis", appointment.getDiagnosis());
                            intent.putExtra("prescription", appointment.getPrescription());
                            intent.putExtra("email", appointment.getEmail());
                            intent.putExtra("name", appointment.getName());
                            intent.putExtra("id", appointment.getId());
                            startActivity(intent);
                        });
                        recyclerAppointments.setAdapter(adapter);
                    } else {

                        Constants.appointmentList.clear();
                        Constants.appointmentList.addAll(appointments);
                        recyclerAppointments.getAdapter().notifyDataSetChanged();
                    }

                }
            }

            @Override
            public void onFailure(Call<List<Appointment>> call, Throwable t) {

            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.actionLogout) {
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("email", null);
            editor.putString("userType", null);
            editor.putBoolean("isLoggedIn", false);
            editor.apply();

            Intent intent = new Intent(context, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    private void showPrescriptionDialog() {
        // Inflate the custom layout
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_prescription_picker, null);

        // Initialize Spinner
        Spinner spinnerPrescriptions = dialogView.findViewById(R.id.spinnerDialogPrescriptions);
        String[] prescriptions = {"Paracetamol", "Ibuprofen", "Antibiotics", "Vitamin C"};

        // Set Spinner adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, prescriptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPrescriptions.setAdapter(adapter);

        // Show dialog
        new AlertDialog.Builder(this)
                .setTitle("Select a Prescription")
                .setView(dialogView)
                .setPositiveButton("OK", (dialog, which) -> {
                    String selectedPrescription = spinnerPrescriptions.getSelectedItem().toString();
                    Toast.makeText(this, "Selected: " + selectedPrescription, Toast.LENGTH_SHORT).show();

                    // Show progress dialog
                    showProgressDialog(spinnerPrescriptions.getSelectedItemId(), selectedPrescription);
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showProgressDialog(long index, String prescription) {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Processing your request...");
        progressDialog.setCancelable(false);
        progressDialog.setButton(ProgressDialog.BUTTON_NEGATIVE, "Cancel", (dialog, which) -> cancelApiCall());

        progressDialog.show();
        dispenseMedicine((int) index, prescription);
    }

    private void dispenseMedicine(int index, String prescription) {

        IotApiService apiService = RetrofitClient.getIotApiService();
        Call<ResponseModel> call = apiService.set_fields(35, index + 1, "1");
        call.enqueue(new Callback<ResponseModel>() {
            @Override
            public void onResponse(Call<ResponseModel> call, Response<ResponseModel> response) {
                progressDialog.dismiss();
                isApiCallRunning = false;
                Toast.makeText(context, "Request completed: " + prescription, Toast.LENGTH_SHORT).show();

            }

            @Override
            public void onFailure(Call<ResponseModel> call, Throwable t) {

            }
        });

    }

    private void cancelApiCall() {
        if (isApiCallRunning) {
            progressDialog.dismiss();
            Toast.makeText(this, "Request cancelled.", Toast.LENGTH_SHORT).show();
            isApiCallRunning = false;
        }
    }

}