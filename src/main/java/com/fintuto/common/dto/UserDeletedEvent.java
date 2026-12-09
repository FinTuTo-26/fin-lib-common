package com.fintuto.common.dto;

import java.time.Instant;

/**
 * Evento emitido por auth-service al eliminar una cuenta (Ley 1581 de 2012 - Habeas Data).
 */
public class UserDeletedEvent {

    private Integer idUsuario;
    private Instant deletedAt;

    public UserDeletedEvent() {
    }

    public UserDeletedEvent(Integer idUsuario, Instant deletedAt) {
        this.idUsuario = idUsuario;
        this.deletedAt = deletedAt;
    }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }
}
