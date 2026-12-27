package com.devsuperior.dsmeta.controllers;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SaleControllerIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void summaryShouldReturnTotalsBySellerInPeriod() throws Exception {
		mockMvc.perform(get("/sales/summary?minDate=2022-01-01&maxDate=2022-06-30"))
				.andExpect(status().isOk())
				.andExpect(content().json("""
						[
							{ "sellerName": "Anakin", "total": 110571.0 },
							{ "sellerName": "Logan", "total": 83587.0 },
							{ "sellerName": "Loki Odinson", "total": 150597.0 },
							{ "sellerName": "Padme", "total": 135902.0 },
							{ "sellerName": "Thor Odinson", "total": 144896.0 }
						]
						""", JsonCompareMode.STRICT));
	}

	@Test
	void summaryShouldConsiderLast12MonthsWhenNoArguments() throws Exception {
		insertSalesAroundLast12Months();

		mockMvc.perform(get("/sales/summary"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.sellerName == 'Obi-Wan')].total").value(300.0));
	}

	@Test
	void reportShouldFilterByPeriodAndSellerName() throws Exception {
		mockMvc.perform(get("/sales/report?minDate=2022-05-01&maxDate=2022-05-31&name=odinson"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(3))
				.andExpect(jsonPath("$.content[*].date", contains("2022-05-22", "2022-05-18", "2022-05-06")))
				.andExpect(jsonPath("$.content[*].amount", contains(19476.0, 20530.0, 21753.0)))
				.andExpect(jsonPath("$.content[*].sellerName", contains("Loki Odinson", "Thor Odinson", "Loki Odinson")));
	}

	@Test
	void reportShouldConsiderLast12MonthsWhenNoArguments() throws Exception {
		insertSalesAroundLast12Months();
		String minDate = LocalDate.now().minusYears(1L).toString();

		mockMvc.perform(get("/sales/report?size=1000"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[?(@.sellerName == 'Obi-Wan')].amount", contains(100.0, 200.0)))
				.andExpect(jsonPath("$.content[*].date", everyItem(greaterThanOrEqualTo(minDate))));
	}

	private void insertSalesAroundLast12Months() {
		LocalDate today = LocalDate.now();
		jdbcTemplate.update("INSERT INTO tb_seller(name) VALUES ('Obi-Wan')");
		Long sellerId = jdbcTemplate.queryForObject("SELECT id FROM tb_seller WHERE name = 'Obi-Wan'", Long.class);
		insertSale(sellerId, 100.0, today);
		insertSale(sellerId, 200.0, today.minusYears(1L));
		insertSale(sellerId, 400.0, today.minusYears(1L).minusDays(1L));
		insertSale(sellerId, 800.0, today.plusDays(1L));
	}

	private void insertSale(Long sellerId, Double amount, LocalDate date) {
		jdbcTemplate.update("INSERT INTO tb_sales(seller_id, amount, date) VALUES (?, ?, ?)", sellerId, amount, date);
	}
}
