package com.securepassword.lockbox_backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.securepassword.lockbox_backend.dto.LoginRequest;

@Service
public class AuthService {

	@Autowired
	private AuthenticationManager authenticationManager;
	
	public Authentication authenticateUser(LoginRequest loginRequest) {
		try {
			
			UsernamePasswordAuthenticationToken loginToken=new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword());
            // 1. Spring Security ko Username aur Password check karne ke liye dena
            Authentication authentication = authenticationManager.authenticate(loginToken);

            // 2. Agar login pass ho gaya toh use Security Context mein set karna (Bina JWT ke session ke liye)
            SecurityContextHolder.getContext().setAuthentication(authentication);

            return authentication;
            
            
           

        } catch (BadCredentialsException e) {
            // Agar password ya username galat hua toh error fekna
            throw new RuntimeException("Galat Username ya Password!");
            
        }
    }
	
}


