// backend/src/main/java/com/CivicVision/controller/GrievanceController.java
package com.civicvision.controller;

import com.civicvision.dto.GrievanceDTO;
import com.civicvision.dto.StatusUpdateRequest;
import com.civicvision.model.Grievance;
import com.civicvision.model.User;
import com.civicvision.repository.GrievanceRepository;
import com.civicvision.service.GrievanceService;
import com.civicvision.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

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

    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GrievanceDTO> createGrievanceWithImage(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("location") String location,
            @RequestParam(value = "latitude", required = false) Double latitude,
            @RequestParam(value = "longitude", required = false) Double longitude,
            @RequestParam(value = "image", required = false) MultipartFile image,
            Authentication authentication) throws java.io.IOException {

        GrievanceDTO dto = new GrievanceDTO();
        dto.setCategoryId(categoryId);
        dto.setTitle(title);
        dto.setDescription(description);
        dto.setLocation(location);
        dto.setLatitude(latitude);
        dto.setLongitude(longitude);

        if (image != null && !image.isEmpty()) {
            if (image.getSize() > 5 * 1024 * 1024 ||
                    image.getContentType() == null ||
                    !image.getContentType().startsWith("image/")) {
                throw new IllegalArgumentException("Only image files under 5MB are allowed");
            }
            Path directory = Paths.get("uploads", "grievances");
            Files.createDirectories(directory);
            String original = image.getOriginalFilename();
            String safeName = (original == null ? "image" : original).replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = System.currentTimeMillis() + "_" + safeName;
            Files.write(directory.resolve(fileName), image.getBytes());
            dto.setImagePath("/uploads/grievances/" + fileName);
        }

        User user = userService.findByEmail(authentication.getName());
        GrievanceDTO created = grievanceService.createGrievance(dto, user);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    // @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<List<GrievanceDTO>> getAllGrievances() {
        List<GrievanceDTO> grievances = grievanceService.getAllGrievances();
        return ResponseEntity.ok(grievances);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<GrievanceDTO>> getGrievancesByUser(
            @PathVariable Long userId,
            Authentication authentication) {
        User requestUser = userService.findByEmail(authentication.getName());
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && !requestUser.getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(grievanceService.getGrievancesByUserId(userId));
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
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER')")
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
            @RequestBody(required = false) String remark,
            Authentication authentication) {
        Grievance grievance = grievanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grievance not found"));
        User user = userService.findByEmail(authentication.getName());
        if (!grievance.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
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