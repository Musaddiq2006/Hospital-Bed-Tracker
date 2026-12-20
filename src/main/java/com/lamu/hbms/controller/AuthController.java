package com.lamu.hbms.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lamu.hbms.dto.AuthResponseDto;
import com.lamu.hbms.dto.LoginRequestDto;
import com.lamu.hbms.service.AuthService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService= authService;
    }

   @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<AuthResponseDto>> getAllDoctors() {
        return ResponseEntity.ok(authService.getAllDoctors());
    }
    
    
}
