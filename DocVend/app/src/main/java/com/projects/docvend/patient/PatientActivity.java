package com.projects.docvend.patient;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.projects.docvend.R;
import com.projects.docvend.common.Appointment;
import com.projects.docvend.common.Constants;
import com.projects.docvend.common.IotApiService;
import com.projects.docvend.common.RetrofitClient;
import com.projects.docvend.login.LoginActivity;
import com.projects.docvend.models.ApiResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientActivity extends AppCompatActivity {
    private final Context context = PatientActivity.this;
    private RecyclerView recyclerAppointments;
    private FloatingActionButton fabAddAppointment;
    private List<Appointment> appointmentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient);
        initializations();
        listeners();
    }

    private void listeners() {
        fabAddAppointment.setOnClickListener(view -> {
            AddAppointmentBottomSheet bottomSheet = new AddAppointmentBottomSheet(
                    symptoms -> {
                        submitAppointment(symptoms);
                    }
            );
            bottomSheet.show(getSupportFragmentManager(), "AddAppointmentBottomSheet");
        });
    }

    private void submitAppointment(String symptoms) {

        AppointmentRequest request = new AppointmentRequest(
                Constants.name,
                Constants.email,
                symptoms
        );

        // Make the API call
        IotApiService apiService = RetrofitClient.getIotApiService();
        Call<ApiResponse> call = apiService.submitAppointment(request);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getApplicationContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    getDataFromServer();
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

    private void initializations() {
        fabAddAppointment = findViewById(R.id.fabAddAppointment);
        recyclerAppointments = findViewById(R.id.recyclerAppointments);
        recyclerAppointments.setLayoutManager(new LinearLayoutManager(this));
        getDataFromServer();
    }


    private void getDataFromServer() {
        IotApiService iotApiService = RetrofitClient.getIotApiService();
        Call<List<Appointment>> call = iotApiService.getAppointments(Constants.email);

        call.enqueue(new Callback<List<Appointment>>() {
            @Override
            public void onResponse(Call<List<Appointment>> call, Response<List<Appointment>> response) {
                List<Appointment> appointments = response.body();
                if (appointments != null) {
                    if (appointmentList == null || appointmentList.isEmpty()) {
                        // Simulate fetching old appointments from API
                        appointmentList = appointments;
                        AppointmentsAdapter adapter = new AppointmentsAdapter(appointments);
                        recyclerAppointments.setAdapter(adapter);
                    } else {

                        appointmentList.clear();
                        appointmentList.addAll(appointments);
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

}