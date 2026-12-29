package com.health.healthplatform.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/route")
public class AmapRouteController {

    @Value("${amap.key:}")
    private String amapKey;

    private final RestTemplate restTemplate = new RestTemplate();

    // GET /api/route/driving?origin=lng,lat&destination=lng,lat
    @GetMapping("/driving")
    public ResponseEntity<String> driving(@RequestParam String origin, @RequestParam String destination) {
        if (amapKey == null || amapKey.isEmpty()) {
            return ResponseEntity.status(500).body("{\"status\":\"0\",\"info\":\"amap.key not configured on server\"}");
        }
        String url = "https://restapi.amap.com/v3/direction/driving"
                + "?origin=" + origin
                + "&destination=" + destination
                + "&extensions=all"
                + "&key=" + amapKey;
        String resp = restTemplate.getForObject(url, String.class);
        return ResponseEntity.ok(resp);
    }
}
