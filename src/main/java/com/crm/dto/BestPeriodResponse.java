package com.crm.dto;

import java.time.LocalDateTime;

public class BestPeriodResponse {
	private Long sellerId;
	private String granularity;
	private LocalDateTime start;
	private LocalDateTime end;
	private long transactionCount;

	public BestPeriodResponse() {}

	public BestPeriodResponse(Long sellerId, String granularity, LocalDateTime start, LocalDateTime end, long transactionCount) {
		this.sellerId = sellerId;
		this.granularity = granularity;
		this.start = start;
		this.end = end;
		this.transactionCount = transactionCount;
	}

	public Long getSellerId() {
		return sellerId;
	}

	public void setSellerId(Long sellerId) {
		this.sellerId = sellerId;
	}

	public String getGranularity() {
		return granularity;
	}

	public void setGranularity(String granularity) {
		this.granularity = granularity;
	}

	public LocalDateTime getStart() {
		return start;
	}

	public void setStart(LocalDateTime start) {
		this.start = start;
	}

	public LocalDateTime getEnd() {
		return end;
	}

	public void setEnd(LocalDateTime end) {
		this.end = end;
	}

	public long getTransactionCount() {
		return transactionCount;
	}

	public void setTransactionCount(long transactionCount) {
		this.transactionCount = transactionCount;
	}
}
