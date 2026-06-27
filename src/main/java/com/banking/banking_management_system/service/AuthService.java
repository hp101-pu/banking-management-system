package com.banking.banking_management_system.service;

import com.banking.banking_management_system.dto.AuthResponse;
import com.banking.banking_management_system.dto.LoginRequest;
import com.banking.banking_management_system.dto.RegisterRequest;
import com.banking.banking_management_system.entity.User;
import com.banking.banking_management_system.exception.EmailAlreadyExistsException;
import com.banking.banking_management_system.exception.UserNotFoundException;
import com.banking.banking_management_system.repository.UserRepository;
import com.banking.banking_management_system.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.banking.banking_management_system.constants.AppConstants;
import lombok.extern.slf4j.Slf4j;

@Slf4j

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        // check if email already exists
        log.info("Registering new user with email: {}", request.getEmail());
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed - email already exists: {}", request.getEmail());
            throw new EmailAlreadyExistsException(AppConstants.EMAIL_ALREADY_EXISTS);
        }

        // create new user entity
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.USER);

        // save to database
        userRepository.save(user);
        log.info("User registered successfully: {}", request.getEmail());

        // authenticate and generate token immediately
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        //UsernamePasswordAuthenticationToken is Spring Security's standard envelope for carrying email + password into the authentication process , you just  have to put credentials inside it

        String token = jwtService.generateToken(authentication);

        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }
    public AuthResponse login(LoginRequest request) {
        // authenticate user credentials
        log.info("Login attempt for email: {}", request.getEmail());
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        //authenticationManager.authenticate() triggers a chain — ProviderManager delegates to DaoAuthenticationProvider, which calls our CustomUserDetailsService to fetch the user from MySQL, then uses BCryptPasswordEncoder to verify the password. On success it returns a fully authenticated Authentication object with roles populated; on failure it throws an exception which Spring translates to a 401."

        // generate JWT token
        String token = jwtService.generateToken(authentication);

        // fetch user for response
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException(AppConstants.USER_NOT_FOUND));
        log.info("Login successful for email: {}", request.getEmail());
        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }
}
// Spring Security checks id once
//issue a JWT
// after that,just checks the jwt automatically on every request
// but you have to design the wristband and decide whats on it
//Basically: You manually call authenticationManager.authenticate() exactly once — at login — to issue the JWT. After that, Spring Security handles every subsequent request automatically by just verifying the token