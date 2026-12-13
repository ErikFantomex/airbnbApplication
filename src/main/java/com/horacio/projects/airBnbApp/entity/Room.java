package com.horacio.projects.airBnbApp.entity;


import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Getter
@Setter

public class Room {
    
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne
        @JoinColumn(name = "hotel_id",nullable = false)
        private Hotel hotel;

        @Column(nullable=false)   
        private String type;

        @Column(nullable = false , precision = 10, scale=2)
        private BigDecimal basePrice;

        private String[] photos;

        private String[] amenities;
        
        @Column(nullable=false)   
        private Integer totalCount;
        
        @Column(nullable=false)   
        private Integer capacity;


        @CreationTimestamp
        @Column(updatable  = false)
        private LocalDate createdAt;

        @UpdateTimestamp
        private LocalDateTime updatedAt;

    
    
    

}
