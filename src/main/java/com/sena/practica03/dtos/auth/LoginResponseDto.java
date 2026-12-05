package com.sena.practica03.dtos.auth;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {

    private String id;
    private String user;
    private String nombreCompleto;
    private List<String> roles;
    private String token;

}
