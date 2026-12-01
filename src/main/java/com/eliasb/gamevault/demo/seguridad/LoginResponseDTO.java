package com.eliasb.gamevault.demo.seguridad;

public record LoginResponseDTO(
        String accessToken, String tokenType, long expiresInSeconds
) {}
