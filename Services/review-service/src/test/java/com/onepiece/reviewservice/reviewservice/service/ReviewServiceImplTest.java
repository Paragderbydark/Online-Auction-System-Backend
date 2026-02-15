package com.onepiece.reviewservice.service;

import com.onepiece.reviewservice.dto.AdminReviewResponseDTO;
import com.onepiece.reviewservice.dto.ReviewRequestDTO;
import com.onepiece.reviewservice.dto.ReviewResponseDTO;
import com.onepiece.reviewservice.dto.UserPaymentDTO;
import com.onepiece.reviewservice.model.Review;
import com.onepiece.reviewservice.repository.ReviewRepository;
import com.onepiece.reviewservice.service.impl.ReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserClientService userClientService;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Review review;
    private ReviewRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        review = new Review(1, 101, 201, 301, "Great service", 4.5f);
        review.setCreatedBy(101);
        review.setUpdatedBy(101);
        review.setCreatedAt(Instant.now());
        review.setUpdatedAt(Instant.now());

        requestDTO = new ReviewRequestDTO();
        requestDTO.setBuyerId(101);
        requestDTO.setSellerId(201);
        requestDTO.setAuctionId(301);
        requestDTO.setReview("Great service");
        requestDTO.setRating(4.5f);
    }

    @Test
    void createReview_Success() {
        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        ReviewResponseDTO result = reviewService.createReview(requestDTO);

        assertNotNull(result);
        assertEquals(101, result.getBuyerId());
        assertEquals(201, result.getSellerId());
        verify(reviewRepository, times(1)).save(any(Review.class));
    }

    @Test
    void findAll_ReturnsAllReviews() {
        when(reviewRepository.findAll()).thenReturn(List.of(review));
        when(userClientService.getUserPaymentDTOById(anyInt())).thenReturn(new UserPaymentDTO());

        List<AdminReviewResponseDTO> result = reviewService.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(reviewRepository, times(1)).findAll();
    }

    @Test
    void getReviewById_Found() {
        when(reviewRepository.findById(1)).thenReturn(Optional.of(review));

        ReviewResponseDTO result = reviewService.getReviewById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
    }

    @Test
    void getReviewById_NotFound() {
        when(reviewRepository.findById(999)).thenReturn(Optional.empty());

        ReviewResponseDTO result = reviewService.getReviewById(999);

        assertNull(result);
    }

    @Test
    void updateReview_Success() {
        when(reviewRepository.findById(1)).thenReturn(Optional.of(review));
        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        ReviewResponseDTO result = reviewService.updateReview(1, requestDTO);

        assertNotNull(result);
        verify(reviewRepository, times(1)).save(any(Review.class));
    }

    @Test
    void deleteById_Success() {
        when(reviewRepository.findById(1)).thenReturn(Optional.of(review));

        boolean result = reviewService.deleteById(1);

        assertTrue(result);
        verify(reviewRepository, times(1)).deleteById(1);
    }
}

