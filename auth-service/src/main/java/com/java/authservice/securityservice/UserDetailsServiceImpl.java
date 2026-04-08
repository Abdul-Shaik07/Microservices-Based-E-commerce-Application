package com.java.authservice.securityservice;
import com.java.authservice.model.UserEntity;
import com.java.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class   UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity userEntity = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("username not found"));
//        if(byUserName == null) {
//            throw new UsernameNotFoundException("username is not found");
//        }
        return new User(userEntity.getUsername(), userEntity.getPassword(),
                Collections.singleton(new SimpleGrantedAuthority("ROLE_" +userEntity.getRole())));
    }
}
