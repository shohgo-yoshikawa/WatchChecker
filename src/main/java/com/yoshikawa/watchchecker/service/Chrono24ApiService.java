
package com.yoshikawa.watchchecker.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.yoshikawa.watchchecker.domain.WatchMarketPrice;
import com.yoshikawa.watchchecker.mapper.WatchMarketPriceMapper;

import tools.jackson.databind.JsonNode;

@Service
public class Chrono24ApiService {

    // application.propertiesからAPIキーを読み込む
    @Value("${apish.api-key}")
    private String apiKey;

    // 価格履歴を操作するMapper
    private final WatchMarketPriceMapper marketPriceMapper;

    // 外部APIとのHTTP通信に使用する
    private final RestTemplate restTemplate = new RestTemplate();

    // コンストラクタ
    public Chrono24ApiService(WatchMarketPriceMapper marketPriceMapper) {
        this.marketPriceMapper = marketPriceMapper;
    }
    

    // Chrono24で時計を検索する
    // japanOnlyがtrueなら日本国内に限定して検索する
    private JsonNode searchChrono24(String reference, boolean japanOnly) {

        // APIのURLと基本的な検索条件を設定
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString("https://api.api.sh/chrono24/v1/search")
                .queryParam("q", reference)
                .queryParam("condition", "used")
                .queryParam("currency", "USD")
                .queryParam("in_stock", "true");

        // 日本国内限定の場合だけ検索条件を追加
        if (japanOnly) {
            builder.queryParam("dealer_country", "JP");
        }

        URI uri = builder.build()
                .encode()
                .toUri();

        // APIキーをヘッダーに設定
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-api-key", apiKey);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        // GETリクエストを送信
        ResponseEntity<JsonNode> response = restTemplate.exchange(
                uri,
                HttpMethod.GET,
                request,
                JsonNode.class
        );

        JsonNode body = response.getBody();

        if (body == null) {
            throw new IllegalStateException("APIからデータを取得できませんでした");
        }

        return body;
    }

 

    // Chrono24から時計の価格を取得する
    public Map<String, Object> getMedianPrice(Integer watchId, String reference) {

        // まず日本国内の中古時計を検索
        JsonNode body = searchChrono24(reference, true);

        JsonNode items = body.path("items");

        // 海外検索に切り替えたかどうかを記録
        boolean overseasSearch = false;

        // 国内の出品が0件なら海外も含めて再検索
        if (!items.isArray() || items.size() == 0) {

            body = searchChrono24(reference, false);

            items = body.path("items");

            overseasSearch = true;
        }

        // 取得した商品の価格をリストに格納
        List<BigDecimal> prices = new ArrayList<>();

        for (JsonNode item : items) {

            JsonNode priceNode = item.path("price");
            String currency = item.path("currency").asText("");

            // USDの価格だけを計算対象にする
            if (priceNode.isNumber() && "USD".equalsIgnoreCase(currency)) {
                prices.add(priceNode.decimalValue());
            }
        }

        // 価格を小さい順に並べ替える
        Collections.sort(prices);

        // 中央値を計算
        BigDecimal medianPrice = null;

        if (!prices.isEmpty()) {
            int size = prices.size();
            int middle = size / 2;

            if (size % 2 == 1) {
                medianPrice = prices.get(middle);
            } else {
                medianPrice = prices.get(middle - 1)
                        .add(prices.get(middle))
                        .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
            }
        }

        // 為替レートと日本円の中央値
        BigDecimal exchangeRate = null;
        BigDecimal medianPriceJpy = null;
        String exchangeRateDate = null;

        // 検索価格が存在する場合だけ為替レートを取得
        if (medianPrice != null) {

            JsonNode rateResponse = restTemplate.getForObject(
                    "https://api.frankfurter.dev/v2/rate/usd/jpy",
                    JsonNode.class
            );

            if (rateResponse == null || !rateResponse.path("rate").isNumber()) {
                throw new IllegalStateException("為替レートを取得できませんでした");
            }

            exchangeRate = rateResponse.path("rate").decimalValue();
            exchangeRateDate = rateResponse.path("date").asText();

            // USDの中央値を日本円に換算
            medianPriceJpy = medianPrice
                    .multiply(exchangeRate)
                    .setScale(0, RoundingMode.HALF_UP);
        }
        
     // 相場の取得元を判定
        String source = overseasSearch
                ? "Chrono24 Global"
                : "Chrono24 JP";
        
        // React側に返すデータ
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("watchId", watchId);
        result.put("reference", reference);
        result.put("listingCount", prices.size());
        result.put("medianPriceUsd", medianPrice);
        result.put("exchangeRate", exchangeRate);
        result.put("exchangeRateDate", exchangeRateDate);
        result.put("medianPriceJpy", medianPriceJpy);
        result.put("source", source);

        // 中古価格が取得できなければ、履歴を保存せず終了
        if (medianPriceJpy == null) {
            result.put("previousMedianPriceJpy", null);
            result.put("priceDifferenceJpy", null);
            result.put("priceChange", "NO_DATA");
            return result;
        }

        // 今回の保存前に、前回の価格履歴を取得
        WatchMarketPrice previousPrice =
                marketPriceMapper.selectLatestByWatchId(watchId);

        BigDecimal priceDifference = null;
        String priceChange = "FIRST";

        // 前回の価格が存在する場合、差額を計算
        if (previousPrice != null) {

            priceDifference = medianPriceJpy
                    .subtract(previousPrice.getMedianPriceJpy());

            if (priceDifference.signum() > 0) {
                priceChange = "UP";
            } else if (priceDifference.signum() < 0) {
                priceChange = "DOWN";
            } else {
                priceChange = "UNCHANGED";
            }
        }

        // 今回取得した価格を保存する
        WatchMarketPrice currentPrice = new WatchMarketPrice();

        currentPrice.setWatchId(watchId);
        currentPrice.setMedianPriceJpy(medianPriceJpy);
        currentPrice.setMedianPriceUsd(medianPrice);
        currentPrice.setExchangeRate(exchangeRate);
        currentPrice.setListingCount(prices.size());
        currentPrice.setSource(source);
        
        marketPriceMapper.insert(currentPrice);

        // Reactに前回価格と価格差を返す
        result.put(
                "previousMedianPriceJpy",
                previousPrice != null
                        ? previousPrice.getMedianPriceJpy()
                        : null
        );

        result.put("priceDifferenceJpy", priceDifference);
        result.put("priceChange", priceChange);

        return result;
    }
    

