package com.example.banking_sys.repository;


import com.example.banking_sys.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByUserId(Long userId);

    //JPQL(JAVA PERSISTENCE QUERY LANGUAGE)
    @Query("SELECT SUM(a.balance) FROM Account a")
    BigDecimal getTotalAUM();

    boolean existsByUserId(Long userId);
}