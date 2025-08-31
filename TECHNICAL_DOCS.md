# PDFBox Demo Technical Documentation

This document provides technical details on the implementation of the PDFBox Demo project, focusing on the digital signature functionality and the adaptations made for PDFBox 3.0.5.

## Project Architecture

The project is structured with separate classes for each major functionality:

- **App.java**: Main entry point and demo orchestrator
- **HelloWorldPDF.java**: Simple PDF creation example
- **ListFormFields.java**: Utility to list form fields
- **FormFiller.java**: PDF form filling implementation
- **CertificateGenerator.java**: Creates self-signed certificates for demos
- **PdfSigner.java**: Implements different digital signature approaches
- **SignatureDemo.java**: Demonstrates the signature functionality

## Key Concepts

### PDF Creation

`HelloWorldPDF.java` demonstrates the creation of PDF documents from scratch using:
- `PDDocument` for the document container
- `PDPage` for individual pages
- `PDPageContentStream` for adding content to pages
- Basic text and positioning operations

### Form Filling

`FormFiller.java` demonstrates filling form fields in existing PDFs:
- Uses `PDAcroForm` to access the form structure
- Retrieves form fields by name
- Sets values in text fields
- Handles field formatting and appearance generation

### Digital Signatures

`PdfSigner.java` implements three signature approaches:

1. **Invisible Signatures**:
   - Uses `PDSignature` with standard attributes
   - Implements `SignatureInterface` to provide the PKCS#7 signature
   - No visible appearance on the document

2. **Approval Signatures**:
   - Uses `PDSignature` with approval-specific metadata
   - Sets signature reason and location fields to indicate purpose
   - Allows for multiple signatures on the same document

3. **Certification Signatures**:
   - Uses `PDSignature` with certification-specific metadata
   - Sets signature reason to indicate certification status
   - Simulates document locking via metadata

## PDFBox 3.0.5 Signature Implementation

### Key Classes

- **PDSignature**: Represents the signature dictionary in the PDF
- **SignatureOptions**: Provides options for the signature process
- **SignatureInterface**: Interface for providing the actual signature bytes

### Implementation Details

The `PdfSigner` class implements `SignatureInterface` to provide custom signature creation:

```java
public class PdfSigner implements SignatureInterface {
    private PrivateKey privateKey;
    private Certificate[] certificateChain;
    
    @Override
    public byte[] sign(InputStream content) throws IOException {
        try {
            CMSSignedDataGenerator gen = new CMSSignedDataGenerator();
            ContentSigner sha256Signer = new JcaContentSignerBuilder("SHA256withRSA")
                    .setProvider(BouncyCastleProvider.PROVIDER_NAME)
                    .build(privateKey);
            
            gen.addSignerInfoGenerator(
                    new JcaSignerInfoGeneratorBuilder(
                            new JcaDigestCalculatorProviderBuilder()
                                .setProvider(BouncyCastleProvider.PROVIDER_NAME)
                                .build())
                    .build(sha256Signer, (X509Certificate) certificateChain[0]));
            
            gen.addCertificates(
                    new JcaCertStore(Arrays.asList(certificateChain)));
            
            CMSProcessableInputStream msg = new CMSProcessableInputStream(content);
            CMSSignedData signedData = gen.generate(msg, false);
            return signedData.getEncoded();
        } catch (Exception e) {
            throw new IOException(e);
        }
    }
    
    // Signature methods for different signature types
    // ...
}
```

### PDFBox 3.0.5 Adaptations

PDFBox 3.0.5 has several API changes compared to earlier versions:

1. **Visual Signature Changes**:
   - The `SignatureOptions.setVisualSignatureRectangle` method is not available
   - Creating visual signatures requires different approaches than in earlier versions

2. **Certification Level**:
   - The `PDSignature.setCertificationLevel` method is not available
   - Certification status is simulated through metadata

Our implementation works around these limitations by:
- Using signature metadata (reason, location) to indicate the signature purpose
- Focusing on the cryptographic aspects rather than visual appearance
- Documenting the limitations clearly in the code

## Security Considerations

### Certificate Handling

The demo uses a self-signed certificate created at runtime:
- `CertificateGenerator.java` creates a temporary keystore with a self-signed certificate
- In production, you would use properly issued certificates from a trusted CA
- The temporary certificate is suitable only for demonstration purposes

### Signature Security

The implementation uses industry-standard approaches:
- SHA-256 with RSA for the signature algorithm
- Standard PKCS#7 signature format
- BouncyCastle as the cryptography provider

## Extending the Project

### Adding New Signature Types

To add a new signature type:

1. Add a new method to `PdfSigner.java` similar to existing methods
2. Configure the `PDSignature` object with appropriate metadata
3. Add the demonstration to `SignatureDemo.java`

### Implementing Visual Signatures in PDFBox 3.0.5

For visual signatures in PDFBox 3.0.5:

1. Explore the `PDVisibleSignDesigner` class
2. Create a custom appearance stream using PDFBox's annotation capabilities
3. Use the `ByteArrayInputStream` approach demonstrated in earlier PDFBox versions

Example approach:

```java
// This is conceptual code and would need adaptation for PDFBox 3.0.5
PDRectangle rect = new PDRectangle(100, 100, 200, 50);
PDAnnotationWidget widget = new PDAnnotationWidget();
widget.setRectangle(rect);
// Configure appearance stream
// Add to page annotations
```

## Testing the Signatures

To verify the signatures:

1. Open the signed PDF in Adobe Acrobat Reader
2. Navigate to View > Show/Hide > Navigation Panes > Signatures
3. The signatures should be listed in the signatures panel
4. Right-click and select "Validate Signature"
5. Since we're using a self-signed certificate, it will show as not trusted

## References

- [Apache PDFBox Documentation](https://pdfbox.apache.org/documentation.html)
- [PDFBox API Reference](https://pdfbox.apache.org/docs/3.0.5/javadocs/index.html)
- [PDF Digital Signatures Specification](https://www.adobe.com/devnet-docs/etk_deprecated/tools/DigSig/Acrobat_DigitalSignatures_in_PDF.pdf)
- [BouncyCastle Documentation](https://www.bouncycastle.org/documentation.html)
