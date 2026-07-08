package util;

import java.math.BigDecimal;

/**
 * BigDecimal 累加助手
 */
public class BigDecimalHelper {
    private BigDecimal value = BigDecimal.ZERO;

    public void add(BigDecimal amount) {
        if (amount != null) {
            value = value.add(amount);
        }
    }

    public BigDecimal getValue() {
        return value;
    }
}
//小工具防误差