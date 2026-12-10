package com.fintuto.common.dto;

import com.fintuto.common.enums.ActionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Contrato REST interno enviado desde core-learning-service o simulator-service
 * hacia gamification-service cuando se completa una accion.
 *
 * <p>Regla transversal: {@code idUsuario} es un entero ({@link Integer}).</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GamificationEventRequest {

    private Integer idUsuario;
    private ActionType actionType;
    private String referenceId;
    private Integer xpAmount;
    private Instant occurredAt;
}
