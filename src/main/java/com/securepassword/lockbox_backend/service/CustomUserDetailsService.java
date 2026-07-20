package com.securepassword.lockbox_backend.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.securepassword.lockbox_backend.entity.UserPasswordEntry;
import com.securepassword.lockbox_backend.repository.UserPasswordEntryRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {
		
	@Autowired
	private UserPasswordEntryRepository userPasswordEntryRepository;
	
//	public UserPasswordEntry getUserByEmail(String email) {
//		return userPasswordEntryRepository.findByEmail(email);
//	}
	

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

		UserPasswordEntry userPasswordEntry = userPasswordEntryRepository.findByEmail(email)
	            .orElseThrow(() -> new UsernameNotFoundException("This user does not exist in the database: " + email));
		
		return new CustomUserDetails(userPasswordEntry);
	}
}
