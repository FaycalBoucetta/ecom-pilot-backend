package com.ecompilot.controller;

import com.ecompilot.security.JwtTokenProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
   
   private final AuthenticationManager authenticationManager;
   private final JwtTokenProvider tokenProvider;

   public AuthController(AuthenticationManager authenticationManager, JwtTokenProvider tokenProvider) {
       this.authenticationManager = authenticationManager;
       this.tokenProvider = tokenProvider;
   }

   @PostMapping("/login")
   public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
       Authentication authentication = authenticationManager.authenticate(
               new UsernamePasswordAuthenticationToken(credentials.get("email"), credentials.get("password")));

       SecurityContextHolder.getContext().setAuthentication(authentication);
       String jwt = tokenProvider.generateToken(authentication);

       Map<String, Object> response = Map.of(
           "token", jwt,
           "success", true,
           "user", Map.of(
               "email", credentials.get("email"),
               "role", "ADMIN"
           )
       );
       return ResponseEntity.ok(response);
   }
   
   @PostMapping("/register")
   public ResponseEntity<?> register() {
       return ResponseEntity.ok(Map.of("success", true, "message", "Registration logic template"));
   }

   @PostMapping("/change-password")
   public ResponseEntity<?> changePassword() {
       return ResponseEntity.ok(Map.of("success", true));
   }
}
