package com.eliasb.gamevault.demo.seguridad;


import java.util.List;

public record AuthMeResponse(String username, List<String> roles) {}
