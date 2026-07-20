package com.securepassword.lockbox_backend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.securepassword.lockbox_backend.dto.RegisterRequest;
import com.securepassword.lockbox_backend.entity.UserPasswordEntry;
import com.securepassword.lockbox_backend.repository.UserPasswordEntryRepository;

@Service
public class UserService {

	private final PasswordEncoder passwordEncoder;
	private final UserPasswordEntryRepository userPasswordEntryRepository;
	
	public UserService(PasswordEncoder passwordEncoder,UserPasswordEntryRepository userPasswordEntryRepository) {
		this.passwordEncoder=passwordEncoder;
		this.userPasswordEntryRepository=userPasswordEntryRepository;
	}
	
	public UserPasswordEntry addUser(UserPasswordEntry userPasswordEntry) {
		return userPasswordEntryRepository.save(userPasswordEntry);
	}
	
	public String registerNewUser(RegisterRequest request) {
		if(userPasswordEntryRepository.existsByEmail(request.getEmail())) {
			throw new RuntimeException("username already Taken");
		}
		
		UserPasswordEntry newUser=new UserPasswordEntry();
		newUser.setName(request.getName());
		newUser.setEmail(request.getEmail());
		
		newUser.setPassword(passwordEncoder.encode(request.getPassword()));
		
		userPasswordEntryRepository.save(newUser);
		
		return "User Registration Successfull!";
		
	}
		
}
