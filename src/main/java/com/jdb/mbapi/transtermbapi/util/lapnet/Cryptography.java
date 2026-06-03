package com.jdb.mbapi.transtermbapi.util.lapnet;

import javax.xml.bind.DatatypeConverter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

public class Cryptography {
    public static PublicKey loadPublicKeyFromFile(String path)
            throws NoSuchAlgorithmException, InvalidKeySpecException, IOException {
        String keyStr = new String(Files.readAllBytes(Paths.get(path, new String[0])), StandardCharsets.UTF_8);

        keyStr = keyStr.replace("-----BEGIN PUBLIC KEY-----", "").replaceAll("\r", "").replaceAll("\n", "")
                .replace("-----END PUBLIC KEY-----", "");
        byte[] keyEncoded = DatatypeConverter.parseBase64Binary(keyStr);
        return loadPublicKey(keyEncoded);
    }

    public static PublicKey loadPublicKey(byte[] key) throws NoSuchAlgorithmException, InvalidKeySpecException {
        if (key == null)
            return null;
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(key));
    }

    public static PrivateKey loadPrivateKeyFromFile(String path)
            throws NoSuchAlgorithmException, InvalidKeySpecException, IOException {
        String keyStr = new String(Files.readAllBytes(Paths.get(path, new String[0])), StandardCharsets.UTF_8);

       // System.out.println(keyStr);
        
        keyStr = keyStr.replace("-----BEGIN PRIVATE KEY-----", "").replaceAll("\r", "").replaceAll("\n", "")
                .replace("-----END PRIVATE KEY-----", "");
        byte[] keyEncoded = DatatypeConverter.parseBase64Binary(keyStr);
        return loadPrivateKey(keyEncoded);
    }

    public static PrivateKey loadPrivateKey(byte[] key) throws NoSuchAlgorithmException, InvalidKeySpecException {
        if (key == null)
            return null;
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(key));
    }

    public static byte[] rsaSign(byte[] data, PrivateKey privateKey)
            throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(privateKey);
        signer.update(data);
        return signer.sign();
    }

    public static String rsaSignToHex(String data, PrivateKey privateKey)
            throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        byte[] signature = rsaSign(data.getBytes(), privateKey);
        return DatatypeConverter.printHexBinary(signature);
    }

    public static boolean rsaVerify(byte[] data, byte[] signature, PublicKey publicKey)
            throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initVerify(publicKey);
        signer.update(data);
        return signer.verify(signature);
    }

    public static boolean rsaVerify(String data, String signatureHex, PublicKey publicKey)
            throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        return rsaVerify(data.getBytes(), DatatypeConverter.parseHexBinary(signatureHex), publicKey);
    }
}
