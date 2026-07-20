package com.securepassword.lockbox_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PasswordEntryDto {

	private Long id;
	private String website;
	private String username;
	private String password;
	
	
	
}
