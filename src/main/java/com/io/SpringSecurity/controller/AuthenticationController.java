package com.io.SpringSecurity.controller;


import com.io.SpringSecurity.config.security.JwtUtils;
import com.io.SpringSecurity.dtos.LoginUserDTO;
import com.io.SpringSecurity.dtos.RegisterUserDto;
import com.io.SpringSecurity.entity.Role;
import com.io.SpringSecurity.entity.User;
import com.io.SpringSecurity.services.RegisterUser;
import com.io.SpringSecurity.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j

public class AuthenticationController {

    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final RegisterUser registerUser;


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterUserDto userReq){


        User user = registerUser.registerUser(userReq.getEmail(), userReq.getPassword());

        return ResponseEntity.ok(user);


    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginUserDTO loginUserDTO){
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginUserDTO.getEmail(),loginUserDTO.getPassword())
        );

        UserDetails userDetails =  userService.loadUserByUsername(loginUserDTO.getEmail());
        Set<Role> roles = userDetails.getAuthorities().stream()
                .map(auth -> auth.getAuthority().replace("ROLE_", ""))
                .map(Role::valueOf)
                .collect(Collectors.toSet());
       String token =  jwtUtils.generateToken(userDetails.getUsername(),roles);
        return ResponseEntity.ok(token);


    }


}
