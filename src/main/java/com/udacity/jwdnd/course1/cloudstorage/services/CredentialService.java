package com.udacity.jwdnd.course1.cloudstorage.services;

import com.udacity.jwdnd.course1.cloudstorage.mapper.CredentialMapper;
import com.udacity.jwdnd.course1.cloudstorage.model.Credential;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

@Service
public class CredentialService {

    private final CredentialMapper credentialMapper;
    private final EncryptionService encryptionService;

    public CredentialService(CredentialMapper credentialMapper, EncryptionService encryptionService) {
        this.credentialMapper = credentialMapper;
        this.encryptionService = encryptionService;
    }

    public List<Credential> getCredentialsByUserId(Integer userId) {
        List<Credential> credentials = credentialMapper.getCredentialsByUserId(userId);
        for (Credential credential : credentials) {
            credential.setDecryptedPassword(encryptionService.decryptValue(credential.getPassword(), credential.getKey()));
        }
        return credentials;
    }

    public Credential getCredentialById(Integer credentialId) {
        Credential credential = credentialMapper.getCredentialById(credentialId);
        if (credential != null) {
            credential.setDecryptedPassword(encryptionService.decryptValue(credential.getPassword(), credential.getKey()));
        }
        return credential;
    }

    public boolean saveCredential(Credential credential, Integer userId) {
        credential.setUserId(userId);

        if (credential.getCredentialId() == null) {
            String key = generateEncodedKey();
            credential.setKey(key);
            credential.setPassword(encryptionService.encryptValue(credential.getPassword(), key));
            return credentialMapper.insertCredential(credential) > 0;
        }

        Credential existingCredential = credentialMapper.getCredentialById(credential.getCredentialId());
        if (existingCredential == null || !existingCredential.getUserId().equals(userId)) {
            return false;
        }

        String key = existingCredential.getKey();
        credential.setKey(key);
        credential.setPassword(encryptionService.encryptValue(credential.getPassword(), key));
        return credentialMapper.updateCredential(credential) > 0;
    }

    public boolean deleteCredential(Integer credentialId, Integer userId) {
        return credentialMapper.deleteCredential(credentialId, userId) > 0;
    }

    private String generateEncodedKey() {
        SecureRandom random = new SecureRandom();
        byte[] keyBytes = new byte[16];
        random.nextBytes(keyBytes);
        return Base64.getEncoder().encodeToString(keyBytes);
    }
}
