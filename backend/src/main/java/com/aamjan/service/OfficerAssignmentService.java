// backend/src/main/java/com/aamjan/service/OfficerAssignmentService.java
package com.aamjan.service;

import com.aamjan.dto.ChartData;
import com.aamjan.model.Grievance;
import com.aamjan.model.OfficerAssignment;
import com.aamjan.model.User;
import com.aamjan.repository.OfficerAssignmentRepository;
import com.aamjan.repository.UserRepository;
import com.aamjan.repository.GrievanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OfficerAssignmentService {

    private final OfficerAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final GrievanceRepository grievanceRepository;

    public OfficerAssignmentService(OfficerAssignmentRepository assignmentRepository,
            UserRepository userRepository,
            GrievanceRepository grievanceRepository) {
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.grievanceRepository = grievanceRepository;
    }

    public List<OfficerAssignment> getAssignmentsByOfficerId(Long officerId) {
        return assignmentRepository.findActiveByOfficerId(officerId);
    }

    public List<OfficerAssignment> getAssignmentsByGrievanceId(Long grievanceId) {
        return assignmentRepository.findByGrievanceId(grievanceId);
    }

    @Transactional
    public OfficerAssignment assignOfficerToGrievance(
            Long grievanceId,
            Long officerId,
            String department,
            Grievance.Priority priority,
            Long deadlineDays) {

        Grievance grievance = grievanceRepository.findById(grievanceId)
                .orElseThrow(() -> new RuntimeException("Grievance not found"));

        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        validateOfficerRole(officer);

        if (grievance.getStatus() != Grievance.Status.APPROVED) {
            throw new IllegalStateException(
                    "Grievance must be approved before assignment");
        }
        grievance.setPriority(priority);
        grievance.setStatus(Grievance.Status.IN_PROGRESS);

        grievanceRepository.save(grievance);

        OfficerAssignment assignment = new OfficerAssignment();
        assignment.setGrievance(grievance);
        assignment.setOfficer(officer);
        assignment.setDepartment(department);
        assignment.setPriority(priority);
        assignment.setDeadline(LocalDateTime.now().plusDays(deadlineDays));
        return assignmentRepository.save(assignment);
    }

    private void validateOfficerRole(User officer) {
        boolean isOfficer = officer.getRoles().stream()
                .anyMatch(role -> "OFFICER".equalsIgnoreCase(role.getName())
                        || "ROLE_OFFICER".equalsIgnoreCase(role.getName()));
        if (!isOfficer) {
            throw new IllegalArgumentException("Selected user is not an officer");
        }
    }
    @Transactional
    public OfficerAssignment reassignAssignment(
            Long assignmentId,
            Long newOfficerId,
            String department,
            Long deadlineDays) {
        OfficerAssignment oldAssignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
        if (Boolean.FALSE.equals(oldAssignment.getActive())) {
            throw new IllegalStateException("This assignment is no longer active");
        }
        Grievance grievance = oldAssignment.getGrievance();
        if (grievance.getStatus() != Grievance.Status.IN_PROGRESS) {
            throw new IllegalStateException("Only in-progress grievances can be reassigned");
        }
        if (deadlineDays == null || deadlineDays < 1) {
            throw new IllegalArgumentException("Deadline must be at least one day");
        }
        User newOfficer = userRepository.findById(newOfficerId)
                .orElseThrow(() -> new RuntimeException("Officer not found"));
        validateOfficerRole(newOfficer);
        if (oldAssignment.getOfficer().getId().equals(newOfficerId)) {
            throw new IllegalArgumentException("Grievance is already assigned to this officer");
        }
        oldAssignment.setActive(false);
        assignmentRepository.save(oldAssignment);
        OfficerAssignment newAssignment = new OfficerAssignment();
        newAssignment.setGrievance(grievance);
        newAssignment.setOfficer(newOfficer);
        newAssignment.setDepartment(department);
        newAssignment.setPriority(oldAssignment.getPriority());
        newAssignment.setDeadline(LocalDateTime.now().plusDays(deadlineDays));
        newAssignment.setActive(true);
        return assignmentRepository.save(newAssignment);
    }    @Transactional
    public void submitResolution(
            Long assignmentId,
            String remarks,
            MultipartFile proofImage) throws IOException {
        OfficerAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (proofImage == null || proofImage.isEmpty()) {
            throw new RuntimeException("Proof image is required");
        }

        String uploadDir = "uploads/resolutions";
        Files.createDirectories(Paths.get(uploadDir));

        String fileName = System.currentTimeMillis() + "_" + proofImage.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, fileName);

        Files.write(filePath, proofImage.getBytes());

        assignment.setRemarks(remarks);
        assignment.setResolvedAt(LocalDateTime.now());
        assignment.setProofImagePath("/uploads/resolutions/" + fileName);

        Grievance grievance = assignment.getGrievance();
        grievance.setStatus(Grievance.Status.RESOLUTION_SUBMITTED);

        grievanceRepository.save(grievance);
        assignmentRepository.save(assignment);
    }

    @Transactional
    public OfficerAssignment resolveAssignment(Long assignmentId, String remarks) {
        OfficerAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        assignment.setResolvedAt(LocalDateTime.now());
        assignment.setRemarks(remarks);

        return assignmentRepository.save(assignment);
    }

    public OfficerAssignment getLatestAssignmentByGrievance(Long grievanceId) {
        return assignmentRepository
                .findTopByGrievanceIdOrderByResolvedAtDesc(grievanceId)
                .orElseThrow(() -> new RuntimeException("Resolution not found"));
    }

    public Map<String, List<ChartData>> getOfficerDashboardStats(Long officerId) {
        Map<String, List<ChartData>> stats = new HashMap<>();

        List<OfficerAssignment> assignments = assignmentRepository.findActiveByOfficerId(officerId);

        Map<String, Long> statusCounts = assignments.stream()
                .map(a -> a.getGrievance().getStatus().name())
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));

        List<ChartData> statusData = statusCounts.entrySet().stream()
                .map(entry -> new ChartData() {
                    public String getName() {
                        return entry.getKey();
                    }

                    public Double getValue() {
                        return entry.getValue().doubleValue();
                    }
                })
                .collect(Collectors.toList());

        stats.put("byStatus", statusData);
        stats.put("byLocation", assignmentRepository.findAssignmentsByLocation(officerId));
        stats.put("performance", assignmentRepository.findOfficerPerformance(officerId));

        return stats;
    }
}
