package com.chien.catalogservice.client;

import com.chien.catalogservice.dto.InventoryItemResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.FeignClientProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service",
        url = "${inventory.service.url:http://localhost:8083}",
    configuration = FeignClientProperties.FeignClientConfiguration.class)
public interface InventoryClient {
    @GetMapping("/api/v1/inventory/items/{isbn}")
    InventoryItemResponse getInventoryByIsbn(@PathVariable("isbn") String isbn);

}
