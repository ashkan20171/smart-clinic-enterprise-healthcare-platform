package com.ashkan.smartclinic.accounting;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;

class FixedAssetTest {
    @Test void straightLineDepreciationPreservesResidualValue() {
        FixedAsset asset = new FixedAsset(7L, "Ultrasound", "AST-01", LocalDate.of(2026, 1, 15),
                new BigDecimal("1200.00"), new BigDecimal("200.00"), 10, "admin");
        assertEquals(new BigDecimal("100.00"), asset.monthlyDepreciation());
        asset.depreciate(new BigDecimal("100.00"), YearMonth.of(2026, 2));
        assertEquals(new BigDecimal("100.00"), asset.getAccumulatedDepreciation());
        assertEquals(new BigDecimal("1100.00"), asset.getBookValue());
        for (int i = 0; i < 20; i++) asset.depreciate(new BigDecimal("100.00"), YearMonth.of(2026, 3).plusMonths(i));
        assertEquals(new BigDecimal("1000.00"), asset.getAccumulatedDepreciation());
        assertEquals(new BigDecimal("200.00"), asset.getBookValue());
    }
}
