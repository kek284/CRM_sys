package com.crm.controller;

import java.util.Collections;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("nodb")
@RequestMapping("/transactions")
public class TransactionControllerNodb {

    @GetMapping
    public List<Object> getAll() {
        return Collections.emptyList();
    }

    @GetMapping("/{id}")
    public Object getById(@PathVariable Long id) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No data in nodb profile");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public void create(@RequestBody Object req) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "DB disabled (nodb)");
    }
}
