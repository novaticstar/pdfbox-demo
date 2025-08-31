package com.example;

import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/**
 * Creates a simple PDF document with "Hello World" text
 */
public class HelloWorldPDF {
    
    public static void createHelloWorldPDF(String filePath) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 14);
                contentStream.newLineAtOffset(100, 700);
                contentStream.showText("Hello World!");
                contentStream.endText();
            }
            
            document.save(filePath);
            System.out.println("Hello World PDF created at: " + filePath);
        } catch (IOException e) {
            System.err.println("Error creating PDF: " + e.getMessage());
            // Log the error instead of printing stack trace
            System.err.println("Error details: " + e);
        }
    }
}
