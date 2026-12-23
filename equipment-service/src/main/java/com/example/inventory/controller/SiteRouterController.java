package com.example.inventory.controller;

import com.example.inventory.dto.response.RouterResponse;
import com.example.inventory.service.RouterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sites/{siteId}/routers")
public class SiteRouterController {

    private final RouterService service;

    public SiteRouterController(RouterService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<RouterResponse>> getRouters(@PathVariable Long siteId) {
        List<RouterResponse> response = service.getBySiteId(siteId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
