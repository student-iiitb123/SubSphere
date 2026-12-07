package com.subsphere.subsphere.security;

import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

   private final UserRepository userRepository;

           public CustomUserDetailsService(UserRepository userRepository){
            this.userRepository = userRepository;
           }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Optional<User> user = userRepository.findByemail(username);

        // 2. Throw UsernameNotFoundException if not found
        if(!user.isPresent()){
            throw new UsernameNotFoundException("user is not found of this email");
        }

        // 3. Return CustomUserDetails object
        return  new CustomUserDetails(user.get());
    }



}
