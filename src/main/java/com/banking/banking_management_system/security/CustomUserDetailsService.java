package com.banking.banking_management_system.security;

import com.banking.banking_management_system.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
//assume login is happening by entering email and password
// whenevr, there is login, load user by UserName(here email is used as Username) method of User Details interface is called to check the login credidentials
//SO to we need to check if any user by given Username exists and then return it the password not as User Entity but as User Details because
// that is the language which spring security understands
// once we send it, spring security check it
//note we save the hashed version of the password and spring security checks the same convert the inputted password into the hashed version using
//whatevr hashing method is used
@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    public  CustomUserDetailsService(UserRepository userRepository){
        this.userRepository=userRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .map(user->org.springframework.security.core.userdetails.User//if user exists map it to UserDetails
                        .withUsername(user.getEmail())//we are using email as username
                        .password(user.getPassword())
                        .roles(user.getRole().name())
                        .build())
                        .orElseThrow(()-> new UsernameNotFoundException("User not found with email :"+ email));


    }


}
