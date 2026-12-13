package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.GuestDto;
import com.horacio.projects.airBnbApp.entity.Guest;
import com.horacio.projects.airBnbApp.entity.User;
import com.horacio.projects.airBnbApp.exception.ResourceNotFoundException;
import com.horacio.projects.airBnbApp.exception.UnAuthorisedException;
import com.horacio.projects.airBnbApp.repository.GuestRepository;
import com.horacio.projects.airBnbApp.util.AppUtils;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GuestServiceImpl implements GuestService {

    private final GuestRepository guestRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<GuestDto> getAllGuests() {
        User user = AppUtils.getCurrentUser();
        log.info("Fetching all guests for user ID: {}", user.getId());
        return guestRepository.findByUser(user)
                .stream()
                .map(guest -> modelMapper.map(guest, GuestDto.class))
                .toList();
    }

    @Override
    @Transactional
    public GuestDto addNewGuest(GuestDto guestDto) {
        User user = AppUtils.getCurrentUser();
        log.info("Adding new guest for user ID: {}", user.getId());
        Guest guest = modelMapper.map(guestDto, Guest.class);
        guest.setId(null);
        guest.setUser(user);
        Guest savedGuest = guestRepository.save(guest);
        return modelMapper.map(savedGuest, GuestDto.class);
    }

    @Override
    @Transactional
    public GuestDto updateGuest(Long guestId, GuestDto guestDto) {
        Guest guest = findGuestAndVerifyOwnership(guestId);
        guest.setName(guestDto.getName());
        guest.setGender(guestDto.getGender());
        guest.setAge(guestDto.getAge());
        guest = guestRepository.save(guest);
        return modelMapper.map(guest, GuestDto.class);
    }

    @Override
    @Transactional
    public void deleteGuest(Long guestId) {
        Guest guest = findGuestAndVerifyOwnership(guestId);
        guestRepository.delete(guest);
    }

    private Guest findGuestAndVerifyOwnership(Long guestId) {
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with ID: " + guestId));
        User user = AppUtils.getCurrentUser();
        if (!guest.getUser().equals(user)) {
            throw new UnAuthorisedException("You are not authorized to access guest ID: " + guestId);
        }
        return guest;
    }
}
