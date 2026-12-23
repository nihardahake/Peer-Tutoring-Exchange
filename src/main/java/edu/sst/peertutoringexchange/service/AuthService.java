package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.AuthResponse;
import edu.sst.peertutoringexchange.dto.LoginRequest;
import edu.sst.peertutoringexchange.dto.RegisterRequest;
import edu.sst.peertutoringexchange.entity.Account;
import edu.sst.peertutoringexchange.exception.DuplicateEmailException;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.exception.UnauthorizedException;
import edu.sst.peertutoringexchange.repository.AccountRepository;
import edu.sst.peertutoringexchange.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AccountRepository accounts;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AccountRepository accounts, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (accounts.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new DuplicateEmailException(request.email());
        }
        Account account = new Account();
        account.setFullName(request.fullName().trim());
        account.setEmail(request.email().trim());
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        account.setRole(request.role());
        accounts.save(account);
        return response(account);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Account account = accounts.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), account.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        return response(account);
    }

    private AuthResponse response(Account account) {
        String token = jwtService.generateToken(account.getEmail(), account.getRole().name(), account.getId());
        return new AuthResponse(token, account.getId(), account.getFullName(),
                account.getEmail(), account.getRole());
    }
}
