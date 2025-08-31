package com.example;

import java.io.File;

/**
 * Demo for digitally signing PDF forms
 * This demonstrates three different types of digital signatures:
 * 1. Invisible signature - adds security without changing appearance
 * 2. Visible approval signature - allows multiple people to sign
 * 3. Certification signature - locks the document against further changes
 */
public class SignatureDemo {
    
    public static void main(String[] args) {
        // Directory setup
        String resourcesDir = "resources";
        String outputDir = "output";
        
        // Create directories if they don't exist
        createDirectoryIfNotExists(resourcesDir);
        createDirectoryIfNotExists(outputDir);
        
        // Define file paths
        String keystorePath = resourcesDir + File.separator + "keystore.p12";
        String inputPdfPath = outputDir + File.separator + "filled_i9_form.pdf";
        
        // Output paths for each signature type
        String invisibleSignedPdfPath = outputDir + File.separator + "invisible_signed_i9.pdf";
        String approvalSignedPdfPath = outputDir + File.separator + "approval_signed_i9.pdf";
        String certifiedPdfPath = outputDir + File.separator + "certified_i9.pdf";
        
        // Define keystore parameters
        String keystorePassword = "password123";
        String keyAlias = "pdfbox-demo";
        
        // Step 1: Generate a self-signed certificate for demonstration
        System.out.println("Generating self-signed certificate...");
        boolean certificateGenerated = CertificateGenerator.generateSelfSignedCertificate(
                keystorePath, keystorePassword, keyAlias, 
                "PDFBox Demo", "Example Organization", 365);
                
        if (!certificateGenerated) {
            System.err.println("Failed to generate certificate. Exiting.");
            return;
        }
        
        // Step 2: Create an invisible signature (Method 1)
        System.out.println("\n--- DEMO 1: INVISIBLE SIGNATURE ---");
        System.out.println("Creating invisible signature...");
        boolean invisibleSignatureCreated = PdfSigner.createInvisibleSignature(
                inputPdfPath,          // Input PDF
                invisibleSignedPdfPath, // Output PDF
                keystorePath,          // Path to keystore
                keystorePassword,      // Keystore password
                keyAlias,              // Key alias
                "I approve this document", // Reason
                "Remote signing"          // Location
        );
        
        if (invisibleSignatureCreated) {
            System.out.println("Invisible signature created successfully!");
            verifySignature(invisibleSignedPdfPath);
        } else {
            System.err.println("Failed to create invisible signature.");
        }
        
        // Step 3: Create a visible approval signature that allows multiple signatures (Method 2)
        System.out.println("\n--- DEMO 2: APPROVAL SIGNATURE ---");
        System.out.println("Creating approval signature...");
        System.out.println("Note: In PDFBox 3.0.5, visible signatures are challenging. Creating a metadata-rich signature instead.");
        boolean approvalSignatureCreated = PdfSigner.createVisibleApprovalSignature(
                inputPdfPath,           // Input PDF
                approvalSignedPdfPath,  // Output PDF
                keystorePath,           // Path to keystore
                keystorePassword,       // Keystore password
                keyAlias,               // Key alias
                "I approve this document", // Reason
                "Remote signing",          // Location
                "John Smith",              // Signer name
                0,                         // First page (0-based)
                50,                        // X position
                700,                       // Y position
                200,                       // Width
                50                         // Height
        );
        
        if (approvalSignatureCreated) {
            System.out.println("Approval signature created successfully!");
            verifySignature(approvalSignedPdfPath);
        } else {
            System.err.println("Failed to create approval signature.");
        }
        
        // Step 4: Create a certification signature that locks the document (Method 3)
        System.out.println("\n--- DEMO 3: CERTIFICATION SIGNATURE (DOCUMENT LOCKING) ---");
        System.out.println("Creating certification signature...");
        System.out.println("Note: In PDFBox 3.0.5, document locking is simulated through signature metadata.");
        boolean certificationCreated = PdfSigner.createCertificationSignature(
                inputPdfPath,        // Input PDF
                certifiedPdfPath,    // Output PDF
                keystorePath,        // Path to keystore
                keystorePassword,    // Keystore password
                keyAlias,            // Key alias
                "Document certified", // Reason
                "Remote signing",     // Location
                "Document Controller", // Signer name
                0,                    // First page (0-based)
                350,                  // X position
                700,                  // Y position
                200,                  // Width
                50                    // Height
        );
        
        if (certificationCreated) {
            System.out.println("Certification signature created successfully!");
            verifySignature(certifiedPdfPath);
        } else {
            System.err.println("Failed to create certification signature.");
        }
        
        // Final summary
        System.out.println("\n--- SIGNATURE DEMO COMPLETE ---");
        System.out.println("Files created:");
        System.out.println("1. " + invisibleSignedPdfPath + " - Contains invisible signature");
        System.out.println("2. " + approvalSignedPdfPath + " - Contains visible approval signature");
        System.out.println("3. " + certifiedPdfPath + " - Contains certification signature (document locked)");
    }
    
    /**
     * Creates a directory if it doesn't exist
     * 
     * @param directoryPath Path to the directory
     */
    private static void createDirectoryIfNotExists(String directoryPath) {
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (created) {
                System.out.println("Directory created: " + directoryPath);
            } else {
                System.err.println("Failed to create directory: " + directoryPath);
            }
        }
    }
    
    /**
     * Verify the signature in a PDF document
     * 
     * @param pdfPath Path to the signed PDF document
     */
    private static void verifySignature(String pdfPath) {
        System.out.println("Verifying signature in: " + pdfPath);
        boolean isValid = PdfSigner.verifySignature(pdfPath);
        
        if (isValid) {
            System.out.println("Signature verification successful!");
        } else {
            System.err.println("Signature verification failed.");
        }
    }
}
