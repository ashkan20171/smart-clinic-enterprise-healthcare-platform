package com.ashkan.smartclinic.accounting;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class BankStatementTransactionTest {
    @Test void aStatementLineCanOnlyBeMatchedOnce() {
        BankStatementTransaction line = new BankStatementTransaction(3L, 9L, LocalDate.of(2026, 12, 25),
                new BigDecimal("250.00"), "CREDIT", "BANK-REF-1", "admin");
        assertFalse(line.isMatched());
        line.match(41L);
        assertTrue(line.isMatched());
        assertEquals(41L, line.getJournalEntryId());
        assertThrows(IllegalStateException.class, () -> line.match(42L));
    }
}
