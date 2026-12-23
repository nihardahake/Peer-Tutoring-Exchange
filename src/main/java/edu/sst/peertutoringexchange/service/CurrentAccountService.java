package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.entity.Account;
import edu.sst.peertutoringexchange.exception.UnauthorizedException;
import edu.sst.peertutoringexchange.repository.AccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentAccountService {
    private final AccountRepository accounts;

    public CurrentAccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public Account requireCurrentAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Authentication required");
        }
        return accounts.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new UnauthorizedException("Authentication required"));
    }
}
