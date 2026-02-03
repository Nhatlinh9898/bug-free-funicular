package com.embc.blockchain.core;

import lombok.Data;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;

@Data
public class Wallet {
    private String publicKey;
    private String privateKey;
    private double balance;

    public Wallet() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("EC");
            keyPairGenerator.initialize(new ECGenParameterSpec("secp256r1"));
            KeyPair keyPair = keyPairGenerator.generateKeyPair();

            PublicKey publicKey = keyPair.getPublic();
            PrivateKey privateKey = keyPair.getPrivate();

            this.publicKey = Base64.getEncoder().encodeToString(publicKey.getEncoded());
            this.privateKey = Base64.getEncoder().encodeToString(privateKey.getEncoded());
            this.balance = 0.0;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating wallet keys", e);
        }
    }

    public String signTransaction(Transaction transaction) {
        try {
            Signature signature = Signature.getInstance("SHA256withECDSA");
            signature.initSign(getPrivateKey());
            signature.update(transaction.getId().getBytes());
            byte[] signatureBytes = signature.sign();
            return Base64.getEncoder().encodeToString(signatureBytes);
        } catch (Exception e) {
            throw new RuntimeException("Error signing transaction", e);
        }
    }

    private PrivateKey getPrivateKey() {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(privateKey);
            return KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
        } catch (Exception e) {
            throw new RuntimeException("Error creating private key", e);
        }
    }

    public boolean verifyTransaction(Transaction transaction) {
        try {
            Signature signature = Signature.getInstance("SHA256withECDSA");
            signature.initVerify(getPublicKey());
            signature.update(transaction.getId().getBytes());
            byte[] signatureBytes = Base64.getDecoder().decode(transaction.getSignature());
            return signature.verify(signatureBytes);
        } catch (Exception e) {
            return false;
        }
    }

    private PublicKey getPublicKey() {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(publicKey);
            return KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(keyBytes));
        } catch (Exception e) {
            throw new RuntimeException("Error creating public key", e);
        }
    }
}
