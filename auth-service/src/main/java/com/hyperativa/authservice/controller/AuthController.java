package com.hyperativa.authservice.controller;

import com.hyperativa.authservice.dto.TokenResponse;
import com.hyperativa.authservice.dto.UserDTO;
import com.hyperativa.authservice.dto.UserResponse;
import com.hyperativa.authservice.entity.User;
import com.hyperativa.authservice.repository.UserRepository;
import com.hyperativa.authservice.config.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepo;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;

    private static UserResponse response(User x) {
        return new UserResponse(x.getUsername(), x.getId());
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserDTO dto) {

        User user = User.builder()
                .username(dto.username())
                .password(encoder.encode(dto.password()))
                .build();

        try {
            userRepo.save(user);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.ok("User already exists");
        }
        return ResponseEntity.ok(userRepo.findByUsername(dto.username()).map(AuthController::response).orElseThrow());
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody UserDTO dto) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.username(), dto.password())
        );

        User user = userRepo.findByUsername(dto.username()).orElseThrow();

        return ResponseEntity.ok(
                new TokenResponse(jwtService.generateToken(user.getUsername()), user.getId())

        );
    }
}
