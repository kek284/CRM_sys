package com.crm;

import com.crm.dto.BestPeriodResponse;
import com.crm.entity.Seller;
import com.crm.entity.Transaction;
import com.crm.repository.SellerRepository;
import com.crm.repository.TransactionRepository;
import com.crm.servise.AnalyticsService;
import com.crm.servise.AnalyticsService.Granularity;
import com.crm.servise.AnalyticsService.PeriodType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AnalyticsServiceTest {

	@Autowired
	private AnalyticsService analyticsService;

	@Autowired
	private SellerRepository sellerRepository;

	@Autowired
	private TransactionRepository transactionRepository;

	@BeforeEach
	void setup() {
		transactionRepository.deleteAll();
		sellerRepository.deleteAll();

		Seller a = new Seller();
		a.setName("Alice");
		a.setContactInfo("alice@example.com");
		a.setRegistrationDate(LocalDateTime.of(2024, 1, 1, 0, 0));
		a = sellerRepository.save(a);

		Seller b = new Seller();
		b.setName("Bob");
		b.setContactInfo("bob@example.com");
		b.setRegistrationDate(LocalDateTime.of(2024, 1, 1, 0, 0));
		b = sellerRepository.save(b);

		// Alice: two transactions in May
		saveTx(a, "CARD", new BigDecimal("100.00"), LocalDateTime.of(2024, 5, 10, 10, 0));
		saveTx(a, "CARD", new BigDecimal("50.00"), LocalDateTime.of(2024, 5, 10, 12, 0));
		// Bob: one bigger in June
		saveTx(b, "CASH", new BigDecimal("200.00"), LocalDateTime.of(2024, 6, 5, 9, 0));
	}

	private void saveTx(Seller seller, String paymentType, BigDecimal amount, LocalDateTime dateTime) {
		Transaction tx = new Transaction();
		tx.setSeller(seller);
		tx.setPaymentType(paymentType);
		tx.setAmount(amount);
		tx.setTransactionDate(dateTime);
		transactionRepository.save(tx);
	}

	@Test
	void topSellerByMonth_may2024_isAlice() {
		Seller top = analyticsService.getTopSellerByPeriod(PeriodType.MONTH, LocalDate.of(2024, 5, 20));
		assertThat(top).isNotNull();
		assertThat(top.getName()).isEqualTo("Alice");
	}

	@Test
	void bestDayForAlice_has2TransactionsOnMay10() {
		Seller alice = sellerRepository.findAll().stream().filter(s -> s.getName().equals("Alice")).findFirst().orElseThrow();
		BestPeriodResponse best = analyticsService.getBestPeriod(alice.getId(), Granularity.DAY);
		assertThat(best.getTransactionCount()).isEqualTo(2);
		assertThat(best.getStart().toLocalDate()).isEqualTo(LocalDate.of(2024, 5, 10));
	}
}
