package com.example;

import java.io.File;

/**
 * PDF Box Demo Application
 * - Creates a simple PDF with "Hello World" text
 * - Fills an IRS I-9 form with first and last name data
 * - Digitally signs the filled I-9 form
 * - Includes enhanced signature demo with three different approaches:
 *   1. Invisible signature - secure but not visible
 *   2. Visible approval signature - allows multiple signers
 *   3. Certification signature - locks document against changes
 * 
 * To run the enhanced signature demo, use: SignatureDemo.main(args)
 */
public class App 
{
    public static void main( String[] args )
    {
        System.out.println("Starting PDF Box Demo...");
        
        // Set output directory
        String outputDir = "output";
        File directory = new File(outputDir);
        if (!directory.exists()) {
            directory.mkdir();
        }
        
        // Set resources directory for certificates
        String resourcesDir = "resources";
        File resourcesDirectory = new File(resourcesDir);
        if (!resourcesDirectory.exists()) {
            resourcesDirectory.mkdir();
        }
        
        // Example 1: Create a simple PDF with Hello World text
        String helloWorldPdfPath = outputDir + File.separator + "hello_world.pdf";
        HelloWorldPDF.createHelloWorldPDF(helloWorldPdfPath);
        
        // Example 2: Fill an IRS I-9 form
        // Note: You'll need to download the I-9 form and place it in the project
        String i9FormPath = "forms/i9-form.pdf"; // Update this path if needed
        String filledFormPath = outputDir + File.separator + "filled_i9_form.pdf";
        FormFiller.fillI9Form(i9FormPath, filledFormPath, "John", "Doe");
        
        // Example 3: Digitally sign the filled form (basic signature)
        try {
            // Define keystore parameters
            String keystorePath = resourcesDir + File.separator + "keystore.p12";
            
            System.out.println("\nNote: This demo shows a basic signature example.");
            System.out.println("For advanced signature demos with three different approaches, run:");
            System.out.println("  mvn exec:java@run-signature-demo");
            String signedPdfPath = outputDir + File.separator + "signed_i9_form.pdf";
            String keystorePassword = "password123";
            String keyAlias = "pdfbox-demo";
            
            // Step 1: Generate a self-signed certificate for demonstration
            System.out.println("\nGenerating self-signed certificate...");
            boolean certificateGenerated = CertificateGenerator.generateSelfSignedCertificate(
                    keystorePath, keystorePassword, keyAlias,
                    "PDFBox Demo", "Example Organization", 365);
                    
            if (!certificateGenerated) {
                System.err.println("Failed to generate certificate. Skipping signature example.");
            } else {
                // Step 2: Sign the filled PDF form with an invisible signature
                System.out.println("Signing the filled I-9 form with an invisible signature...");
                PdfSigner.createInvisibleSignature(
                        filledFormPath,      // Input PDF (the filled form)
                        signedPdfPath,       // Output PDF (the signed form)
                        keystorePath,        // Path to keystore
                        keystorePassword,    // Keystore password
                        keyAlias,            // Key alias
                        "I approve this document", // Reason
                        "Remote signing"     // Location
                );
                
                // Step 3: Verify the signature
                System.out.println("Verifying the signature...");
                boolean isValid = PdfSigner.verifySignature(signedPdfPath);
                
                if (isValid) {
                    System.out.println("Signature verification successful!");
                } else {
                    System.err.println("Signature verification failed.");
                }
            }
        } catch (Exception e) {
            System.err.println("Error in digital signature demo: " + e.getMessage());
            System.err.println("Error details: " + e);
        }
        
        System.out.println("\nPDF Box Demo completed!");
        System.out.println("\nTo run the enhanced signature demo with three different signature types,");
        System.out.println("run the SignatureDemo class: 'java com.example.SignatureDemo'");
    }
}
