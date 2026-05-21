package com.crm;

import com.crm.dto.SellerCreateRequest;
import com.crm.dto.TransactionCreateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void rootEndpoint_returnsOk() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ok"));
	}

	@Test
	void createSeller_createTx_andGetTopSellerByPeriod() throws Exception {
		SellerCreateRequest seller = new SellerCreateRequest();
		seller.setName("Test Seller");
		seller.setContactInfo("test@example.com");
		seller.setRegistrationDate(LocalDateTime.of(2024, 1, 1, 0, 0));

		String createdSellerJson = mockMvc.perform(post("/sellers")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(seller)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andReturn()
				.getResponse()
				.getContentAsString();

		Long sellerId = objectMapper.readTree(createdSellerJson).get("id").asLong();

		TransactionCreateRequest tx = new TransactionCreateRequest();
		tx.setSellerId(sellerId);
		tx.setAmount(new BigDecimal("123.45"));
		tx.setPaymentType("CARD");
		tx.setTransactionDate(LocalDateTime.of(2024, 5, 10, 10, 0));

		mockMvc.perform(post("/transactions")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(tx)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists());

		mockMvc.perform(get("/analytics/top-seller/by-period")
						.param("period", "MONTH")
						.param("date", LocalDate.of(2024, 5, 20).toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Test Seller"));

		mockMvc.perform(get("/analytics/top-seller/by-period")
				.param("period", "DAY")
				.param("date", LocalDate.of(2024, 5, 10).toString()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Test Seller"));
	}
}
