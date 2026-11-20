package com.yoshikawa.watchchecker.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class WatchMarketPrice {
	private Long id;
	private Integer watchId;
	private BigDecimal medianPriceJpy;
	private BigDecimal medianPriceUsd;
	private BigDecimal exchangeRate;
	private Integer listingCount;
	private String source;
	private LocalDateTime fetchedAt;
	
}
