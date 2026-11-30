package com.gersimuca.erp.feature.readfile;

import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author gersimuca
 */
public class CsvInvoiceReader {
  public List<InvoiceLine> read(MultipartFile file) throws Exception {
    List<InvoiceLine> invoices = new ArrayList<>();
    try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
        CSVParser parser =
            CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader)) {
      for (CSVRecord csvRecord : parser) {
        InvoiceLine line =
            new InvoiceLine(
                csvRecord.get("invoiceNumber"),
                LocalDate.parse(csvRecord.get("date")),
                csvRecord.get("chargeCode"),
                csvRecord.get("description"),
                new BigDecimal(csvRecord.get("amount")));
        invoices.add(line);
      }
    }
    return invoices;
  }
}
