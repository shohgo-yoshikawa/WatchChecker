package com.yoshikawa.watchchecker.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.yoshikawa.watchchecker.domain.WatchMarketPrice;

@Mapper
public interface WatchMarketPriceMapper {
//価格履歴を保存する
		@Insert("""
				INSERT INTO watch_market_prices(
				watch_id,
				median_price_jpy,
				median_price_usd,
				exchange_rate,
				listing_count,
				source
				) VALUES (
				#{watchId},
				#{medianPriceJpy},
				#{medianPriceUsd},
				#{exchangeRate},
				#{listingCount},
				#{source}
				)
		 """)
		int insert(WatchMarketPrice marketPrice);
		
		//指定した時計の最新の価格履歴を取得する
		@Select("""
				SELECT
					id,
					watch_id,
					median_price_jpy,
					median_price_usd,
					exchange_rate,
					listing_count,
					source,
					fetched_at
				FROM watch_market_prices
				WHERE watch_id = #{watchId}
				ORDER BY fetched_at DESC, id DESC
				LIMIT 1
		 """)
		WatchMarketPrice selectLatestByWatchId(Integer watchId);
		
		//指定した時計の最新2件の価格履歴を取得する
		@Select("""
				SELECT
					id,
					watch_id,
					median_price_jpy,
					median_price_usd,
					exchange_rate,
					listing_count,
					source,
					fetched_at
				FROM watch_market_prices
				WHERE watch_id = #{watchId}
				ORDER BY fetched_at DESC, id DESC
				LIMIT 2
		 """)
		List<WatchMarketPrice> selectLatestTwoByWatchId(Integer watchId);
}