    // 保存されている最新の中古価格を取得する
    public Map<String, Object> getPriceHistory(Integer watchId) {

        // MySQLから最新2件の価格履歴を取得
        List<WatchMarketPrice> history =
                marketPriceMapper.selectLatestTwoByWatchId(watchId);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("watchId", watchId);

        // 価格履歴がまだ存在しない場合
        if (history.isEmpty()) {
            result.put("medianPriceJpy", null);
            result.put("medianPriceUsd", null);
            result.put("listingCount", null);
            result.put("previousMedianPriceJpy", null);
            result.put("priceDifferenceJpy", null);
            result.put("priceChange", "NO_DATA");

            return result;
        }

        // 最新の価格
        WatchMarketPrice latestPrice = history.get(0);

        result.put("medianPriceJpy", latestPrice.getMedianPriceJpy());
        result.put("medianPriceUsd", latestPrice.getMedianPriceUsd());
        result.put("exchangeRate", latestPrice.getExchangeRate());
        result.put("listingCount", latestPrice.getListingCount());
        result.put("source", latestPrice.getSource());
        result.put("fetchedAt", latestPrice.getFetchedAt());

        // 前回の価格と比較
        if (history.size() >= 2) {

            WatchMarketPrice previousPrice = history.get(1);

            BigDecimal priceDifference = latestPrice.getMedianPriceJpy()
                    .subtract(previousPrice.getMedianPriceJpy());

            result.put(
                    "previousMedianPriceJpy",
                    previousPrice.getMedianPriceJpy()
            );

            result.put("priceDifferenceJpy", priceDifference);

            if (priceDifference.signum() > 0) {
                result.put("priceChange", "UP");
            } else if (priceDifference.signum() < 0) {
                result.put("priceChange", "DOWN");
            } else {
                result.put("priceChange", "UNCHANGED");
            }

        } else {
            result.put("previousMedianPriceJpy", null);
            result.put("priceDifferenceJpy", null);
            result.put("priceChange", "FIRST");
        }

        return result;
    }

}
