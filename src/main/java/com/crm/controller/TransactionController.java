package com.crm.controller;

import com.crm.dto.TransactionCreateRequest;
import com.crm.entity.Transaction;
import com.crm.servise.TransactionService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.context.annotation.Profile;

@RestController
@Profile("!nodb")
@RequestMapping("/transactions")
public class TransactionController {

	private final TransactionService transactionService;

	public TransactionController(TransactionService transactionService) {
		this.transactionService = transactionService;
	}

	@GetMapping
	public List<Transaction> getAll() {
		return transactionService.getAll();
	}

	@GetMapping("/{id}")
	public Transaction getById(@PathVariable Long id) {
		return transactionService.getById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Transaction create(@Valid @RequestBody TransactionCreateRequest request) {
		return transactionService.create(request);
	}
}
