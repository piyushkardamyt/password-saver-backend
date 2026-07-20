package com.securepassword.lockbox_backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.securepassword.lockbox_backend.dto.PasswordEntryDto;
import com.securepassword.lockbox_backend.service.PasswordEntryService;

//@CrossOrigin(origins = "${FRONTEND_URL}",allowedHeaders = "*",allowCredentials = "true")
@RestController
@RequestMapping("/api/password-entries")
public class PasswordEntryController {

	@Autowired
	private PasswordEntryService passwordEntryService;
	

	
	@PostMapping("/add-passwordEntry")
	public ResponseEntity<PasswordEntryDto> createPasswordEntry(@RequestBody PasswordEntryDto passwordEntryDto){
			
			PasswordEntryDto passwordEntryDto2=passwordEntryService.createPasswordEntry(passwordEntryDto);
			
			return new ResponseEntity<>(passwordEntryDto2,HttpStatus.CREATED);     	
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<PasswordEntryDto> getPasswordEntryById(@PathVariable Long id){
		System.out.println("This is getPassword controller");
		PasswordEntryDto passwordEntryDto = passwordEntryService.getPasswordEntryById(id);
		System.out.println("This is getPasswordEntryById="+passwordEntryDto);
		
		return new ResponseEntity<>(passwordEntryDto,HttpStatus.OK);
	}
	
	@GetMapping
	public ResponseEntity<List<PasswordEntryDto>> getAllPasswordEntries(){
		System.out.println("controller call ho gya");
		List<PasswordEntryDto> allPasswordEntry = passwordEntryService.getAllPasswordEntry();
		return new ResponseEntity<>(allPasswordEntry,HttpStatus.OK);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<PasswordEntryDto> updatePasswordEntry(@PathVariable Long id,@RequestBody PasswordEntryDto passwordEntryDto){
		
		PasswordEntryDto passwordEntryDto2=passwordEntryService.updatePasswordEntry(id, passwordEntryDto);
		return new ResponseEntity<>(passwordEntryDto2,HttpStatus.OK);
	}
	
	
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePasswordEntry(@PathVariable Long id){
		
		passwordEntryService.deletePasswordEntry(id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}
}
