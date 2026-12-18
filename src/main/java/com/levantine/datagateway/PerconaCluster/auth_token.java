package com.levantine.datagateway.PerconaCluster;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;
import java.util.HexFormat;

@Entity
public class auth_token {
    private static final SecureRandom RANDOM = new SecureRandom();

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int id;

    // Only the SHA-256 of a token is stored, never the token itself. Unique,
    // so a lookup can never match two rows (duplicate rows used to turn every
    // protected endpoint into a NonUniqueResultException 500).
    @JsonIgnore
    @Column(name = "token_hash", unique = true, length = 64)
    private String tokenHash;

    // Who the token was issued to, e.g. "thisper-service@levantine.io".
    @Column(name = "label")
    private String label;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "last_accessed")
    private Date lastAccessed;

    // 256 random bits, URL-safe base64 (43 chars). Tokens used to be a UUIDv3
    // of the requester's email plus a salt that sits in this public repo, so
    // anyone could compute anyone's token; now they can't be derived at all.
    public static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // Lowercase hex SHA-256. A fast hash is fine here: the input is 256 random
    // bits, so there is nothing to brute-force (slow hashes like Argon2 are
    // for human-chosen passwords).
    public static String hashify(String token) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public String getLabel() {
        return label;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public Date getLastAccessed() {
        return lastAccessed;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setTokenHash(String token) throws NoSuchAlgorithmException {
        this.tokenHash = hashify(token);
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public void setLastAccessed(Date lastAccessed) {
        this.lastAccessed = lastAccessed;
    }
}
