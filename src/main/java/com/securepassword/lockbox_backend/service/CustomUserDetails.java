package com.securepassword.lockbox_backend.service;

import java.util.Collection;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.securepassword.lockbox_backend.entity.UserPasswordEntry;

public class CustomUserDetails implements UserDetails {

	private UserPasswordEntry userPasswordEntry;
	
	public CustomUserDetails(UserPasswordEntry userPasswordEntry) {
		this.userPasswordEntry=userPasswordEntry;
	}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// TODO Auto-generated method stub
		return Collections.singleton(new SimpleGrantedAuthority("USER"));
	}

	@Override
	public @Nullable String getPassword() {
		// TODO Auto-generated method stub
		return userPasswordEntry.getPassword();
	}

	@Override
	public String getUsername() {
		// TODO Auto-generated method stub
		return userPasswordEntry.getEmail();
	}
	
	

}
