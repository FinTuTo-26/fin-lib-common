package com.fintuto.common.constants;

import java.math.BigDecimal;

public final class FinancialConstants {

    public static final BigDecimal MAX_DEBT_TO_INCOME_RATIO = new BigDecimal("0.30");

    public static final BigDecimal MIN_QUIZ_PASS_SCORE = new BigDecimal("80.00");

    public static final String EDUCATIONAL_DISCLAIMER_TEXT =
            "Esta simulación y su contenido usan datos de práctica con fines estrictamente educativos y no constituyen asesoría financiera profesional (Ley 1328 de 2009).";

    private FinancialConstants() {
    }
}
