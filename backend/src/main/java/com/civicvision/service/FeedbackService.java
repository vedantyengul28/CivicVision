// backend/src/main/java/com/CivicVision/service/FeedbackService.java
package com.civicvision.service;

import com.civicvision.dto.FeedbackRequest;
import com.civicvision.model.Feedback;
import com.civicvision.model.Grievance;
import com.civicvision.model.User;
import com.civicvision.repository.FeedbackRepository;
import com.civicvision.repository.GrievanceRepository;
import com.civicvision.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            GrievanceRepository grievanceRepository,
            UserRepository userRepository
    ) {
        this.feedbackRepository = feedbackRepository;
        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
    }

    public User getCitizen(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public void submitFeedback(FeedbackRequest request, User citizen) {

        Grievance grievance = grievanceRepository.findById(request.getGrievanceId())
                .orElseThrow(() -> new RuntimeException("Grievance not found"));

        if (!"RESOLVED".equals(grievance.getStatus().name())) {
            throw new RuntimeException("Feedback allowed only for resolved complaints");
        }
        if (!grievance.getUser().getId().equals(citizen.getId())) {
            throw new RuntimeException("Feedback can only be submitted by the complaint owner");
        }

        if (feedbackRepository.existsByGrievanceId(grievance.getId())) {
            throw new RuntimeException("Feedback already submitted");
        }

        Feedback feedback = new Feedback();
        feedback.setGrievance(grievance);
        feedback.setCitizen(citizen);
        feedback.setRating(request.getRating());
        feedback.setComments(request.getComments());
        feedback.setSubmittedAt(LocalDateTime.now());

        feedbackRepository.save(feedback);
    }
}
