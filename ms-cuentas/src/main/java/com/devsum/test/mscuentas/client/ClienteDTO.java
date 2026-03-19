package com.devsum.test.mscuentas.client;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClienteDTO {

    private Long id;
    private String nombre;
    private String clienteid;
    private Boolean estado;
}
