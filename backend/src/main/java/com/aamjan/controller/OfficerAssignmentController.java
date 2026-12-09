// backend/src/main/java/com/aamjan/controller/OfficerAssignmentController.java
package com.aamjan.controller;

import java.io.IOException;
import com.aamjan.model.Grievance;
import com.aamjan.model.OfficerAssignment;
import com.aamjan.service.OfficerAssignmentService;
import com.aamjan.dto.ChartData;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
public class OfficerAssignmentController {

    private final OfficerAssignmentService assignmentService;

    public OfficerAssignmentController(OfficerAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/officer/{officerId}")
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<List<OfficerAssignment>> getAssignmentsByOfficer(@PathVariable Long officerId) {
        List<OfficerAssignment> assignments = assignmentService.getAssignmentsByOfficerId(officerId);
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/grievance/{grievanceId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<List<OfficerAssignment>> getAssignmentsByGrievance(@PathVariable Long grievanceId) {
        List<OfficerAssignment> assignments = assignmentService.getAssignmentsByGrievanceId(grievanceId);
        return ResponseEntity.ok(assignments);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OfficerAssignment> assignOfficer(
            @RequestParam Long grievanceId,
            @RequestParam Long officerId,
            @RequestParam String department,
            @RequestParam Grievance.Priority priority,
            @RequestParam Long deadlineDays) {
        OfficerAssignment assignment = assignmentService.assignOfficerToGrievance(
                grievanceId,
                officerId,
                department,
                priority,
                deadlineDays);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{assignmentId}/reassign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OfficerAssignment> reassignAssignment(
            @PathVariable Long assignmentId,
            @RequestParam Long officerId,
            @RequestParam String department,
            @RequestParam Long deadlineDays) {
        OfficerAssignment assignment = assignmentService.reassignAssignment(
                assignmentId, officerId, department, deadlineDays);
        return ResponseEntity.ok(assignment);
    }    @PutMapping(value = "/{assignmentId}/submit-resolution", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<?> submitResolution(
            @PathVariable Long assignmentId,
            @RequestParam("remarks") String remarks,
            @RequestParam("proofImage") MultipartFile proofImage) throws IOException {
        assignmentService.submitResolution(assignmentId, remarks, proofImage);
        System.out.println("Remarks: " + remarks);
        System.out.println("Image empty: " + proofImage.isEmpty());

        return ResponseEntity.ok().build();
    }

    /*
     * @PutMapping("/{assignmentId}/resolve")
     * 
     * @PreAuthorize("hasRole('OFFICER')")
     * public ResponseEntity<OfficerAssignment> resolveAssignment(
     * 
     * @PathVariable Long assignmentId,
     * 
     * @RequestParam String remarks) {
     * OfficerAssignment assignment =
     * assignmentService.resolveAssignment(assignmentId, remarks);
     * return ResponseEntity.ok(assignment);
     * }
     */
    @GetMapping("/grievance/{grievanceId}/resolution")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OfficerAssignment> getResolutionByGrievance(
            @PathVariable Long grievanceId) {

        return ResponseEntity.ok(
                assignmentService.getLatestAssignmentByGrievance(grievanceId));
    }

    @GetMapping("/officer/{officerId}/stats")
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, List<ChartData>>> getOfficerStats(@PathVariable Long officerId) {
        return ResponseEntity.ok(assignmentService.getOfficerDashboardStats(officerId));
    }
}
