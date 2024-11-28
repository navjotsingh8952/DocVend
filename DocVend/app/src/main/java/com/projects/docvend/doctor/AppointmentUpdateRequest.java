package com.projects.docvend.doctor;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class AppointmentUpdateRequest {
    private String id;
    private String symptoms;
    private String diagnosis;
    private String prescription;
}
