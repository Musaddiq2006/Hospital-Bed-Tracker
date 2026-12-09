package com.lamu.hbms.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.lamu.hbms.dto.AuthResponseDto;
import com.lamu.hbms.dto.LoginRequestDto;
import com.lamu.hbms.exception.ResourceNotFoundException;
import com.lamu.hbms.model.Role;
import com.lamu.hbms.model.User;
import com.lamu.hbms.repository.UserRepo;

@Service
public class AuthService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    
    public AuthService(UserRepo userRepo,PasswordEncoder passwordEncoder){
        this.userRepo=userRepo;
        this.passwordEncoder=passwordEncoder;
    }

    public AuthResponseDto login(LoginRequestDto req){
       User user = userRepo.findByLoginId(req.loginId())
                    .orElseThrow(()->new ResourceNotFoundException("User not found"));
        if(!passwordEncoder.matches(req.password(),user.getPassword())){
            throw new BadCredentialsException("Wrong password");
        }
        return maptoAuthResponse(user);
    }
    public List<AuthResponseDto> getAllDoctors(){
        return userRepo.findByRole(Role.DOCTOR)
                    .stream()
                    .map(this::maptoAuthResponse)
                    .toList();
    }
    private AuthResponseDto maptoAuthResponse(User user){
        return new AuthResponseDto(user.getId(),
                user.getLoginId(),
                user.getFullName(),
                user.getRole(),
                user.getSpecialization());
    }
}
