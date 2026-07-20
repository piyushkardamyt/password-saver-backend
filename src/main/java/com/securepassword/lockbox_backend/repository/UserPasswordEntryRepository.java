package com.securepassword.lockbox_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.securepassword.lockbox_backend.entity.UserPasswordEntry;

import java.util.Optional;


@Repository
public interface UserPasswordEntryRepository extends JpaRepository<UserPasswordEntry,Long> {
	
//	@Query("SELECT u FROM password_entry u where u.email=:email")
//	UserPasswordEntry findByEmail(@Param("email") String email);
//		
	Optional<UserPasswordEntry> findByEmail(String email);
	
	boolean existsByEmail(String email);
	
	
}
