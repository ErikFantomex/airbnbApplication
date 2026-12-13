package com.horacio.projects.airBnbApp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.horacio.projects.airBnbApp.dto.BookingRequest;
import com.horacio.projects.airBnbApp.dto.GuestDto;
import com.horacio.projects.airBnbApp.dto.HotelDto;
import com.horacio.projects.airBnbApp.dto.LoginDto;
import com.horacio.projects.airBnbApp.dto.RefreshTokenRequestDto;
import com.horacio.projects.airBnbApp.dto.RoomDto;
import com.horacio.projects.airBnbApp.dto.SignUpRequestDto;
import com.horacio.projects.airBnbApp.entity.HotelContactInfo;
import com.horacio.projects.airBnbApp.entity.enums.Gender;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AirBnbEndToEndIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullAirBnbFlowWorksEndToEnd() throws Exception {
        // 1. Validation error check on invalid signup
        SignUpRequestDto invalidSignup = new SignUpRequestDto();
        invalidSignup.setEmail("not-an-email");
        invalidSignup.setPassword("123");
        invalidSignup.setName("");
        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidSignup)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.status").value("BAD_REQUEST"));

        // 2. Signup & Login
        SignUpRequestDto signUp = new SignUpRequestDto();
        signUp.setEmail("host@example.com");
        signUp.setPassword("secret123");
        signUp.setName("Horacio Host");

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUp)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value("host@example.com"));

        LoginDto loginDto = new LoginDto();
        loginDto.setEmail("host@example.com");
        loginDto.setPassword("secret123");

        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String accessToken = loginJson.path("data").path("accessToken").asText();
        String refreshToken = loginJson.path("data").path("refreshToken").asText();

        // 3. Refresh token
        RefreshTokenRequestDto refreshRequest = new RefreshTokenRequestDto();
        refreshRequest.setRefreshToken(refreshToken);
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());

        RefreshTokenRequestDto accessTokenAsRefresh = new RefreshTokenRequestDto();
        accessTokenAsRefresh.setRefreshToken(accessToken);
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(accessTokenAsRefresh)))
                .andExpect(status().isUnauthorized());

        // 4. GUEST cannot access /admin/hotels before becoming host
        HotelDto hotelDto = buildHotelDto("Hotel Paraíso", "Cancun");
        mockMvc.perform(post("/admin/hotels")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hotelDto)))
                .andExpect(status().isForbidden());

        // 5. Become host
        mockMvc.perform(post("/users/become-host")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roles").isArray());

        // 6. Create Hotel
        MvcResult hotelResult = mockMvc.perform(post("/admin/hotels")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hotelDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Hotel Paraíso"))
                .andReturn();

        Long hotelId = objectMapper.readTree(hotelResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 7. Create & Update Room
        RoomDto roomDto = new RoomDto();
        roomDto.setType("Suite Deluxe");
        roomDto.setBasePrice(BigDecimal.valueOf(150.00));
        roomDto.setTotalCount(2);
        roomDto.setCapacity(2);
        roomDto.setPhotos(new String[]{"https://example.com/room.jpg"});
        roomDto.setAmenities(new String[]{"WiFi", "AC"});

        MvcResult roomResult = mockMvc.perform(post("/admin/hotels/" + hotelId + "/rooms")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roomDto)))
                .andExpect(status().isCreated())
                .andReturn();

        Long roomId = objectMapper.readTree(roomResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        roomDto.setBasePrice(BigDecimal.valueOf(200.00));
        mockMvc.perform(put("/admin/hotels/" + hotelId + "/rooms/" + roomId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(roomDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.basePrice").value(200.00));

        // 8. Activate Hotel twice (verify idempotency)
        mockMvc.perform(patch("/admin/hotels/" + hotelId + "/activate")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(patch("/admin/hotels/" + hotelId + "/activate")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        // 9. Public search & hotel info
        LocalDate checkIn = LocalDate.now().plusDays(10);
        LocalDate checkOut = LocalDate.now().plusDays(12);

        mockMvc.perform(get("/hotels/search")
                        .param("city", "Cancun")
                        .param("startDate", checkIn.toString())
                        .param("endDate", checkOut.toString())
                        .param("roomsCount", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].hotel.id").value(hotelId));

        mockMvc.perform(get("/hotels/" + hotelId + "/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rooms[0].id").value(roomId));

        // 10. Init Booking -> Add Guests -> Pay -> Check Report -> Cancel
        BookingRequest bookingRequest = new BookingRequest();
        bookingRequest.setHotelId(hotelId);
        bookingRequest.setRoomId(roomId);
        bookingRequest.setCheckInDate(checkIn);
        bookingRequest.setCheckOutDate(checkOut);
        bookingRequest.setRoomsCount(1);

        MvcResult bookingResult = mockMvc.perform(post("/bookings/init")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.bookingStatus").value("RESERVED"))
                .andReturn();

        Long bookingId = objectMapper.readTree(bookingResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        GuestDto guestDto = new GuestDto();
        guestDto.setName("Ana López");
        guestDto.setGender(Gender.FEMALE);
        guestDto.setAge(28);

        mockMvc.perform(post("/bookings/" + bookingId + "/addGuests")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(guestDto))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bookingStatus").value("GUESTS_ADDED"));

        mockMvc.perform(post("/bookings/" + bookingId + "/payments")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentStatus").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.bookingStatus").value("CONFIRMED"));

        mockMvc.perform(get("/users/myBookings")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(bookingId));

        mockMvc.perform(get("/admin/hotels/" + hotelId + "/reports")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bookingCount").value(1));

        mockMvc.perform(post("/bookings/" + bookingId + "/cancel")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bookingStatus").value("CANCELLED"));

        // 11. OpenAPI docs endpoint returns raw JSON (not wrapped in ApiResponse)
        MvcResult openApiResult = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();
        String openApiBody = openApiResult.getResponse().getContentAsString();
        assertThat(openApiBody).contains("\"openapi\"");
    }

    private HotelDto buildHotelDto(String name, String city) {
        HotelContactInfo contactInfo = new HotelContactInfo();
        contactInfo.setAddress("Av. Kukulcan Km 12");
        contactInfo.setPhoneNumber("+529981234567");
        contactInfo.setEmail("contacto@paraiso.com");
        contactInfo.setLocation("21.123,-86.756");

        HotelDto hotelDto = new HotelDto();
        hotelDto.setName(name);
        hotelDto.setCity(city);
        hotelDto.setPhotos(new String[]{"https://example.com/hotel.jpg"});
        hotelDto.setAmenities(new String[]{"Pool", "Beach"});
        hotelDto.setContactInfo(contactInfo);
        return hotelDto;
    }
}
