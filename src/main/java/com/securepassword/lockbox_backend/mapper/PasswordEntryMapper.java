package com.securepassword.lockbox_backend.mapper;

import com.securepassword.lockbox_backend.dto.PasswordEntryDto;
import com.securepassword.lockbox_backend.entity.PasswordEntry;

public class PasswordEntryMapper {

public static PasswordEntryDto mapToDto(PasswordEntry passwordEntry) {
        
        return new PasswordEntryDto(
                passwordEntry.getId(),
                passwordEntry.getWebsite(),
                passwordEntry.getUsername(),
                passwordEntry.getPassword()
                // Yahan User bhejne ki zaroorat nahi hai
        );
    }
    
    // 2. DTO se Entity mein convert karna (Frontend se Database save karne ke liye)
    public static PasswordEntry mapToEntity(PasswordEntryDto passwordEntryDto) {
        
        // Constructor ki jagah Setters ka use karna zyada safe hai
        PasswordEntry passwordEntry = new PasswordEntry();
        passwordEntry.setId(passwordEntryDto.getId());
        passwordEntry.setWebsite(passwordEntryDto.getWebsite());
        passwordEntry.setUsername(passwordEntryDto.getUsername());
        passwordEntry.setPassword(passwordEntryDto.getPassword());
        
        // 🔥 NOTE: Hum yahan 'userPasswordEntry' set NAHI kar rahe hain.
        // Woh kaam hamari 'PasswordEntryService' karegi user ko save karne se pehle!
        
        return passwordEntry;
    }
}
