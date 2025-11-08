package com.chien.inventoryservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "catalog-service", url = "${catalog.service.url:http://localhost:8081}")
public interface CatalogClient {

    @GetMapping("/api/v1/catalog/isbn/{isbn}/exists")
    boolean existsByIsbn(@PathVariable String isbn);
}
