package com.timeplanner.config;

import com.timeplanner.model.User;
import com.timeplanner.repository.UserRepositoryInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ApplicationConfig
{
    @Autowired
    private UserRepositoryInterface userRepository;

    @Bean
    public UserDetailsService userDetailsService()
    {
        return userId -> {
            User user=userRepository.getUserById(Long.parseLong(userId));
            if (user==null) throw new UsernameNotFoundException("User not found with id: "+userId);
            return org.springframework.security.core.userdetails.User.builder()
                    .username(String.valueOf(user.getId()))
                    .password(user.getPassword())
                    .roles(user.getRole())
                    .build();
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }
}
