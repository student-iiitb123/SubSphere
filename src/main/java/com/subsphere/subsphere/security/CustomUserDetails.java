package com.subsphere.subsphere.security;

import com.subsphere.subsphere.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


public class CustomUserDetails implements UserDetails {
    private final User user;
    public  CustomUserDetails(User user){
        this.user = user;

    }

    public Long getId() {
        return user.getId();
    }


    @Override
    public String getUsername() {
       return user.getEmail();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        String role = user.getRole().name();
        String authority = "ROLE_" + role;
        GrantedAuthority grantedAuthority =
                new SimpleGrantedAuthority(authority);
        return List.of(grantedAuthority);
    }

    @Override
    public String getPassword() {
        return user.getPassword();

    }

    @Override
    public boolean isEnabled() {
        return user.isActive();
    }
    @Override
    public boolean isAccountNonExpired() {
        return  true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return  true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }


}
