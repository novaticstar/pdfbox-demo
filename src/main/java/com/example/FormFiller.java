package com.example;

import java.io.File;
import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;

/**
 * Fills an IRS I-9 form with first and last name fields
 */
public class FormFiller {
    
    /**
     * Fills the provided PDF form with first and last name data
     * 
     * @param inputFormPath Path to the original I-9 PDF form
     * @param outputFormPath Path where the filled form will be saved
     * @param firstName The first name to fill in the form
     * @param lastName The last name to fill in the form
     */
    public static void fillI9Form(String inputFormPath, String outputFormPath, String firstName, String lastName) {
        File file = new File(inputFormPath);
        try (PDDocument document = Loader.loadPDF(file)) {
            
            PDAcroForm form = document.getDocumentCatalog().getAcroForm();
            
            if (form == null) {
                System.err.println("The form is not fillable or does not exist in this PDF document.");
                return;
            }
            
            // Fill the form fields based on the actual I-9 form field names
            PDField firstNameField = form.getField("First Name Given Name");
            if (firstNameField != null) {
                firstNameField.setValue(firstName);
                System.out.println("Successfully filled first name field: " + firstName);
            } else {
                System.err.println("First name field not found!");
            }
            
            PDField lastNameField = form.getField("Last Name (Family Name)");
            if (lastNameField != null) {
                lastNameField.setValue(lastName);
                System.out.println("Successfully filled last name field: " + lastName);
            } else {
                System.err.println("Last name field not found!");
            }
            
            // Save the filled document
            document.save(outputFormPath);
            System.out.println("Form filled and saved at: " + outputFormPath);
            
        } catch (IOException e) {
            System.err.println("Error filling form: " + e.getMessage());
            // Log the error
            System.err.println("Error details: " + e);
        }
    }
}
