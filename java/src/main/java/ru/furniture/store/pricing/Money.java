package ru.furniture.store.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Денежные операции: округление до копеек (половина — вверх) и вывод «54 990,00». */
public final class Money {
    private static final ThreadLocal<DecimalFormat> FORMAT = ThreadLocal.withInitial(() -> {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator(' ');
        s.setDecimalSeparator(',');
        return new DecimalFormat("#,##0.00", s);
    });

    private Money() {
    }

    public static BigDecimal rub(long value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** Процент от суммы, округленный до копеек. */
    public static BigDecimal percent(BigDecimal amount, BigDecimal percent) {
        return round(amount.multiply(percent).divide(BigDecimal.valueOf(100)));
    }

    public static String format(BigDecimal value) {
        return FORMAT.get().format(value);
    }
}
