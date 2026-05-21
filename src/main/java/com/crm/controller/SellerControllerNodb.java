package com.crm.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Profile;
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
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("nodb")
@RequestMapping("/sellers")
public class SellerControllerNodb {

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
    public Map<String, Object> create(@RequestBody Object req) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "DB disabled (nodb)");
        resp.put("received", req);
        return resp;
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> update(@PathVariable Long id, @RequestBody Object req) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "DB disabled (nodb)");
        resp.put("id", id);
        resp.put("received", req);
        return resp;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "DB disabled (nodb)");
        resp.put("id", id);
        return resp;
    }

    @GetMapping("/{id}/transactions")
    public List<Object> getSellerTransactions(@PathVariable Long id) {
        return Collections.emptyList();
    }
}
