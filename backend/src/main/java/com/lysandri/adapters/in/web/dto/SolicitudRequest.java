package com.lysandri.adapters.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SolicitudRequest {
    @jakarta.validation.constraints.Positive
    private Long idPrograma;

    @NotBlank(message = "El nombre completo es requerido")
    @jakarta.validation.constraints.Size(max=150)
    private String nombreCompleto;

    @NotBlank(message = "El correo es requerido")
    @Email(message = "Formato de email invÃ¡lido")
    @jakarta.validation.constraints.Size(max=150)
    private String email;

    @jakarta.validation.constraints.Size(max=25)
    private String telefono;
    @jakarta.validation.constraints.Size(max=150)
    private String empresa;
    @jakarta.validation.constraints.Size(max=100)
    private String cargo;
    @jakarta.validation.constraints.Size(max=4000)
    private String mensaje;
}
