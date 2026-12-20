
package com.miraclesoft.miracleaiassist.service;

import com.miraclesoft.miracleaiassist.entity.Document;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import org.apache.poi.xwpf.usermodel.XWPFDocument;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

@Service
public class DocumentContentExtractor {

    public String extractText(Document document) throws IOException {

        Path path = Path.of(document.getStoragePath());

        String extension = document.getFileType()
                .toLowerCase(Locale.ROOT);

        return switch (extension) {

            case "txt", "md", "csv" ->
                    extractPlainText(path);

            case "pdf" ->
                    extractPdf(path);

            case "docx" ->
                    extractDocx(path);

            case "xls", "xlsx" ->
                    extractExcel(path);

            default -> throw new IllegalArgumentException(
                    "Text extraction is not supported for: "
                            + extension);
        };
    }

    // TXT, Markdown and CSV extraction
    private String extractPlainText(Path path) throws IOException {

        return Files.readString(path);
    }

    // PDF extraction using Apache PDFBox 3.x
    private String extractPdf(Path path) throws IOException {

        try (PDDocument pdf = Loader.loadPDF(path.toFile())) {

            PDFTextStripper stripper = new PDFTextStripper();

            return stripper.getText(pdf);
        }
    }

    // DOCX extraction using Apache POI
    private String extractDocx(Path path) throws IOException {

        StringBuilder content = new StringBuilder();

        try (XWPFDocument document = new XWPFDocument(
                Files.newInputStream(path))) {

            document.getParagraphs().forEach(paragraph ->
                    content.append(paragraph.getText())
                            .append("\n"));

            // Extract table content as well
            document.getTables().forEach(table -> {

                table.getRows().forEach(row -> {

                    row.getTableCells().forEach(cell -> {

                        content.append(cell.getText())
                                .append("\t");
                    });

                    content.append("\n");
                });
            });
        }

        return content.toString();
    }

    // XLS and XLSX extraction using Apache POI
    private String extractExcel(Path path) throws IOException {

        StringBuilder content = new StringBuilder();

        DataFormatter formatter = new DataFormatter();

        try (Workbook workbook = WorkbookFactory.create(
                path.toFile())) {

            for (int sheetIndex = 0;
                 sheetIndex < workbook.getNumberOfSheets();
                 sheetIndex++) {

                Sheet sheet = workbook.getSheetAt(sheetIndex);

                content.append("\n\nSheet: ")
                        .append(sheet.getSheetName())
                        .append("\n");

                for (Row row : sheet) {

                    for (int cellIndex = 0;
                         cellIndex < row.getLastCellNum();
                         cellIndex++) {

                        Cell cell = row.getCell(
                                cellIndex,
                                Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);

                        if (cell != null) {

                            content.append(
                                    formatter.formatCellValue(cell));
                        }

                        content.append("\t");
                    }

                    content.append("\n");
                }
            }
        }

        return content.toString();
    }

    // Load image bytes for Gemini multimodal processing
    public ByteArrayResource loadImage(Document document)
            throws IOException {

        byte[] bytes = Files.readAllBytes(
                Path.of(document.getStoragePath()));

        return new ByteArrayResource(bytes) {

            @Override
            public String getFilename() {
                return document.getFileName();
            }
        };
    }
}
