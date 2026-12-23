package com.admitflow.Security.Auth.DTO;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record TokenDTO(
    String accessToken,
    @JsonIgnore 
    String refreshToken,
    String username
) {
    
}
