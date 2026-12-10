package com.fintuto.common.dto;

import com.fintuto.common.enums.ActionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Evento interno REST hacia gamification-service cuando se completa una accion.
 * NOTA DE ALCANCE: DTO de gamificacion (dominio de otro microservicio). Se conserva por compatibilidad;
 * no mover/borrar sin confirmacion. El id se mantiene como Long por regla de la libreria.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GamificationEventRequest {

    private Long idUsuario;
    private ActionType actionType;
    private String referenceId;
    private Integer xpAmount;
    private Instant occurredAt;
}
