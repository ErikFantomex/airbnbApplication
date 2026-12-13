package com.horacio.projects.airBnbApp.service;

import com.horacio.projects.airBnbApp.dto.ProfileUpdateRequestDto;
import com.horacio.projects.airBnbApp.dto.UserDto;
import com.horacio.projects.airBnbApp.entity.User;

public interface UserService {
    User getUserById(Long id);
    UserDto getMyProfile();
    UserDto updateProfile(ProfileUpdateRequestDto profileUpdateRequestDto);
    UserDto becomeHost();
}
