package com.horacio.projects.airBnbApp.config;

import com.horacio.projects.airBnbApp.entity.Hotel;
import com.horacio.projects.airBnbApp.entity.HotelContactInfo;
import com.horacio.projects.airBnbApp.entity.Room;
import com.horacio.projects.airBnbApp.entity.User;
import com.horacio.projects.airBnbApp.entity.enums.Gender;
import com.horacio.projects.airBnbApp.entity.enums.Role;
import com.horacio.projects.airBnbApp.repository.HotelRepository;
import com.horacio.projects.airBnbApp.repository.RoomRepository;
import com.horacio.projects.airBnbApp.repository.UserRepository;
import com.horacio.projects.airBnbApp.service.InventoryService;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryService inventoryService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        User host = userRepository.findByEmail("host@airbnb.com").orElseGet(() -> {
            User u = new User();
            u.setEmail("host@airbnb.com");
            u.setName("Carlos Host");
            u.setPassword(passwordEncoder.encode("Password123!"));
            u.setGender(Gender.MALE);
            u.setRoles(new HashSet<>(Set.of(Role.GUEST, Role.HOTEL_MANAGER)));
            return userRepository.save(u);
        });

        userRepository.findByEmail("guest@airbnb.com").orElseGet(() -> {
            User u = new User();
            u.setEmail("guest@airbnb.com");
            u.setName("Ana Viajera");
            u.setPassword(passwordEncoder.encode("Password123!"));
            u.setGender(Gender.FEMALE);
            u.setRoles(new HashSet<>(Set.of(Role.GUEST)));
            return userRepository.save(u);
        });

        if (hotelRepository.count() == 0) {
            seedHotel(
                    host,
                    "Resort Paraíso Caribe",
                    "Cancun",
                    "Blvd. Kukulcán Km 12.5, Zona Hotelera",
                    "+52 998 123 4567",
                    "reservas@paraisocaribe.mx",
                    "21.1234,-86.7567",
                    new String[]{
                        "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1582719508461-905c673771fd?auto=format&fit=crop&w=900&q=80"
                    },
                    new String[]{"Alberca Infinita", "Playa Privada", "WiFi", "Spa", "Desayuno Incluido"},
                    List.of(
                            buildRoom("Suite Frente al Mar", BigDecimal.valueOf(240), 5, 2,
                                    new String[]{"https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=800&q=80"},
                                    new String[]{"Balcón", "Aire Acondicionado", "King Size", "Minibar"}),
                            buildRoom("Villa Familiar", BigDecimal.valueOf(390), 3, 5,
                                    new String[]{"https://images.unsplash.com/photo-1611892440504-42a792e24d32?auto=format&fit=crop&w=800&q=80"},
                                    new String[]{"2 Recámaras", "Cocina", "Terraza", "WiFi"})
                    )
            );

            seedHotel(
                    host,
                    "Boutique Roma Norte",
                    "CDMX",
                    "Colima 210, Roma Norte, Cuauhtémoc",
                    "+52 55 9876 5432",
                    "hola@boutiqueroma.mx",
                    "19.4195,-99.1620",
                    new String[]{
                        "https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=900&q=80"
                    },
                    new String[]{"Rooftop", "WiFi Alta Velocidad", "Cafetería", "Pet Friendly"},
                    List.of(
                            buildRoom("Loft Urbano", BigDecimal.valueOf(145), 6, 2,
                                    new String[]{"https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=800&q=80"},
                                    new String[]{"Escritorio", "Smart TV", "Cafetera", "WiFi"}),
                            buildRoom("Suite Terraza", BigDecimal.valueOf(210), 3, 3,
                                    new String[]{"https://images.unsplash.com/photo-1598928506311-c55ded91a20c?auto=format&fit=crop&w=800&q=80"},
                                    new String[]{"Terraza Privada", "Aire Acondicionado", "Queen Size"})
                    )
            );

            seedHotel(
                    host,
                    "Casa Americana Heritage",
                    "Guadalajara",
                    "Av. Vallarta 1480, Col. Americana",
                    "+52 33 3456 7890",
                    "contacto@casaheritage.mx",
                    "20.6736,-103.3680",
                    new String[]{
                        "https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1564501049412-61c2a3083791?auto=format&fit=crop&w=900&q=80"
                    },
                    new String[]{"Jardín Central", "Estacionamiento", "WiFi", "Gimnasio"},
                    List.of(
                            buildRoom("Habitación Colonial", BigDecimal.valueOf(115), 8, 2,
                                    new String[]{"https://images.unsplash.com/photo-1578683010236-d716f9a3f461?auto=format&fit=crop&w=800&q=80"},
                                    new String[]{"Techo Alto", "WiFi", "Aire Acondicionado"})
                    )
            );

            log.info("Demo users and sample hotels initialized successfully.");
        }
    }

    private void seedHotel(
            User owner,
            String name,
            String city,
            String address,
            String phone,
            String email,
            String location,
            String[] photos,
            String[] amenities,
            List<Room> rooms) {
        HotelContactInfo contactInfo = new HotelContactInfo();
        contactInfo.setAddress(address);
        contactInfo.setPhoneNumber(phone);
        contactInfo.setEmail(email);
        contactInfo.setLocation(location);

        Hotel hotel = new Hotel();
        hotel.setName(name);
        hotel.setCity(city);
        hotel.setContactInfo(contactInfo);
        hotel.setPhotos(photos);
        hotel.setAmenities(amenities);
        hotel.setOwner(owner);
        hotel.setActive(true);
        hotel = hotelRepository.save(hotel);

        for (Room room : rooms) {
            room.setHotel(hotel);
            Room savedRoom = roomRepository.save(room);
            inventoryService.initializeRoomForAYear(savedRoom);
        }
    }

    private Room buildRoom(
            String type,
            BigDecimal basePrice,
            int totalCount,
            int capacity,
            String[] photos,
            String[] amenities) {
        Room room = new Room();
        room.setType(type);
        room.setBasePrice(basePrice);
        room.setTotalCount(totalCount);
        room.setCapacity(capacity);
        room.setPhotos(photos);
        room.setAmenities(amenities);
        return room;
    }
}
