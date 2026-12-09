package com.fintuto.common.constants;

import java.math.BigDecimal;

/**
 * Constantes financieras y normativas de FinTuTo.
 */
public final class FinancialConstants {

    /** Umbral maximo de sobreendeudamiento (30% de ingresos) - RF03.04. */
    public static final BigDecimal MAX_DEBT_TO_INCOME_RATIO = new BigDecimal("0.30");

    /** Porcentaje minimo para aprobar un quiz. */
    public static final BigDecimal MIN_QUIZ_PASS_SCORE = new BigDecimal("80.00");

    /** Aviso educativo obligatorio (Ley 1328 de 2009). */
    public static final String EDUCATIONAL_DISCLAIMER_TEXT =
            "Esta simulación y su contenido usan datos de práctica con fines estrictamente educativos y no constituyen asesoría financiera profesional (Ley 1328 de 2009).";

    private FinancialConstants() {
    }
}
