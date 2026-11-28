package com.example.sis3.repository;

import com.example.sis3.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository
        extends JpaRepository<BankAccount, Long> {
}