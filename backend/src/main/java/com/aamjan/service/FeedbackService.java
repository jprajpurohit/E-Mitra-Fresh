// backend/src/main/java/com/aamjan/service/FeedbackService.java
package com.aamjan.service;

import com.aamjan.dto.FeedbackRequest;
import com.aamjan.model.Feedback;
import com.aamjan.model.Grievance;
import com.aamjan.model.User;
import com.aamjan.repository.FeedbackRepository;
import com.aamjan.repository.GrievanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final GrievanceRepository grievanceRepository;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            GrievanceRepository grievanceRepository
    ) {
        this.feedbackRepository = feedbackRepository;
        this.grievanceRepository = grievanceRepository;
    }

    public void submitFeedback(FeedbackRequest request, User citizen) {

        Grievance grievance = grievanceRepository.findById(request.getGrievanceId())
                .orElseThrow(() -> new RuntimeException("Grievance not found"));

        if (!"RESOLVED".equals(grievance.getStatus().name())) {
            throw new RuntimeException("Feedback allowed only for resolved complaints");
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
