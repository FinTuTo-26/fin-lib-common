package com.fintuto.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Evento emitido por auth-service al eliminar una cuenta (Ley 1581 de 2012 - Habeas Data).
 * NOTA DE ALCANCE: DTO de evento de cuenta (dominio auth). Se conserva por compatibilidad; no
 * mover/borrar sin confirmacion. El id se mantiene como Long por regla de la libreria.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDeletedEvent {
    private Long idUsuario;
    private Instant deletedAt;
}
