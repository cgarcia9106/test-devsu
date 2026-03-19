package com.devsum.test.msclientes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteRequestDTO {

    // Persona fields
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    private String nombre;

    @Size(max = 20)
    private String genero;

    private Integer edad;

    @NotBlank(message = "La identificación es obligatoria")
    @Size(max = 20)
    private String identificacion;

    @Size(max = 200)
    private String direccion;

    @Size(max = 20)
    private String telefono;

    // Cliente fields
    @NotBlank(message = "El clienteid es obligatorio")
    @Size(max = 50)
    private String clienteid;

    @NotBlank(message = "La contraseña es obligatoria")
    private String contrasena;

    private Boolean estado;
}
