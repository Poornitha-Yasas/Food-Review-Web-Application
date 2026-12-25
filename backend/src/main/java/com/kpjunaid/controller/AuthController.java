package com.kpjunaid.controller;

import com.kpjunaid.common.AppConstants;
import com.kpjunaid.common.UserPrincipal;
import com.kpjunaid.dto.LoginDto;
import com.kpjunaid.entity.User;
import com.kpjunaid.exception.UserNotFoundException;
import com.kpjunaid.repository.UserRepository;
import com.kpjunaid.service.JwtTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtTokenService jwtTokenService;

    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody @Valid LoginDto loginDto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword()));
        User user = userRepository.findByEmail(loginDto.getEmail()).orElseThrow(UserNotFoundException::new);
        HttpHeaders headers = new HttpHeaders();
        headers.add(AppConstants.TOKEN_HEADER, jwtTokenService.generateToken(new UserPrincipal(user)));
        return new ResponseEntity<>(user, headers, HttpStatus.OK);
    }
}
