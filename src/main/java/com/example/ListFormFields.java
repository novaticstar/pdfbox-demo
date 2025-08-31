package com.example;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;

/**
 * Utility class to list all form fields in a PDF document
 */
public class ListFormFields {
    
    public static void main(String[] args) {
        String formPath = "forms/i9-form.pdf";
        
        try (PDDocument document = Loader.loadPDF(new File(formPath))) {
            PDAcroForm form = document.getDocumentCatalog().getAcroForm();
            
            if (form == null) {
                System.out.println("No form found in the PDF.");
                return;
            }
            
            System.out.println("Form fields found in " + formPath + ":");
            System.out.println("---------------------------------------------------");
            
            List<PDField> fields = form.getFields();
            for (PDField field : fields) {
                String fieldType = field.getClass().getSimpleName();
                String fieldName = field.getFullyQualifiedName();
                String fieldValue = field.getValueAsString();
                
                System.out.println("Field: " + fieldName);
                System.out.println("  Type: " + fieldType);
                System.out.println("  Value: " + (fieldValue != null ? fieldValue : "[empty]"));
                System.out.println();
            }
            
            System.out.println("---------------------------------------------------");
            System.out.println("Total fields: " + fields.size());
            
        } catch (IOException e) {
            System.err.println("Error reading form: " + e.getMessage());
            System.err.println("Error details: " + e);
        }
    }
}
