package com.timeplanner.config;

import com.timeplanner.model.User;
import com.timeplanner.repository.UserRepositoryInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Configuration
public class ApplicationConfig
{
    @Autowired
    private UserRepositoryInterface userRepository;

    @Bean
    public UserDetailsService userDetailsService()
    {
        return email -> {
            User user=userRepository.getUserByEmail(email);
            if (user==null) throw new UsernameNotFoundException("User not found with email: "+email);
            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getEmail())
                    .password(user.getPassword())
                    .roles(user.getRole())
                    .build();
        };
    }
}
