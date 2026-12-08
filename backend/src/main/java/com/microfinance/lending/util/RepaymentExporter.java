package com.microfinance.lending.util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.microfinance.lending.entity.RepaymentTransaction;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class RepaymentExporter {

    public static byte[] exportToPdf(List<RepaymentTransaction> transactions, String loanNumber, String borrowerName) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.HELVETICA, 10, Font.NORMAL);

            document.add(new Paragraph("Repayment History Report", titleFont));
            document.add(new Paragraph("Loan Number: " + loanNumber, normalFont));
            document.add(new Paragraph("Borrower: " + borrowerName, normalFont));
            document.add(new Paragraph("Generated At: " + java.time.LocalDateTime.now(), normalFont));
            document.add(new Paragraph("\n"));

            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3f, 3f, 2.5f, 2.5f, 2f, 2f, 2f, 2f});

            String[] headers = {"Receipt No", "Txn Ref", "Coll Date", "Pay Mode", "Amt (INR)", "Prin (INR)", "Int (INR)", "Status"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
                table.addCell(cell);
            }

            for (RepaymentTransaction tx : transactions) {
                table.addCell(new Phrase(tx.getReceiptNumber(), normalFont));
                table.addCell(new Phrase(tx.getTransactionRef(), normalFont));
                table.addCell(new Phrase(tx.getCollectionDate().toString(), normalFont));
                table.addCell(new Phrase(tx.getPaymentMode(), normalFont));
                table.addCell(new Phrase(tx.getPaymentAmount().toString(), normalFont));
                table.addCell(new Phrase(tx.getPrincipalComponent().toString(), normalFont));
                table.addCell(new Phrase(tx.getInterestComponent().toString(), normalFont));
                table.addCell(new Phrase(tx.getStatus().toString(), normalFont));
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }

    public static byte[] exportToExcel(List<RepaymentTransaction> transactions, String loanNumber, String borrowerName) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Repayment History");

            // Header Style
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Title Rows
            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("Repayment History Report");
            
            Row infoRow1 = sheet.createRow(1);
            infoRow1.createCell(0).setCellValue("Loan Number:");
            infoRow1.createCell(1).setCellValue(loanNumber);

            Row infoRow2 = sheet.createRow(2);
            infoRow2.createCell(0).setCellValue("Borrower:");
            infoRow2.createCell(1).setCellValue(borrowerName);

            Row infoRow3 = sheet.createRow(3);
            infoRow3.createCell(0).setCellValue("Generated At:");
            infoRow3.createCell(1).setCellValue(java.time.LocalDateTime.now().toString());

            // Header Row
            Row headerRow = sheet.createRow(5);
            String[] headers = {"Receipt Number", "Transaction Ref", "Collection Date", "Payment Mode", "Payment Amount", "Principal Component", "Interest Component", "Status"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 6;
            for (RepaymentTransaction tx : transactions) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(tx.getReceiptNumber());
                row.createCell(1).setCellValue(tx.getTransactionRef());
                row.createCell(2).setCellValue(tx.getCollectionDate().toString());
                row.createCell(3).setCellValue(tx.getPaymentMode());
                row.createCell(4).setCellValue(tx.getPaymentAmount().doubleValue());
                row.createCell(5).setCellValue(tx.getPrincipalComponent().doubleValue());
                row.createCell(6).setCellValue(tx.getInterestComponent().doubleValue());
                row.createCell(7).setCellValue(tx.getStatus().toString());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Error generating Excel sheet", e);
        }
    }
}
