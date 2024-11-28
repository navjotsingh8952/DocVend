package com.projects.docvend.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Appointment {
    String id;
    String name;
    String email;
    String symptoms;
    String diagnosis;
    String prescription;
    String created_at;
}
