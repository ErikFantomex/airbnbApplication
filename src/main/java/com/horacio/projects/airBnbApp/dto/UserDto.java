package com.horacio.projects.airBnbApp.dto;

import com.horacio.projects.airBnbApp.entity.enums.Gender;
import com.horacio.projects.airBnbApp.entity.enums.Role;
import java.time.LocalDate;
import java.util.Set;
import lombok.Data;

@Data
public class UserDto {
    private Long id;
    private String email;
    private String name;
    private LocalDate dateOfBirth;
    private Gender gender;
    private Set<Role> roles;
}
