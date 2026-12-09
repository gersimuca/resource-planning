package com.gersimuca.erp.feature.readfile;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author gersimuca
 */
public record InvoiceLine(
    String invoiceNumber,
    LocalDate date,
    String chargeCode,
    String description,
    BigDecimal amount) {}
