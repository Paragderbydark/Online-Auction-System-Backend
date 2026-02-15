package com.onepiece.reviewservice.service.impl;


import com.onepiece.reviewservice.dto.UserPaymentDTO;
import com.onepiece.reviewservice.service.UserClientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class UserClientServiceImpl implements UserClientService {

    private static final Logger logger = LoggerFactory.getLogger(UserClientServiceImpl.class);

    private final RestTemplate restTemplate;

    private final String USER_SERVICE_URL = "http://user-service/api/v1/user-service";

    @Autowired
    public UserClientServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public UserPaymentDTO getUserPaymentDTOById(int userId) {
        // Construct the full URL to the endpoint:
        // e.g., http://user-service/api/v1/user-service/profile/123
        String url = USER_SERVICE_URL + "/profile/" + userId;

        try {
            // Make the GET request.
            // RestTemplate will:
            // 1. Resolve "user-service" to an IP using the @LoadBalanced bean.
            // 2. Make the HTTP GET call.
            // 3. Deserialize the JSON response into your UserProfileDTO object.
            UserPaymentDTO profile = restTemplate.getForObject(url, UserPaymentDTO.class);

            return profile;

        } catch (HttpClientErrorException.NotFound e) {
            // Handle 404 Not Found
            logger.warn("User profile not found for userId {}: {}", userId, e.getMessage());
            return null; // Or throw a custom exception
        } catch (HttpClientErrorException.Forbidden | HttpClientErrorException.Unauthorized e) {
            // Handle 401/403 Security errors
            logger.error("Security error trying to access user profile for {}: {}", userId, e.getMessage());
            // This happens because of the @PreAuthorize on your controller.
            // See the explanation below.
            throw new RuntimeException("Not authorized to access user profile.", e);
        } catch (Exception e) {
            // Handle other errors (service down, 500 internal server error, etc.)
            logger.error("Error fetching user profile for userId {}: {}", userId, e.getMessage());
            return null; // Or throw a custom exception
        }
    }
}
