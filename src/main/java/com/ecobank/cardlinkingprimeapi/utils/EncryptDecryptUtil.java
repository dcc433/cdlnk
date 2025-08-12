package com.ecobank.cardlinkingprimeapi.utils;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Base64;

public class EncryptDecryptUtil {

    // IMPORTANT: This must be EXACTLY 16 bytes (128 bits) for AES
    private static final String IV = "IV_VALUE_16_BYTE"; // 16 characters = 16 bytes
    private static final String SALT = "SALT_VALUE"; // Use a consistent salt
    private static final int ITERATION_COUNT = 65536;
    private static final int KEY_LENGTH = 128; // for AES-128

    public static String encryptString(String plainText, String key) throws Exception {
        try {
            System.out.println("Encrypting: " + plainText);
            System.out.println("Using key: " + key);
            
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKey = getSecretKey(key);
            
            // Ensure IV is exactly 16 bytes
            byte[] ivBytes = IV.getBytes(StandardCharsets.UTF_8);
            if (ivBytes.length != 16) {
                throw new IllegalArgumentException("IV must be exactly 16 bytes, got: " + ivBytes.length);
            }
            
            IvParameterSpec ivParams = new IvParameterSpec(ivBytes);

            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParams);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            String result = Base64.getEncoder().encodeToString(encrypted);
            System.out.println("Encrypted result: " + result);
            return result;
            
        } catch (Exception e) {
            System.err.println("Encryption error: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public static String decryptString(String cipherText, String key) throws Exception {
        try {
            System.out.println("Decrypting: " + cipherText);
            System.out.println("Using key: " + key);
            
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKey = getSecretKey(key);
            
            // Ensure IV is exactly 16 bytes
            byte[] ivBytes = IV.getBytes(StandardCharsets.UTF_8);
            if (ivBytes.length != 16) {
                throw new IllegalArgumentException("IV must be exactly 16 bytes, got: " + ivBytes.length);
            }
            
            IvParameterSpec ivParams = new IvParameterSpec(ivBytes);

            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParams);
            byte[] decodedBytes = Base64.getDecoder().decode(cipherText);
            byte[] decrypted = cipher.doFinal(decodedBytes);

            String result = new String(decrypted, StandardCharsets.UTF_8);
            System.out.println("Decrypted result: " + result);
            return result;
            
        } catch (Exception e) {
            System.err.println("Decryption error: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private static SecretKeySpec getSecretKey(String password) throws Exception {
        try {
            byte[] saltBytes = SALT.getBytes(StandardCharsets.UTF_8);
            System.out.println("Salt length: " + saltBytes.length + " bytes");
            System.out.println("Password: " + password);

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            KeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, ITERATION_COUNT, KEY_LENGTH);
            SecretKey tmp = factory.generateSecret(spec);

            SecretKeySpec keySpec = new SecretKeySpec(tmp.getEncoded(), "AES");
            System.out.println("Generated key length: " + keySpec.getEncoded().length + " bytes");
            
            return keySpec;
            
        } catch (Exception e) {
            System.err.println("Key generation error: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    // Test method to verify encryption/decryption works
    public static void testEncryption() {
        try {
            String testText = "Hello World Test!";
            String testKey = "MySecretKey12345";
            
            System.out.println("=== Testing Encryption/Decryption ===");
            String encrypted = encryptString(testText, testKey);
            String decrypted = decryptString(encrypted, testKey);
            
            System.out.println("Original: " + testText);
            System.out.println("Encrypted: " + encrypted);
            System.out.println("Decrypted: " + decrypted);
            System.out.println("Match: " + testText.equals(decrypted));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Main method for testing
    public static void main(String[] args) {
        testEncryption();
    }
}

// import javax.crypto.Cipher;
// import javax.crypto.spec.IvParameterSpec;
// import javax.crypto.spec.PBEKeySpec;
// import javax.crypto.spec.SecretKeySpec;

// import org.springframework.beans.factory.annotation.Value;

// import javax.crypto.SecretKeyFactory;
// import java.nio.charset.StandardCharsets;
// import java.security.spec.KeySpec;
// import java.util.Base64;

// public class EncryptDecryptUtil {
//     // MySecretIV123456 IV_VALUE_16_BYTE
//     private static final String IV = "IV_VALUE_16_BYTE";
//     private static final String SALT = "SALT_VALUE";
//     private static final String ALGORITHM = "AES";
//     private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
//     private static final String KEY_DERIVATION_ALGORITHM = "PBKDF2WithHmacSHA1";
//     private static final int ITERATION_COUNT = 65536;
//     private static final int KEY_LENGTH = 128; // 16 bytes * 8 bits/byte = 128 bits

    

//     public static String encryptString(String text, String keyString) throws Exception {
//         try {
//             Cipher cipher = Cipher.getInstance(TRANSFORMATION);
//             SecretKeySpec secretKey = deriveKey(keyString);
//             IvParameterSpec ivSpec = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));
            
//             cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
//             byte[] encryptedBytes = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
            
//             return Base64.getEncoder().encodeToString(encryptedBytes);
//         } catch (Exception e) {
//             throw new Exception("Error encrypting string: " + e.getMessage(), e);
//         }
//     }

//     public static String decryptString(String cipherText, String keyString) throws Exception {
//         try {
//             Cipher cipher = Cipher.getInstance(TRANSFORMATION);
//             SecretKeySpec secretKey = deriveKey(keyString);
//             IvParameterSpec ivSpec = new IvParameterSpec(IV.getBytes(StandardCharsets.UTF_8));
            
//             cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
//             byte[] decodedBytes = Base64.getDecoder().decode(cipherText);
//             byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            
//             return new String(decryptedBytes, StandardCharsets.UTF_8);
//         } catch (Exception e) {
//             throw new Exception("Error decrypting string: " + e.getMessage(), e);
//         }
//     }

//     private static SecretKeySpec deriveKey(String password) throws Exception {
//         try {
//             SecretKeyFactory factory = SecretKeyFactory.getInstance(KEY_DERIVATION_ALGORITHM);
//             KeySpec spec = new PBEKeySpec(
//                 password.toCharArray(), 
//                 SALT.getBytes(StandardCharsets.UTF_8), 
//                 ITERATION_COUNT, 
//                 KEY_LENGTH
//             );
//             byte[] key = factory.generateSecret(spec).getEncoded();
//             return new SecretKeySpec(key, ALGORITHM);
//         } catch (Exception e) {
//             throw new Exception("Error deriving key: " + e.getMessage(), e);
//         }
//     }

//     // Optional: Method to validate that IV is exactly 16 bytes
//     public static boolean isValidIV(String iv) {
//         return iv != null && iv.getBytes(StandardCharsets.UTF_8).length == 16;
//     }

//     // Optional: Method to validate encryption/decryption
//     public static boolean testEncryptionDecryption(String testText, String key) {
//         try {
//             String encrypted = encryptString(testText, key);
//             String decrypted = decryptString(encrypted, key);
//             return testText.equals(decrypted);
//         } catch (Exception e) {
//             System.err.println("Encryption/Decryption test failed: " + e.getMessage());
//             return false;
//         }
//     }
// }