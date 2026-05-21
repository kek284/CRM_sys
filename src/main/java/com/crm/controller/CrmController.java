package com.crm.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CrmController {

	@GetMapping("/")
	public Map<String, Object> index() {
		return Map.of(
				"status", "ok",
				"ping", "/ping",
				"sellers", "/sellers",
				"transactions", "/transactions",
				"analytics", "/analytics"
		);
	}

	@GetMapping("/ping")
	public String ping() {
		return "ok";
	}
}
