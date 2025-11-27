package com.example.training.security;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.training.entity.User;
import com.example.training.repository.UserRepository;

@Service
@Primary
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
	    User user = userRepository.findByUsername(username)
	            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

	    // Check if the password matches the stored hash
	    return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), new ArrayList<>());
	}
	 // 🔍 Add this to verify user loading
   /* @PostConstruct
    public void init() {
        try {
            UserDetails user = loadUserByUsername("john");
            System.out.println("✅ Loaded user at startup: " + user.getUsername());
        } catch (Exception e) {
            System.err.println("❌ Failed to load user 'john':");
            e.printStackTrace();
        }
}*/
}