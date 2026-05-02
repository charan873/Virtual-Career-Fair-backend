package com.vcf.virtual_career_fair_backend.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.vcf.virtual_career_fair_backend.model.Resume;
import com.vcf.virtual_career_fair_backend.service.ResumeService;

@RestController
@RequestMapping("/api/resumes")
@CrossOrigin(origins = "*")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("company") String company,
            @RequestParam("fairName") String fairName,
            @RequestParam("email") String email,
            @RequestParam("name") String name) {

        try {
            Resume savedResume = resumeService.uploadResume(
                file, company, fairName, email, name);
            return ResponseEntity.ok(savedResume);
        } catch (IOException e) {
            return ResponseEntity.badRequest()
                .body("Resume upload failed: " + e.getMessage());
        }
    }

    @GetMapping("/student/{email}")
    public ResponseEntity<List<Resume>> getStudentResumes(
            @PathVariable String email) {
        return ResponseEntity.ok(
            resumeService.getResumesByStudentEmail(email));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Resume>> getAllResumes() {
        return ResponseEntity.ok(resumeService.getAllResumes());
    }

    @PutMapping("/status/{id}")
    public ResponseEntity<?> updateResumeStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            String status = body.get("status");
            Resume updated = resumeService.updateResumeStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("Failed to update status: " + e.getMessage());
        }
    }

    // ── FIXED download method ─────────────────────────────────
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable Long id) {
        try {
            Resume resume = resumeService.getAllResumes().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                    new RuntimeException("Resume not found"));

            // ✅ FIX: Build path using ONLY projectRoot +
            //    uploads/resumes + storedFileName
            //    ResumeService already stores ONLY the filename
            //    in filePath — so we must NOT add uploads/resumes
            //    again. We get the upload dir from service directly.
            String projectRoot = System.getProperty("user.dir");
            Path filePath = Paths.get(projectRoot)
                .resolve("uploads")
                .resolve("resumes")
                .resolve(resume.getFilePath())  // just filename
                .normalize();

            // ✅ Safety check — path must stay inside uploads/resumes
            Path uploadsRoot = Paths.get(projectRoot)
                .resolve("uploads")
                .resolve("resumes")
                .normalize();

            if (!filePath.startsWith(uploadsRoot)) {
                return ResponseEntity.badRequest().build();
            }

            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/pdf";
            }

            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\""
                    + resume.getFileName() + "\"")
                .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}