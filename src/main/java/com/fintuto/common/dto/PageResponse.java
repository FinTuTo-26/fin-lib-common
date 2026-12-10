package com.fintuto.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Respuesta paginada generica.
 * NOTA DE ALCANCE: DTO generico (no seguridad). Se conserva por compatibilidad; no mover/borrar sin confirmacion.
 *
 * @param <T> tipo de elemento
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;
}
