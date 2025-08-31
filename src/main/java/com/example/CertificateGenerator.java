package com.example;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Date;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import java.security.Security;
import java.util.Calendar;

/**
 * Utility class for generating self-signed certificates and keystores for testing
 */
public class CertificateGenerator {
    
    /**
     * Generate a self-signed certificate and save it to a PKCS12 keystore file
     * 
     * @param keystorePath Path where the keystore file will be created
     * @param password Password for the keystore
     * @param keyAlias Alias for the key in the keystore
     * @param commonName Common Name (CN) for the certificate
     * @param organization Organization (O) for the certificate
     * @param validityDays Number of days the certificate will be valid
     * @return true if the keystore was created successfully, false otherwise
     */
    public static boolean generateSelfSignedCertificate(
            String keystorePath, String password, String keyAlias,
            String commonName, String organization, int validityDays) {
            
        try {
            // Add BouncyCastle as a security provider
            Security.addProvider(new BouncyCastleProvider());
            
            // Generate a key pair
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            KeyPair keyPair = keyPairGenerator.generateKeyPair();
            
            // Get current time minus 1 day (to avoid any possible timezone issues)
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DATE, -1);
            Date startDate = calendar.getTime();
            
            // Set the validity period
            calendar.add(Calendar.DATE, validityDays);
            Date endDate = calendar.getTime();
            
            // Generate a serial number
            BigInteger serialNumber = BigInteger.valueOf(new SecureRandom().nextLong()).abs();
            
            // Create the certificate issuer and subject names
            X500Name issuerName = new X500Name("CN=" + commonName + ", O=" + organization);
            X500Name subjectName = issuerName; // For self-signed, issuer = subject
            
            // Create the certificate builder
            SubjectPublicKeyInfo subjectPublicKeyInfo = SubjectPublicKeyInfo.getInstance(
                    keyPair.getPublic().getEncoded());
                    
            X509v3CertificateBuilder certificateBuilder = new X509v3CertificateBuilder(
                    issuerName,
                    serialNumber,
                    startDate,
                    endDate,
                    subjectName,
                    subjectPublicKeyInfo);
                    
            // Sign the certificate with the private key
            ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256WithRSA")
                    .setProvider(BouncyCastleProvider.PROVIDER_NAME)
                    .build(keyPair.getPrivate());
                    
            // Create the certificate
            X509Certificate certificate = new JcaX509CertificateConverter()
                    .setProvider(BouncyCastleProvider.PROVIDER_NAME)
                    .getCertificate(certificateBuilder.build(contentSigner));
                    
            // Create a PKCS12 keystore and add the certificate
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(null, null); // Initialize an empty keystore
            
            // Add the private key and certificate to the keystore
            keyStore.setKeyEntry(keyAlias, keyPair.getPrivate(), password.toCharArray(), 
                    new Certificate[] { certificate });
                    
            // Save the keystore to a file
            try (FileOutputStream fos = new FileOutputStream(keystorePath)) {
                keyStore.store(fos, password.toCharArray());
                System.out.println("Self-signed certificate and keystore created: " + keystorePath);
                return true;
            }
            
        } catch (NoSuchAlgorithmException | CertificateException | IOException | 
                OperatorCreationException | java.security.KeyStoreException e) {
            System.err.println("Error generating certificate: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
