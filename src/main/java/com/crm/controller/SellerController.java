package com.crm.controller;

import com.crm.dto.SellerCreateRequest;
import com.crm.entity.Seller;
import com.crm.entity.Transaction;
import com.crm.servise.SellerService;
import com.crm.servise.TransactionService;
import org.springframework.context.annotation.Profile;
import java.util.List;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("!nodb")
@RequestMapping("/sellers")
public class SellerController {

	private final SellerService sellerService;
	private final TransactionService transactionService;

	public SellerController(SellerService sellerService, TransactionService transactionService) {
		this.sellerService = sellerService;
		this.transactionService = transactionService;
	}

	@GetMapping
	public List<Seller> getAll() {
		return sellerService.getAll();
	}

	@GetMapping("/{id}")
	public Seller getById(@PathVariable Long id) {
		return sellerService.getById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Seller create(@Valid @RequestBody SellerCreateRequest request) {
		return sellerService.create(request);
	}

	@PutMapping("/{id}")
	public Seller update(@PathVariable Long id, @Valid @RequestBody SellerCreateRequest request) {
		return sellerService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		sellerService.delete(id);
	}

	@GetMapping("/{id}/transactions")
	public List<Transaction> getSellerTransactions(@PathVariable Long id) {
		return transactionService.getBySellerId(id);
	}
}
