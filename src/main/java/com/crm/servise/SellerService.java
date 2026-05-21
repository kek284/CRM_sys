package com.crm.servise;

import com.crm.dto.SellerCreateRequest;
import com.crm.entity.Seller;
import com.crm.exception.ConflictException;
import com.crm.exception.NotFoundException;
import com.crm.repository.SellerRepository;
import com.crm.repository.TransactionRepository;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!nodb")
public class SellerService {

    private final SellerRepository sellerRepository;
    private final TransactionRepository transactionRepository;

    public SellerService(SellerRepository sellerRepository, TransactionRepository transactionRepository) {
        this.sellerRepository = sellerRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<Seller> getAll() {
        return sellerRepository.findAll();
    }

    public Seller getById(Long id) {
        return sellerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Seller not found: " + id));
    }

    public Seller create(SellerCreateRequest req) {
        Seller s = new Seller();
        s.setName(req.getName());
        s.setContactInfo(req.getContactInfo());
        s.setRegistrationDate(req.getRegistrationDate());
        return sellerRepository.save(s);
    }

    public Seller update(Long id, SellerCreateRequest req) {
        Seller s = sellerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Seller not found: " + id));
        s.setName(req.getName());
        s.setContactInfo(req.getContactInfo());
        s.setRegistrationDate(req.getRegistrationDate());
        return sellerRepository.save(s);
    }

    public void delete(Long id) {
        if (transactionRepository.countBySellerId(id) > 0) {
            throw new ConflictException("Cannot delete seller with transactions: " + id);
        }
        sellerRepository.deleteById(id);
    }
}
