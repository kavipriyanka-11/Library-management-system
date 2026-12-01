package com.kavipriyanka.library.service;

import com.kavipriyanka.library.dto.AuthResponse;
import com.kavipriyanka.library.dto.LoginRequest;
import com.kavipriyanka.library.dto.RegisterRequest;
import com.kavipriyanka.library.entity.Role;
import com.kavipriyanka.library.entity.User;
import com.kavipriyanka.library.exception.DuplicateResourceException;
import com.kavipriyanka.library.exception.ResourceNotFoundException;
import com.kavipriyanka.library.repository.UserRepository;
import com.kavipriyanka.library.security.CustomUserDetailsService;
import com.kavipriyanka.library.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       CustomUserDetailsService userDetailsService,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    /** Registers a new MEMBER account and returns a JWT. */
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered: " + request.email());
        }

        User user = new User(null, request.name(), request.email(),
                passwordEncoder.encode(request.password()), Role.MEMBER);
        userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        return AuthResponse.of(jwtService.generateToken(userDetails), user.getEmail(), user.getRole().name());
    }

    /** Validates credentials and returns a JWT. */
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());

        return AuthResponse.of(jwtService.generateToken(userDetails), user.getEmail(), user.getRole().name());
    }
}
