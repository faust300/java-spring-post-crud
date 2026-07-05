package com.example.boardapi.service;

import com.example.boardapi.exception.ApiException;
import com.example.boardapi.security.JwtTokenProvider;
import com.example.boardapi.dto.AuthResponse;
import com.example.boardapi.dto.LoginRequest;
import com.example.boardapi.dto.SignupRequest;
import com.example.boardapi.dto.UserResponse;
import com.example.boardapi.entity.User;
import com.example.boardapi.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public UserResponse signup(SignupRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username is already in use.");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already in use.");
        }
        User user = new User(request.username(), request.email(), passwordEncoder.encode(request.password()));
        return UserResponse.from(userRepository.save(user));
    }


    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        return AuthResponse.bearer(jwtTokenProvider.createToken(request.username()));
    }
}
