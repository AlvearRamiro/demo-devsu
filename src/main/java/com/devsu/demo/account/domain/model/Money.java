package com.devsu.demo.account.domain.model;

import java.math.BigDecimal;

final class Money {

    static final BigDecimal MAX = new BigDecimal("99999999999999999.99");
    private static final int MAX_DECIMALS = 2;

    private Money() {
    }

    static boolean hasAtMostTwoDecimals(BigDecimal amount) {
        return amount.stripTrailingZeros().scale() <= MAX_DECIMALS;
    }

    static boolean fits(BigDecimal amount) {
        return amount.abs().compareTo(MAX) <= 0;
    }

    static BigDecimal normalize(BigDecimal amount) {
        return amount.setScale(MAX_DECIMALS);
    }
}
