package com.securepassword.lockbox_backend.service;

import java.util.List;

import com.securepassword.lockbox_backend.dto.PasswordEntryDto;

public interface PasswordEntryService {

	PasswordEntryDto createPasswordEntry(PasswordEntryDto passwordEntryDto);
	
	PasswordEntryDto getPasswordEntryById(Long id);
	
	List<PasswordEntryDto> getAllPasswordEntry();
	
    PasswordEntryDto updatePasswordEntry(Long id,PasswordEntryDto passwordEntryDto);
    
    void deletePasswordEntry(Long id);
}
