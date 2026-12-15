// backend/src/main/java/com/CivicVision/service/OfficerAssignmentService.java
package com.civicvision.service;

import com.civicvision.dto.ChartData;
import com.civicvision.model.Grievance;
import com.civicvision.model.OfficerAssignment;
import com.civicvision.model.User;
import com.civicvision.repository.OfficerAssignmentRepository;
import com.civicvision.repository.UserRepository;
import com.civicvision.repository.GrievanceRepository;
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
import java.util.Comparator;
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
        return assignmentRepository.findByOfficerId(officerId);
    }

    public List<OfficerAssignment> getAssignmentsByGrievanceId(Long grievanceId) {
        return assignmentRepository.findByGrievanceId(grievanceId);
    }

    public OfficerAssignment getAssignmentById(Long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
    }

    @Transactional
    public void autoAssignByCategory(Grievance grievance) {
        if (grievance.getCategory() == null) {
            return;
        }

        String department = grievance.getCategory().getCategoryName();
        List<User> officers = userRepository.findOfficersByDepartment(department);
        if (officers.isEmpty()) {
            return;
        }

        User officer = officers.stream()
                .min(Comparator.comparingLong((User candidate) ->
                                assignmentRepository.countByOfficerId(candidate.getId()))
                        .thenComparing(User::getId))
                .orElseThrow();

        Grievance.Priority priority = Grievance.Priority.MEDIUM;
        grievance.setPriority(priority);
        grievance.setStatus(Grievance.Status.IN_PROGRESS);

        OfficerAssignment assignment = new OfficerAssignment();
        assignment.setGrievance(grievance);
        assignment.setOfficer(officer);
        assignment.setDepartment(department);
        assignment.setPriority(priority);
        assignment.setDeadline(LocalDateTime.now().plusDays(5));

        grievanceRepository.save(grievance);
        assignmentRepository.save(assignment);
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

    @Transactional
    public void submitResolution(
            Long assignmentId,
            String remarks,
            MultipartFile proofImage) throws IOException {
        OfficerAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (proofImage == null || proofImage.isEmpty()) {
            throw new RuntimeException("Proof image is required");
        }
        if (proofImage.getSize() > 5 * 1024 * 1024 ||
                proofImage.getContentType() == null ||
                !proofImage.getContentType().startsWith("image/")) {
            throw new RuntimeException("Only image files under 5MB are allowed");
        }

        String uploadDir = "uploads/resolutions";
        Files.createDirectories(Paths.get(uploadDir));

        String original = proofImage.getOriginalFilename();
        String safeName = (original == null ? "proof" : original).replaceAll("[^a-zA-Z0-9._-]", "_");
        String fileName = System.currentTimeMillis() + "_" + safeName;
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

        List<OfficerAssignment> assignments = assignmentRepository.findByOfficerId(officerId);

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