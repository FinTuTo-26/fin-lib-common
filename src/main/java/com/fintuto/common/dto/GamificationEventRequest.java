package com.fintuto.common.dto;

import com.fintuto.common.enums.ActionType;

import java.time.Instant;

/**
 * Evento interno REST hacia gamification-service cuando se completa una accion.
 */
public class GamificationEventRequest {

    private Integer idUsuario;
    private ActionType actionType;
    private String referenceId;
    private Integer xpAmount;
    private Instant occurredAt;

    public GamificationEventRequest() {
    }

    public GamificationEventRequest(Integer idUsuario, ActionType actionType, String referenceId,
                                    Integer xpAmount, Instant occurredAt) {
        this.idUsuario = idUsuario;
        this.actionType = actionType;
        this.referenceId = referenceId;
        this.xpAmount = xpAmount;
        this.occurredAt = occurredAt;
    }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public ActionType getActionType() { return actionType; }
    public void setActionType(ActionType actionType) { this.actionType = actionType; }
    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
    public Integer getXpAmount() { return xpAmount; }
    public void setXpAmount(Integer xpAmount) { this.xpAmount = xpAmount; }
    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
}
