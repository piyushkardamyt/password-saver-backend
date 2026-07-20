package com.securepassword.lockbox_backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.securepassword.lockbox_backend.dto.PasswordEntryDto;
import com.securepassword.lockbox_backend.entity.PasswordEntry;
import com.securepassword.lockbox_backend.entity.UserPasswordEntry;
import com.securepassword.lockbox_backend.mapper.PasswordEntryMapper;
import com.securepassword.lockbox_backend.repository.PasswordEntryRepository;
import com.securepassword.lockbox_backend.repository.UserPasswordEntryRepository;

@Service
public class PasswordEntryServiceImpl implements PasswordEntryService {

	@Autowired
	private PasswordEntryRepository passwordEntryRepository;
	
	@Autowired
	private UserPasswordEntryRepository userPasswordEntryRepository;
	
	@Override
	public PasswordEntryDto createPasswordEntry(PasswordEntryDto passwordEntryDto) {
		
		passwordEntryDto.setId(null); // Ensure the ID is set to 0 for new entries
		
		PasswordEntry passwordEntry = PasswordEntryMapper.mapToEntity(passwordEntryDto);

        // B. Logged-in user ka email nikalna
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        // C. Database se us user ka pura data nikalna
        UserPasswordEntry currentUser = userPasswordEntryRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new RuntimeException("Logged in user nahi mila!"));

        // D. Password entry mein is user ko set kar dena (Foreign Key link karna)
        passwordEntry.setUserPasswordEntry(currentUser);

        // E. Database mein save karna
        PasswordEntry savedEntry = passwordEntryRepository.save(passwordEntry);

        // F. Save hone ke baad wapas Entity ko DTO mein badalkar return karna
        return PasswordEntryMapper.mapToDto(savedEntry);
		
	}

	@Override
	public PasswordEntryDto getPasswordEntryById(Long id) {
	PasswordEntry passwordEntry=passwordEntryRepository.findById(id).orElseThrow(() -> new RuntimeException("Password entry not found with id: " + id));
	
		return PasswordEntryMapper.mapToDto(passwordEntry);
	}

	@Override
	public List<PasswordEntryDto> getAllPasswordEntry() {
		
		// A. Logged-in user ka email nikalna
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        	System.out.println("current email="+currentEmail);
        // B. Repository se sirf is user ke passwords (Entities) nikalna
        List<PasswordEntry> userPasswords = passwordEntryRepository.findByUserPasswordEntryEmail(currentEmail);
        System.out.println("current userPasswords="+userPasswords);
        // C. Java Stream API ka use karke saari Entities ko ek-ek karke DTO mein convert karna
        return userPasswords.stream()
                .map((passwordEntity) -> PasswordEntryMapper.mapToDto(passwordEntity)) // Mapper ko call kiya
                .collect(Collectors.toList()); // Wapas List bana di
				
	}
	
	@Override
	public PasswordEntryDto updatePasswordEntry(Long id, PasswordEntryDto passwordEntryDto) {
	    
	    // 1. Logged-in user ka email nikalna
	    String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
	    System.out.println(currentEmail);

	    // 2. Database se purani entry find karna
	    PasswordEntry existingEntry = passwordEntryRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Password entry nahi mili id: " + id));
	    System.out.println(existingEntry);
	    // 3. 🚨 SECURITY CHECK (Sabse Zaroori): 
	    // Check karna ki database mein jo entry mili hai, kya wo usi user ki hai jo logged in hai?
	    if (!existingEntry.getUserPasswordEntry().getEmail().equals(currentEmail)) {
	        // Agar koi aur user kisi aur ka data update karne ki koshish kare toh error phek do
	        throw new RuntimeException("Unauthorized: Aap is entry ko update nahi kar sakte!");
	    }
	    
	    // 4. Naya data (jo DTO se aaya hai) purani entry mein set karna
	    existingEntry.setWebsite(passwordEntryDto.getWebsite());
	    existingEntry.setUsername(passwordEntryDto.getUsername());
	    existingEntry.setPassword(passwordEntryDto.getPassword());
	    
	    // 5. Database mein save karna
	    PasswordEntry updatedEntry = passwordEntryRepository.save(existingEntry);
	    
	    // 6. Entity ko wapas DTO mein convert karke Controller ko bhejna
	    return PasswordEntryMapper.mapToDto(updatedEntry);
	}
	
	@Override
	public void deletePasswordEntry(Long id) {
	    
	    // 1. Logged-in user ka email nikalna
	    String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();

	    // 2. Database se purani entry find karna
	    PasswordEntry existingEntry = passwordEntryRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Password entry nahi mili id: " + id));
	    
	    // 3. 🚨 SECURITY CHECK (Sabse Zaroori):
	    // Check karna ki kya yeh delete ki jane wali entry usi user ki hai jo logged in hai?
	    if (!existingEntry.getUserPasswordEntry().getEmail().equals(currentEmail)) {
	        throw new RuntimeException("Unauthorized: Aap kisi aur ki entry delete nahi kar sakte!");
	    }
	    
	    // 4. Entry securely delete karna
	    // Note: deleteById(id) ki jagah hum direct entity object pass kar rahe hain
	    passwordEntryRepository.deleteById(id);
	}

	
}
