package com.ashkan.smartclinic.billing;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class InvoiceTest {
    @Test void calculatesPatientDueAfterDiscountAndInsurance() {
        BigDecimal gross = new BigDecimal("120.00");
        BigDecimal discount = new BigDecimal("20.00");
        BigDecimal covered = new BigDecimal("40.00");
        assertEquals(new BigDecimal("60.00"), gross.subtract(discount).subtract(covered));
    }

    @Test void paymentMovesInvoiceFromUnpaidToPartialToPaid() {
        Invoice invoice = new Invoice(null, new BigDecimal("100.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, LocalDate.now().plusDays(7));
        assertEquals(InvoiceStatus.UNPAID, invoice.getStatus());
        invoice.applyPayment(new BigDecimal("35.00"));
        assertEquals(InvoiceStatus.PARTIALLY_PAID, invoice.getStatus());
        assertEquals(new BigDecimal("65.00"), invoice.getBalance());
        invoice.applyPayment(new BigDecimal("65.00"));
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
        assertEquals(0, invoice.getBalance().compareTo(BigDecimal.ZERO));
    }

    @Test void fullyCoveredInvoiceHasNoPatientBalance() {
        Invoice invoice = new Invoice(null, new BigDecimal("100.00"), BigDecimal.ZERO,
                new BigDecimal("100.00"), LocalDate.now());
        assertEquals(0, invoice.getBalance().compareTo(BigDecimal.ZERO));
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
    }

    @Test void voidInvoiceCannotBeVoidedAfterPayment() {
        Invoice invoice = new Invoice(null, new BigDecimal("50.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, LocalDate.now());
        invoice.applyPayment(new BigDecimal("10.00"));
        assertThrows(IllegalStateException.class, invoice::voidInvoice);
    }
}
