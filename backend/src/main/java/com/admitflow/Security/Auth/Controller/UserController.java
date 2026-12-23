package com.admitflow.Security.Auth.Controller;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.admitflow.Security.Auth.AuthErrors.AuthorizationFailureException;
import com.admitflow.Security.Auth.DTO.SignInDTO;
import com.admitflow.Security.Auth.DTO.SignUpDTO;
import com.admitflow.Security.Auth.DTO.TokenDTO;
import com.admitflow.Security.Auth.Service.CookieService;
import com.admitflow.Security.Auth.Service.UserService;
import com.admitflow.Common.ApiResponse;
import com.admitflow.Exception.GeneralException;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
@RestController
@RequestMapping("/api/v1/auth")
public class UserController {
    private final UserService service;
    private final CookieService cookieService;
    private final long maxAge;
    @Autowired
    public UserController(
        UserService service,
        CookieService cookieService,
        @Value("${software.cookie.maxAge:36000000}") long maxAge){
        this.service=service;
        this.maxAge=maxAge;
        this.cookieService=cookieService;
    }
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> registerUser( @Valid @RequestBody SignUpDTO user) throws GeneralException{
        service.register(user);
        ApiResponse<String> response = new ApiResponse<String>(true, "REGISTRATION SUCCESSFUL", "");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @PostMapping("/login")
    public ResponseEntity<TokenDTO> loginUser(@Valid @RequestBody SignInDTO user) throws AuthorizationFailureException{
        TokenDTO dto = service.login(user);
        ResponseCookie cookie = cookieService.buildCookie("refresh_token",dto.refreshToken(), Duration.ofMillis(maxAge), "/api/auth");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(dto);
    }
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenDTO>> refreshUser(
        @CookieValue(value = "refresh_token", required = false) String cookieToken
        ) throws AuthorizationFailureException{
        String token = (cookieToken != null && !cookieToken.isBlank())
                ? cookieToken
                : null;
        if (token == null || token.isBlank()) {
            throw new AuthorizationFailureException("Missing refresh token");
        }
        TokenDTO dto = service.refresh(token);
        ApiResponse<TokenDTO> response = new ApiResponse<>(true,"Access Refreshed", dto);
        ResponseCookie cookie = cookieService.buildCookie("refresh_token",dto.refreshToken(), Duration.ofMillis(maxAge),"/api/auth");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }
    @PostMapping("/logout")
    public ResponseEntity<TokenDTO> logoutUser(@AuthenticationPrincipal UserDetails uds) throws AuthorizationFailureException{
        service.endSession(uds);
        ResponseCookie cleared = cookieService.buildCookie("refresh_token","", Duration.ZERO, "/api/auth");
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .build();
    }
    
}
