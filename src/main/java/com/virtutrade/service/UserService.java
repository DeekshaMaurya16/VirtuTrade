 
package com.virtutrade.service;

import com.virtutrade.dto.RegistrationRequest;
import com.virtutrade.dto.LoginRequest;
import com.virtutrade.dto.LoginResponse;
import com.virtutrade.entity.User;
import com.virtutrade.entity.Wallet;
import com.virtutrade.repository.UserRepository;
import com.virtutrade.repository.WalletRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final JwtService jwtService;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository,
                       WalletRepository walletRepository,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public Map<String, Object> registerUser(RegistrationRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        User savedUser = userRepository.save(user);

        Wallet wallet = new Wallet();
        wallet.setUser(savedUser);
        wallet.setBalance(new BigDecimal("1000000.00"));
        wallet.setCurrency("INR");

        walletRepository.save(wallet);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Registration successful");
        response.put("userId", savedUser.getUserId());
        response.put("fullName", savedUser.getFullName());
        response.put("email", savedUser.getEmail());
        response.put("walletBalance", wallet.getBalance());
        response.put("currency", wallet.getCurrency());

        return response;
    }

    public LoginResponse loginUser(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

        Wallet wallet = walletRepository
                .findByUserUserId(user.getUserId())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "User wallet not found"
                        )
                );

        String token = jwtService.generateToken(user.getEmail());

        return new LoginResponse(
                "Login successful",
                token,
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                wallet.getBalance(),
                wallet.getCurrency()
        );
    }
}
