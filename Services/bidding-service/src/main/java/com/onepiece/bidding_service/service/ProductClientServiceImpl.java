package com.onepiece.bidding_service.service;

import com.onepiece.bidding_service.dto.ProductResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service // Mark this as the Spring service implementation
public class ProductClientServiceImpl implements ProductClientService {

    private final RestTemplate restTemplate;

    // The base URL, using the service name from Eureka
    private final String PRODUCT_SERVICE_URL = "http://product-service/api/v1/product-service";

    @Autowired
    public ProductClientServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public ProductResponseDTO getProductById(int productId) {
        // Build the full URL
        String url = PRODUCT_SERVICE_URL + "/product/" + productId;

        // Use getForObject to make the GET request
        // It automatically maps the JSON response to your DTO
        // If the service returns 404 (Not Found), this will throw an exception
        return restTemplate.getForObject(url, ProductResponseDTO.class);
    }

    @Override
    public List<ProductResponseDTO> getProductsBySeller(int sellerId) {
        String url = PRODUCT_SERVICE_URL + "/products/seller/" + sellerId;

        // For getting a List<T>, you must use exchange() with ParameterizedTypeReference
        // This is required to get around Java's type erasure
        ResponseEntity<List<ProductResponseDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null, // No request body for a GET
                new ParameterizedTypeReference<List<ProductResponseDTO>>() {} //  expect a List of ProductResponseDTO, not just any List

        );

        return response.getBody();
    }
}