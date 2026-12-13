package com.horacio.projects.airBnbApp.dto;

import com.horacio.projects.airBnbApp.entity.enums.Gender;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;
import lombok.Data;

@Data
public class ProfileUpdateRequestDto {
    private String name;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private Gender gender;
}
