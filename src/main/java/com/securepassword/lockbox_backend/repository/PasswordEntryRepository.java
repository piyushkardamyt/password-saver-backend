package com.securepassword.lockbox_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.securepassword.lockbox_backend.entity.PasswordEntry;

@Repository
public interface PasswordEntryRepository extends JpaRepository<PasswordEntry,Long> {
		
	
	@Query("SELECT p FROM PasswordEntry p WHERE p.userPasswordEntry.email = :email")
	List<PasswordEntry> findByUserPasswordEntryEmail(@Param("email") String email);
}
