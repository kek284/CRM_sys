package com.crm.servise;

import com.crm.dto.TransactionCreateRequest;
import com.crm.entity.Seller;
import com.crm.entity.Transaction;
import com.crm.exception.NotFoundException;
import com.crm.repository.SellerRepository;
import com.crm.repository.TransactionRepository;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!nodb")
public class TransactionService {

	private final TransactionRepository transactionRepository;
	private final SellerRepository sellerRepository;

	public TransactionService(TransactionRepository transactionRepository, SellerRepository sellerRepository) {
		this.transactionRepository = transactionRepository;
		this.sellerRepository = sellerRepository;
	}

	public List<Transaction> getAll() {
		return transactionRepository.findAll();
	}

	public Transaction getById(Long id) {
		return transactionRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Transaction not found: " + id));
	}

	public List<Transaction> getBySellerId(Long sellerId) {
		if (!sellerRepository.existsById(sellerId)) {
			throw new NotFoundException("Seller not found: " + sellerId);
		}
		return transactionRepository.findBySellerId(sellerId);
	}

	public Transaction create(TransactionCreateRequest request) {
		Seller seller = sellerRepository.findById(request.getSellerId())
				.orElseThrow(() -> new NotFoundException("Seller not found: " + request.getSellerId()));

		Transaction tx = new Transaction();
		tx.setSeller(seller);
		tx.setAmount(request.getAmount());
		tx.setPaymentType(request.getPaymentType());
		tx.setTransactionDate(request.getTransactionDate());
		return transactionRepository.save(tx);
	}
}
