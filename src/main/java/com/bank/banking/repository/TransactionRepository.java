package com.bank.banking.repository;

import com.bank.banking.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByFromAccountOrToAccountOrderByTransactionTimeDesc(
            String fromAccount,
            String toAccount
    );
    @Query("""
   SELECT COALESCE(SUM(t.amount), 0)
   FROM Transaction t
   WHERE t.fromAccount = :accountNumber
     AND DATE(t.transactionTime) = CURRENT_DATE
""")
    BigDecimal getTodayTransferTotal(String accountNumber);

}
