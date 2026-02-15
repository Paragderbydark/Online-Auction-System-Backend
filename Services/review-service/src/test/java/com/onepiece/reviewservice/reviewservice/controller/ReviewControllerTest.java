package com.onepiece.reviewservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onepiece.reviewservice.dto.AdminReviewResponseDTO;
import com.onepiece.reviewservice.dto.ReviewRequestDTO;
import com.onepiece.reviewservice.dto.ReviewResponseDTO;
import com.onepiece.reviewservice.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReviewService reviewService;

    private ReviewRequestDTO requestDTO;
    private ReviewResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestDTO = new ReviewRequestDTO();
        requestDTO.setBuyerId(101);
        requestDTO.setSellerId(201);
        requestDTO.setAuctionId(301);
        requestDTO.setReview("Excellent product");
        requestDTO.setRating(5.0f);

        responseDTO = new ReviewResponseDTO();
    }

    @Test
    @WithMockUser
    void createReview_Success() throws Exception {
        when(reviewService.createReview(any(ReviewRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/review-service/create-review")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllReviews_Success() throws Exception {
        List<AdminReviewResponseDTO> reviews = List.of(new AdminReviewResponseDTO());
        when(reviewService.findAll()).thenReturn(reviews);

        mockMvc.perform(get("/api/v1/review-service/admin/all").with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void getReview_Found() throws Exception {
        when(reviewService.getReviewById(1)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/v1/review-service/1").with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void getReview_NotFound() throws Exception {
        when(reviewService.getReviewById(999)).thenReturn(null);

        mockMvc.perform(get("/api/v1/review-service/999").with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getBySellerId_Success() throws Exception {
        when(reviewService.getMySellerReviews(anyInt())).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/v1/review-service/seller/201").with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void getByBuyerId_Success() throws Exception {
        when(reviewService.getMyBuyerReviews(anyInt())).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/v1/review-service/buyer/101").with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void updateReview_Success() throws Exception {
        when(reviewService.updateReview(anyInt(), any(ReviewRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(put("/api/v1/review-service/update/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void deleteReview_Success() throws Exception {
        when(reviewService.deleteById(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/review-service/delete/1").with(csrf()))
                .andExpect(status().isOk());
    }
}

