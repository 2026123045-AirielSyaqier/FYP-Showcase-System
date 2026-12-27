package com.fypshowcase.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Weighted FYP score: prototype 40%, report 30%, presentation 30%.
 * BigDecimal keeps the 2 decimal places exact (no 85.49999 rounding errors).
 */
public final class ScoreCalculator {

    public static final BigDecimal PROTOTYPE_WEIGHT = new BigDecimal("0.40");
    public static final BigDecimal REPORT_WEIGHT = new BigDecimal("0.30");
    public static final BigDecimal PRESENTATION_WEIGHT = new BigDecimal("0.30");

    private static final BigDecimal MIN = BigDecimal.ZERO;
    private static final BigDecimal MAX = new BigDecimal("100");

    private ScoreCalculator() {
    }

    public static BigDecimal finalScore(BigDecimal prototype, BigDecimal report, BigDecimal presentation) {
        return prototype.multiply(PROTOTYPE_WEIGHT)
                .add(report.multiply(REPORT_WEIGHT))
                .add(presentation.multiply(PRESENTATION_WEIGHT))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Reads a score typed in a form. Returns null when it is empty, not a number,
     * outside 0-100 or has more than 2 decimal places.
     */
    public static BigDecimal parseScore(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            BigDecimal value = new BigDecimal(text.trim());
            if (value.compareTo(MIN) < 0 || value.compareTo(MAX) > 0 || value.scale() > 2) {
                return null;
            }
            return value.setScale(2, RoundingMode.UNNECESSARY);
        } catch (NumberFormatException | ArithmeticException e) {
            return null;
        }
    }
}
