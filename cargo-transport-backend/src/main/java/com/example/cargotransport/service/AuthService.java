package com.example.cargotransport.service;

import com.example.cargotransport.dto.auth.LoginRequest;
import com.example.cargotransport.dto.auth.LoginResponse;
import com.example.cargotransport.security.AppUserPrincipal;
import com.example.cargotransport.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.login(), request.password()));
        AppUserPrincipal principal = (AppUserPrincipal) auth.getPrincipal();
        String token = jwtService.generate(principal);
        return new LoginResponse(token, principal.getRoleName(), principal.getDriverId());
    }
}
