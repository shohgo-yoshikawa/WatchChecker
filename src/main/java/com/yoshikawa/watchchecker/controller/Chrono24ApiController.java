
package com.yoshikawa.watchchecker.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yoshikawa.watchchecker.service.Chrono24ApiService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
public class Chrono24ApiController {

    private final Chrono24ApiService chrono24ApiService;

    // 時計IDと型番を指定して中古時計の価格を取得する
    @GetMapping("/chrono24/{watchId}/{reference}")
    public ResponseEntity<Map<String, Object>> getMedianPrice(
            @PathVariable Integer watchId,
            @PathVariable String reference) {

        Map<String, Object> result =
                chrono24ApiService.getMedianPrice(watchId, reference);

        return ResponseEntity.ok(result);
    }

    // 保存されている最新の中古価格を取得する
    @GetMapping("/chrono24/{watchId}/history")
    public ResponseEntity<Map<String, Object>> getPriceHistory(
            @PathVariable Integer watchId) {

        Map<String, Object> result =
                chrono24ApiService.getPriceHistory(watchId);

        return ResponseEntity.ok(result);
    }
}
