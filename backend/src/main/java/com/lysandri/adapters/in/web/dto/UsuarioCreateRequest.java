package com.lysandri.adapters.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioCreateRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @jakarta.validation.constraints.Size(max=100)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @jakarta.validation.constraints.Size(max=100)
    private String apellidos;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "Formato de correo electrónico no válido")
    @jakarta.validation.constraints.Size(max=150)
    private String email;

    @jakarta.validation.constraints.Size(min=10,max=72,message="La contraseña debe tener entre 10 y 72 caracteres")
    private String passw;

    private String telefono;

    private String rol;
}
