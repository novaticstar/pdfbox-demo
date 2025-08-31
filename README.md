# PDFBox Demo Project

This project demonstrates the use of Apache PDFBox to work with PDF documents in multiple ways:

1. Creating a new PDF document with "Hello World" text
2. Filling out form fields in an existing PDF document (IRS I-9 form)
3. Applying digital signatures to PDFs using three different approaches:
   - Invisible signatures (secure but not visible)
   - Visible approval signatures (allowing multiple signers)
   - Certification signatures (locking documents against changes)

## Prerequisites

- Java 11 or higher (required for PDFBox 3.0.x)
- Maven
- IRS I-9 form PDF (see below)

## Getting Started

1. Clone the repository
2. Download the IRS I-9 form from the USCIS website: https://www.uscis.gov/i-9
3. Save the downloaded PDF as `forms/i9-form.pdf` in the project directory
4. Build the project with Maven:

```
mvn clean package
```

5. Run the application:

```
mvn exec:java -Dexec.mainClass="com.example.App"
```

## Project Structure

- `HelloWorldPDF.java`: Creates a simple PDF with "Hello World" text
- `FormFiller.java`: Fills in form fields in the IRS I-9 form
- `ListFormFields.java`: Utility to list all fields in a PDF form
- `CertificateGenerator.java`: Creates self-signed certificates for demo purposes
- `PdfSigner.java`: Implements three different digital signature approaches
- `SignatureDemo.java`: Demonstrates all three signature approaches
- `App.java`: Main application that demonstrates all features

## Running the Demo

There are two main entry points:

1. Basic demo (creates PDF, fills forms, applies basic signature):
   ```
   mvn exec:java -Dexec.mainClass="com.example.App"
   ```

2. Enhanced signature demo (demonstrates all three signature types):
   ```
   mvn exec:java -Dexec.mainClass="com.example.SignatureDemo"
   ```

## Output Files

The output files will be created in the `output` directory:

- `hello_world.pdf`: A simple PDF with "Hello World" text
- `filled_i9_form.pdf`: The IRS I-9 form filled with a sample first and last name
- `signed_i9_form.pdf`: Basic signed version of the form
- `invisible_signed_i9.pdf`: Form with invisible signature
- `approval_signed_i9.pdf`: Form with visible approval signature
- `certified_i9.pdf`: Form with certification signature that locks the document

## Digital Signature Types

1. **Invisible Signature**:
   - Provides security without changing document appearance
   - Document integrity can be verified but signature isn't visible
   - Good for background security measures

2. **Approval Signature**:
   - In PDFBox 3.0.5, this implementation adds rich metadata showing approval status
   - Uses signature reason and location fields to indicate approval purpose
   - Good for approval workflows where multiple signatures are needed

3. **Certification Signature**:
   - In PDFBox 3.0.5, simulates document certification through metadata
   - Uses signature reason field to indicate certification status
   - Good for finalizing documents where no further changes should be allowed

### PDFBox 3.0.5 Limitations

PDFBox 3.0.5 has several changes in its signature API compared to earlier versions:

1. Visual signatures with appearance templates are not directly supported the same way as in earlier versions
2. The `setCertificationLevel` method is not directly available in PDFBox 3.0.5
3. The `setVisualSignatureRectangle` method is not available in the current API

Our implementation works around these limitations by:
- Using signature metadata to indicate certification status
- Using signature reason and location fields to distinguish signature types
- Focusing on the cryptographic aspects of signatures rather than visual appearance

For production applications requiring visual signatures with PDFBox 3.0.5, you would need to implement a custom solution using the available API methods.

## Notes

- The field names used in `FormFiller.java` might need to be adjusted based on the current version of the IRS I-9 form
- You can use the included `ListFormFields` class to identify field names:

  ```
  mvn exec:java -Dexec.mainClass="com.example.ListFormFields" -Dexec.args="forms/i9-form.pdf"
  ```

- All signatures use a self-signed certificate created at runtime for demonstration purposes
- In production environments, you would use properly issued certificates from a trusted Certificate Authority

## Maven Execution Commands

The project includes several Maven execution profiles for running different demos:

```
# Run the main app (creates PDF, fills form, basic signature)
mvn exec:java@run-app

# Run the Hello World PDF creator
mvn exec:java@run-hello-world

# List form fields in the I9 form
mvn exec:java@run-list-fields

# Fill the I9 form with sample data
mvn exec:java@run-form-filler

# Run the complete signature demo (all three types)
mvn exec:java@run-signature-demo
```

## Verifying Signatures

To verify the signatures in the generated PDF files, you can use Adobe Acrobat Reader:

1. Open the signed PDF file
2. Click on the signature panel (or View > Show/Hide > Navigation Panes > Signatures)
3. Right-click on the signature and select "Validate Signature"

Note that since we're using self-signed certificates generated at runtime, most PDF readers will show a warning that the signer's identity is unknown or not trusted. This is expected in a demo environment.

## Future Enhancements

For visual signatures in PDFBox 3.0.5, consider exploring:

1. The `PDVisibleSignDesigner` class for creating custom appearance templates
2. Custom implementation using PDFBox's annotation capabilities
3. Using PDFBox's `PDSignature` with a custom appearance stream
