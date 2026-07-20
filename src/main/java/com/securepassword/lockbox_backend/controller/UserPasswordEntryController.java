package com.securepassword.lockbox_backend.controller;


import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.securepassword.lockbox_backend.dto.LoginRequest;
import com.securepassword.lockbox_backend.dto.RegisterRequest;

import com.securepassword.lockbox_backend.repository.UserPasswordEntryRepository;
import com.securepassword.lockbox_backend.service.AuthService;
import com.securepassword.lockbox_backend.service.CustomUserDetailsService;
import com.securepassword.lockbox_backend.service.UserService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/user")
//@CrossOrigin(origins = "${FRONTEND_URL}",allowedHeaders = "*")
public class UserPasswordEntryController {

	@Autowired
	private CustomUserDetailsService userPasswordEntryService;
	
	@Autowired
	private UserPasswordEntryRepository userPasswordEntryRepository;
	
	@Autowired
	private AuthenticationManager authenticationManager;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private AuthService authService;
	
//	@GetMapping("/email/{email}")
//	public ResponseEntity<UserPasswordEntry> getUserByEmail(@PathVariable String email){
		
//	UserPasswordEntry userPasswordEntry=userPasswordEntryService.getUserByEmail(email);
//	
//			if(userPasswordEntry!=null) {
//				return new ResponseEntity<>(userPasswordEntry,HttpStatus.OK);
//			}
//			else {
//				return new ResponseEntity<>(userPasswordEntry,HttpStatus.NOT_FOUND);
//			}
//	}
	
		@GetMapping("/dashboard")
		public ResponseEntity<String> getDashboard(){
			return ResponseEntity.ok("Welcome to dashboard");
		}
	
	@PostMapping("/register")
	public ResponseEntity<String> userPasswordEntryRegister(@RequestBody RegisterRequest registerRequest){
				try {
				String responseMessage=userService.registerNewUser(registerRequest);
				return ResponseEntity.ok(responseMessage);
				} catch (RuntimeException e) {
					return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
					
				}catch (Exception e) {
					return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Kuch galat hua. Kripya firse koshish karein.");
				}
	}
	
	@PostMapping("/login")
public ResponseEntity<Map<String, String>> loginUser(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        
        Map<String, String> response = new HashMap<>();

        try {
            // 1. React se aaye Email aur Password ko Spring Security ke Token mein convert karna
            UsernamePasswordAuthenticationToken authToken = 
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword());

            // 2. Database mein check karna ki credentials sahi hain ya nahi
            Authentication authentication = authenticationManager.authenticate(authToken);

            // 3. Naya Security Context banana aur usme authenticated user ko set karna
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            // 4. 🔥 SABSE ZAROORI (Spring Boot 3): Is context ko Session mein save karna 
            // Taki agli baar jab React request bheje, toh Spring use pehchan le
            HttpSession session = request.getSession(true); // true = Naya session banao
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

            // 5. Success response bhejna
            response.put("message", "Login Successful!");
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            // Agar Password ya Email galat hua
            response.put("error", "Galat Email ya Password!");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        } catch (Exception e) {
            // Agar koi aur server error aayi
            response.put("error", "Server error, kripya thodi der baad try karein.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
	
	@PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logoutUser(HttpServletRequest request, HttpServletResponse response) {
        
        Map<String, String> responseBody = new HashMap<>();

        try {
            // 1. Current Session ko nikalna aur destroy (invalidate) karna
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }

            // 2. Spring Security ke Context ko clear karna (Taki user un-authenticate ho jaye)
            SecurityContextHolder.clearContext();

            // 3. Browser se JSESSIONID cookie ko manually delete karna
            Cookie cookie = new Cookie("JSESSIONID", null); // Value null set ki
            cookie.setPath("/");                            // Pure project ke liye path
            cookie.setHttpOnly(true);                       // Security ke liye
            cookie.setMaxAge(0);                            // MaxAge 0 ka matlab hai cookie delete kar do
            response.addCookie(cookie);

            // 4. Success Response bhejna
            responseBody.put("message", "Aap successfully logout ho gaye hain!");
            return ResponseEntity.ok(responseBody);

        } catch (Exception e) {
            // Agar koi error aaye
            responseBody.put("error", "Logout failed: Server mein kuch problem aayi.");
            return ResponseEntity.internalServerError().body(responseBody);
        }
    }
}
