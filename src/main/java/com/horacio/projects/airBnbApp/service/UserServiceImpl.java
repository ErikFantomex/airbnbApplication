package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.ProfileUpdateRequestDto;
import com.horacio.projects.airBnbApp.dto.UserDto;
import com.horacio.projects.airBnbApp.entity.User;
import com.horacio.projects.airBnbApp.entity.enums.Role;
import com.horacio.projects.airBnbApp.exception.ResourceNotFoundException;
import com.horacio.projects.airBnbApp.repository.UserRepository;
import com.horacio.projects.airBnbApp.util.AppUtils;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Override
    public UserDto getMyProfile() {
        User user = AppUtils.getCurrentUser();
        return modelMapper.map(user, UserDto.class);
    }

    @Override
    @Transactional
    public UserDto updateProfile(ProfileUpdateRequestDto profileUpdateRequestDto) {
        User currentUser = userRepository.findById(AppUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (profileUpdateRequestDto.getDateOfBirth() != null) {
            currentUser.setDateOfBirth(profileUpdateRequestDto.getDateOfBirth());
        }
        if (profileUpdateRequestDto.getGender() != null) {
            currentUser.setGender(profileUpdateRequestDto.getGender());
        }
        if (profileUpdateRequestDto.getName() != null && !profileUpdateRequestDto.getName().isBlank()) {
            currentUser.setName(profileUpdateRequestDto.getName());
        }

        currentUser = userRepository.save(currentUser);
        return modelMapper.map(currentUser, UserDto.class);
    }

    @Override
    @Transactional
    public UserDto becomeHost() {
        User currentUser = userRepository.findById(AppUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Set<Role> updatedRoles = currentUser.getRoles() != null
                ? new HashSet<>(currentUser.getRoles())
                : new HashSet<>();
        updatedRoles.add(Role.GUEST);
        updatedRoles.add(Role.HOTEL_MANAGER);
        currentUser.setRoles(updatedRoles);

        currentUser = userRepository.save(currentUser);
        return modelMapper.map(currentUser, UserDto.class);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));
    }
}
