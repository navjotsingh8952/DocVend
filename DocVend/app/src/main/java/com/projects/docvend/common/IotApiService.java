package com.projects.docvend.common;


import com.projects.docvend.doctor.AppointmentUpdateRequest;
import com.projects.docvend.models.ApiResponse;
import com.projects.docvend.models.DataModifiedModel;
import com.projects.docvend.models.ResponseModel;
import com.projects.docvend.patient.AppointmentRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface IotApiService {

    @GET("/api/get_values.php")
    Call<Integer> get_field(@Query("id") int id, @Query("field") int field);

    @GET("/api/get_values.php")
    Call<DataModifiedModel> get_fields(@Query("id") int id, @Query("os") String os);

    @GET("/api/set.php")
    Call<ResponseModel> set_fields(@Query("id") int id,
                                   @Query("field") int field,
                                   @Query("value") String value);


    @GET("/doc-vend/appointments.php")
    Call<List<Appointment>> getAppointments(@Query("email") String email);
    @GET("/doc-vend/appointments.php")
    Call<List<Appointment>> getAllAppointments();

    @POST("doc-vend/appointments.php")
    Call<ApiResponse> submitAppointment(@Body AppointmentRequest request);

    @PUT("doc-vend/updateAppointment.php")
    Call<ApiResponse> updateAppointment(@Body AppointmentUpdateRequest request);
}