

package com.horacio.projects.airBnbApp.entity;


import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
/**
 *
 * @author Horac
 */
@Getter
@Setter
@Embeddable

public class HotelContactInfo {
    
    private String address;
    private String phoneNumber;
    private String email;
    private String location;

}
