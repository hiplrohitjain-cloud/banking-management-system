package com.rohit.banking.service;

import com.rohit.banking.dto.AuthResponseDTO;
import com.rohit.banking.dto.LoginRequestDTO;
import com.rohit.banking.dto.RegisterRequestDTO;
import com.rohit.banking.entity.Customer;
import com.rohit.banking.entity.User;
import com.rohit.banking.enums.Role;
import com.rohit.banking.repository.CustomerRepository;
import com.rohit.banking.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO requestDTO) {

        if(userRepository.existsByEmail(requestDTO.getEmail())) {
            throw new IllegalArgumentException("User already registered with this email.");
        }

        Customer customer = new Customer();
        customer.setFullName(requestDTO.getFullName());
        customer.setPhone(requestDTO.getPhone());
        customer.setEmail(requestDTO.getEmail());

        Customer savedCustomer = customerRepository.save(customer);

        User user = new User();
        user.setEmail(requestDTO.getEmail());
        user.setPassword(passwordEncoder.encode(requestDTO.getPassword()));
        user.setRole(Role.ROLE_CUSTOMER);
        user.setEnabled(true);
        user.setCustomer(savedCustomer);

        User savedUser = userRepository.save(user);

        String token =  jwtService.generateToken(savedUser.getEmail());

        return new AuthResponseDTO(
                token,
                "Bearer",
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }

    public AuthResponseDTO login(LoginRequestDTO requestDTO) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        requestDTO.getEmail(),
                        requestDTO.getPassword()
                )
        );

        User user = userRepository.findByEmail(requestDTO.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponseDTO(
                token,
                "Bearer",
                user.getEmail(),
                user.getRole().name()
        );
    }
}
