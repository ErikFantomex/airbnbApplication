package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.RoomDto;
import java.util.List;

public interface RoomService {
    RoomDto createNewRoom(Long hotelId, RoomDto roomDto);
    List<RoomDto> getAllRoomsInHotel(Long hotelId);
    RoomDto getRoomById(Long hotelId, Long roomId);
    RoomDto updateRoomById(Long hotelId, Long roomId, RoomDto roomDto);
    void deleteRoomById(Long hotelId, Long roomId);
}
