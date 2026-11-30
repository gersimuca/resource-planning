package com.gersimuca.erp.feature.readfile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author gersimuca
 */
public class ExcelInvoiceReader {
  public List<InvoiceLine> read(MultipartFile file) throws IOException {
    List<InvoiceLine> invoices = new ArrayList<>();
    try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
      Sheet sheet = workbook.getSheetAt(0);
      for (int i = 1; i <= sheet.getLastRowNum(); i++) {
        Row row = sheet.getRow(i);
        if (row == null) continue;
        String invoiceNumber = row.getCell(0).getStringCellValue();
        LocalDate date = row.getCell(1).getLocalDateTimeCellValue().toLocalDate();
        String chargeCode = row.getCell(2).getStringCellValue();
        String description = row.getCell(3).getStringCellValue();
        BigDecimal amount = BigDecimal.valueOf(row.getCell(4).getNumericCellValue());
        invoices.add(new InvoiceLine(invoiceNumber, date, chargeCode, description, amount));
      }
    }
    return invoices;
  }
}
