package com.horacio.projects.airBnbApp.security;

import com.horacio.projects.airBnbApp.dto.LoginDto;
import com.horacio.projects.airBnbApp.dto.LoginResponseDto;
import com.horacio.projects.airBnbApp.dto.SignUpRequestDto;
import com.horacio.projects.airBnbApp.dto.UserDto;
import com.horacio.projects.airBnbApp.entity.User;
import com.horacio.projects.airBnbApp.entity.enums.Role;
import com.horacio.projects.airBnbApp.exception.BadRequestException;
import com.horacio.projects.airBnbApp.exception.ResourceNotFoundException;
import com.horacio.projects.airBnbApp.repository.UserRepository;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    public UserDto signUp(SignUpRequestDto signUpRequestDto) {
        if (userRepository.findByEmail(signUpRequestDto.getEmail()).isPresent()) {
            throw new BadRequestException("User already exists with email: " + signUpRequestDto.getEmail());
        }

        User newUser = modelMapper.map(signUpRequestDto, User.class);
        newUser.setRoles(new HashSet<>(Set.of(Role.GUEST)));
        newUser.setPassword(passwordEncoder.encode(signUpRequestDto.getPassword()));
        newUser = userRepository.save(newUser);

        return modelMapper.map(newUser, UserDto.class);
    }

    public LoginResponseDto login(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())
        );

        User user = (User) authentication.getPrincipal();
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new LoginResponseDto(accessToken, refreshToken);
    }

    public LoginResponseDto refreshToken(String refreshToken) {
        Long userId = jwtService.getUserIdFromRefreshToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        String accessToken = jwtService.generateAccessToken(user);
        return new LoginResponseDto(accessToken, refreshToken);
    }
}
