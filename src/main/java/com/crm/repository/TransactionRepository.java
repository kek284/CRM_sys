package com.crm.repository;

import com.crm.entity.Transaction;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
	long countBySellerId(Long sellerId);

	List<Transaction> findBySellerId(Long sellerId);

	List<Transaction> findBySellerIdAndTransactionDateBetween(Long sellerId, LocalDateTime start, LocalDateTime end);
}
