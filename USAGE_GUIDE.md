# PDFBox Demo Usage Guide

This guide provides detailed instructions on how to use the PDFBox Demo project, including running the demos and understanding the outputs.

## Quick Start

1. Clone the repository and navigate to the project directory:

```
git clone <repository-url>
cd pdfbox-demo
```

2. Download the I-9 form from the USCIS website and save it to the `forms` directory:
   - Visit: https://www.uscis.gov/i-9
   - Save as: `forms/i9-form.pdf`

3. Build the project:

```
mvn clean package
```

4. Run one of the demos (see examples below).

## Running Demos

### Main Application Demo

```
mvn exec:java@run-app
```

This runs `App.java` which demonstrates:
- Creating a "Hello World" PDF
- Filling an I-9 form with sample data
- Applying a basic signature to the form

### Hello World PDF Demo

```
mvn exec:java@run-hello-world
```

Creates a simple PDF with "Hello World" text in the `output` directory.

### List Form Fields Demo

```
mvn exec:java@run-list-fields
```

Lists all form fields in the I-9 PDF form, showing field names and types to help with form filling.

### Form Filling Demo

```
mvn exec:java@run-form-filler
```

Fills the I-9 form with sample data and saves the result as `output/filled_i9_form.pdf`.

### Signature Demo

```
mvn exec:java@run-signature-demo
```

Demonstrates three different signature approaches:
1. Invisible signature
2. Approval signature
3. Certification signature

## Understanding the Outputs

### Hello World PDF (`output/hello_world.pdf`)

A simple PDF document with "Hello World" text demonstrating basic PDF creation.

### Filled Form (`output/filled_i9_form.pdf`)

The I-9 form filled with sample first and last name data. This demonstrates form filling capabilities.

### Invisible Signature (`output/invisible_signed_i9.pdf`)

A PDF with an invisible digital signature that:
- Does not change the visual appearance of the document
- Adds cryptographic protection to verify the document hasn't been altered
- Includes metadata about the signer

To verify: Open in Adobe Reader, view the Signatures panel, and validate the signature.

### Approval Signature (`output/approval_signed_i9.pdf`)

A PDF with an approval signature that:
- Adds metadata indicating approval purpose
- Sets the signature reason as "Document Approval"
- Sets the signature location as "Approval Department"
- Allows for multiple signatures to be added later

### Certification Signature (`output/certified_i9.pdf`)

A PDF with a certification signature that:
- Simulates document certification/locking
- Sets the signature reason as "Document Certification"
- Sets the signature location as "Security Department"
- Represents a final, certified version of the document

## Using the Generated PDFs

### For Testing and Validation

1. Open the signed PDFs in Adobe Acrobat Reader
2. Navigate to View > Show/Hide > Navigation Panes > Signatures
3. You should see the signature(s) listed
4. Right-click on a signature and select "Validate Signature"
5. Note that the signature will show as "unknown signer" since we're using a self-signed certificate

### For Development Reference

The generated PDFs serve as examples for:
- How to create new PDFs programmatically
- How to fill PDF forms with data
- How to apply different types of signatures to PDFs
- How signature metadata can be used to indicate document status

## Troubleshooting

### Common Issues

1. **"File not found" for I-9 form**
   - Ensure you've downloaded the I-9 form and placed it in the `forms` directory
   - Check that the filename exactly matches `i9-form.pdf`

2. **Form fields not filling correctly**
   - Use the `ListFormFields` demo to check the actual field names
   - Update `FormFiller.java` with the correct field names

3. **Signature validation fails**
   - This is expected with self-signed certificates in a demo environment
   - For production use, you would need a trusted certificate

4. **Build failures**
   - Ensure you have Java 11 or higher installed
   - Check that all dependencies in pom.xml are accessible

### Getting Additional Help

If you encounter issues not covered here, please:
1. Check the source code comments for detailed explanations
2. Review the PDFBox documentation at https://pdfbox.apache.org/
3. Submit an issue on the repository with detailed information about your problem
