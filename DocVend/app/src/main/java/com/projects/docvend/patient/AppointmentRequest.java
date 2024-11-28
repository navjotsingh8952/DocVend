package com.projects.docvend.patient;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AppointmentRequest {
    private String name;
    private String email;
    private String symptoms;

}
