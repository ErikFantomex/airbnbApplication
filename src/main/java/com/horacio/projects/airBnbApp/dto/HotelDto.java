package com.horacio.projects.airBnbApp.dto;

import com.horacio.projects.airBnbApp.entity.HotelContactInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HotelDto {
    private Long id;

    @NotBlank(message = "Hotel name is required")
    private String name;

    @NotBlank(message = "City is required")
    private String city;

    private String[] photos;
    private String[] amenities;

    @NotNull(message = "Contact info is required")
    private HotelContactInfo contactInfo;

    private Boolean active;
}
