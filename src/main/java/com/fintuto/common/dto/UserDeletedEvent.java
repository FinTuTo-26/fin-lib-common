package com.fintuto.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Contrato REST interno enviado desde auth-service hacia los demas microservicios
 * cuando un usuario solicita la eliminacion de sus datos (Ley 1581 de 2012 - Habeas Data).
 *
 * <p>Regla transversal: {@code idUsuario} es un entero ({@link Integer}).</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDeletedEvent {

    private Integer idUsuario;
    private Instant deletedAt;
}
