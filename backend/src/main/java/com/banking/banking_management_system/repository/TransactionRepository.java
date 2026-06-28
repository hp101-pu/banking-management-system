package com.banking.banking_management_system.repository;


import com.banking.banking_management_system.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import org.springframework.data.domain.Pageable;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction,Long> {
    Page<Transaction> findBySourceAccountId(Long accountId, Pageable pageable);
    Page<Transaction> findBySourceAccountIdOrTargetAccountId(Long sourceId,Long targetid, Pageable pageable);
}
