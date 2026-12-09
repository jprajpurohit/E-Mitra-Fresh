// backend/src/main/java/com/aamjan/controller/GrievanceController.java
package com.aamjan.controller;

import com.aamjan.dto.GrievanceDTO;
import com.aamjan.dto.StatusUpdateRequest;
import com.aamjan.model.Grievance;
import com.aamjan.model.User;
import com.aamjan.repository.GrievanceRepository;
import com.aamjan.service.GrievanceService;
import com.aamjan.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/grievances")
public class GrievanceController {

    private final GrievanceService grievanceService;
    private final UserService userService;
    private final GrievanceRepository grievanceRepository;

    public GrievanceController(GrievanceService grievanceService, UserService userService,
            GrievanceRepository grievanceRepository) {
        this.grievanceService = grievanceService;
        this.userService = userService;
        this.grievanceRepository = grievanceRepository;
    }

    @PostMapping
    public ResponseEntity<GrievanceDTO> createGrievance(
            @RequestBody GrievanceDTO grievanceDTO,
            Authentication authentication) {

        String email = authentication.getName();
        User user = userService.findByEmail(email);

        GrievanceDTO created = grievanceService.createGrievance(grievanceDTO, user);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    // @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<List<GrievanceDTO>> getAllGrievances() {
        List<GrievanceDTO> grievances = grievanceService.getAllGrievances();
        return ResponseEntity.ok(grievances);
    }

    // @GetMapping("/user/{userId}")
    // @PreAuthorize("hasRole('CITIZEN') or #userId == authentication.principal.id")
    // // Comment out or remove this for now
    /*
     * public ResponseEntity<List<GrievanceDTO>> getGrievancesByUser(@PathVariable
     * Long userId) {
     * List<GrievanceDTO> grievances =
     * grievanceService.getGrievancesByUserId(userId);
     * return ResponseEntity.ok(grievances);
     * }
     */

    @GetMapping("/status/{status}")
    // @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<List<GrievanceDTO>> getGrievancesByStatus(@PathVariable Grievance.Status status) {
        List<GrievanceDTO> grievances = grievanceService.getGrievancesByStatus(status);
        return ResponseEntity.ok(grievances);
    }

    @PutMapping("/{grievanceId}/status")
    public ResponseEntity<GrievanceDTO> updateGrievanceStatus(
            @PathVariable Long grievanceId,
            @RequestBody StatusUpdateRequest request) {

        if (request.getStatus() == null) {
            return ResponseEntity.badRequest().build();
        }

        GrievanceDTO updated = grievanceService.updateGrievanceStatus(
                grievanceId,
                request.getStatus());
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{grievanceId}")
    public ResponseEntity<GrievanceDTO> getGrievanceById(
            @PathVariable Long grievanceId,
            Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        return ResponseEntity.ok(
                grievanceService.getGrievanceById(grievanceId, user));
    }
    @GetMapping("/my")
    public ResponseEntity<List<GrievanceDTO>> getMyGrievances(
            Authentication authentication) {

        User user = userService.findByEmail(authentication.getName());

        return ResponseEntity.ok(
                grievanceService.getGrievancesByUser(user));
    }

    @PutMapping("/{grievanceId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> approveResolution(@PathVariable Long grievanceId) {

        Grievance grievance = grievanceRepository.findById(grievanceId)
                .orElseThrow(() -> new RuntimeException("Grievance not found"));

        if (grievance.getStatus() == Grievance.Status.RESOLUTION_SUBMITTED) {
            grievance.setStatus(Grievance.Status.RESOLVED);
        } else {
            grievance.setStatus(Grievance.Status.APPROVED);
        }
        grievance.setAdminRemark(null);

        grievanceRepository.save(grievance);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{grievanceId}/reassign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> reassignGrievance(@PathVariable Long grievanceId) {

        Grievance grievance = grievanceRepository.findById(grievanceId)
                .orElseThrow(() -> new RuntimeException("Grievance not found"));

        grievance.setStatus(Grievance.Status.PENDING);
        grievanceRepository.save(grievance);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/pending-review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Grievance>> getPendingReviewGrievances() {
        return ResponseEntity.ok(
                grievanceRepository.findByStatus(Grievance.Status.RESOLUTION_SUBMITTED));
    }

    @PutMapping("/{grievanceId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> rejectGrievance(
            @PathVariable Long grievanceId,
            @RequestBody String remark) {

        Grievance grievance = grievanceRepository.findById(grievanceId)
                .orElseThrow(() -> new RuntimeException("Grievance not found"));

        grievance.setStatus(Grievance.Status.REJECTED);
        grievance.setAdminRemark(remark);

        grievanceRepository.save(grievance);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/reopen")
    public ResponseEntity<Map<String, String>> reopenComplaint(@PathVariable Long id,
            @RequestBody(required = false) String remark) {
        grievanceService.reopenComplaint(id, remark);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Complaint reopened");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/reopened")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<GrievanceDTO>> getReopenedGrievances() {
        return ResponseEntity.ok(
                grievanceService.getGrievancesByStatus(Grievance.Status.REOPENED));
    }

    @PutMapping("/{id}/reopen/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> approveReopenedGrievance(@PathVariable Long id) {
        grievanceService.approveReopenedGrievance(id);
        return ResponseEntity.ok(Map.of("message", "Reopened grievance approved"));
    }

    @PutMapping("/{id}/reopen/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> rejectReopenedGrievance(
            @PathVariable Long id,
            @RequestBody String remark) {

        grievanceService.rejectReopenedGrievance(id, remark);
        return ResponseEntity.ok(Map.of("message", "Reopened grievance rejected"));
    }

}
