package com.horacio.projects.airBnbApp.dto;

import com.horacio.projects.airBnbApp.entity.Hotel;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelPriceDto {
    private HotelDto hotel;
    private BigDecimal price;

    public HotelPriceDto(Hotel hotel, Double price) {
        this.hotel = new HotelDto();
        this.hotel.setId(hotel.getId());
        this.hotel.setName(hotel.getName());
        this.hotel.setCity(hotel.getCity());
        this.hotel.setPhotos(hotel.getPhotos());
        this.hotel.setAmenities(hotel.getAmenities());
        this.hotel.setContactInfo(hotel.getContactInfo());
        this.hotel.setActive(hotel.getActive());
        this.price = price != null ? BigDecimal.valueOf(price) : BigDecimal.ZERO;
    }

    public HotelPriceDto(Hotel hotel, BigDecimal price) {
        this.hotel = new HotelDto();
        this.hotel.setId(hotel.getId());
        this.hotel.setName(hotel.getName());
        this.hotel.setCity(hotel.getCity());
        this.hotel.setPhotos(hotel.getPhotos());
        this.hotel.setAmenities(hotel.getAmenities());
        this.hotel.setContactInfo(hotel.getContactInfo());
        this.hotel.setActive(hotel.getActive());
        this.price = price != null ? price : BigDecimal.ZERO;
    }
}
