package com.vcf.virtual_career_fair_backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.vcf.virtual_career_fair_backend.model.Resume;
import com.vcf.virtual_career_fair_backend.repository.ResumeRepository;

@Service
public class ResumeService {

    @Autowired
    private ResumeRepository resumeRepository;

    public Resume uploadResume(MultipartFile file,
            String company, String fairName,
            String email, String name) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IOException("No file selected");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null
                || originalFileName.trim().isEmpty()) {
            throw new IOException("Invalid file name");
        }

        // ✅ Clean filename — remove spaces and special chars
        String cleanFileName = originalFileName
            .replaceAll("\\s+", "_")
            .replaceAll("[^a-zA-Z0-9._-]", "");

        String storedFileName = UUID.randomUUID()
            + "_" + cleanFileName;

        // ✅ Build upload path using projectRoot — always correct
        //    no matter where the project is located on disk
        String projectRoot = System.getProperty("user.dir");
        Path uploadPath = Paths.get(projectRoot)
            .resolve("uploads")
            .resolve("resumes")
            .toAbsolutePath()
            .normalize();

        Files.createDirectories(uploadPath);

        Path targetLocation = uploadPath.resolve(storedFileName);
        Files.copy(file.getInputStream(), targetLocation,
            StandardCopyOption.REPLACE_EXISTING);

        // ✅ Store ONLY the filename — never the full path
        //    Controller rebuilds the full path using projectRoot
        Resume resume = new Resume();
        resume.setFileName(originalFileName);
        resume.setFilePath(storedFileName);   // ← only filename!
        resume.setCompany(company);
        resume.setFairName(fairName);
        resume.setStudentEmail(email);
        resume.setStudentName(name);
        resume.setStatus("Pending");
        resume.setUploadedAt(LocalDateTime.now());

        return resumeRepository.save(resume);
    }

    public List<Resume> getResumesByStudentEmail(
            String studentEmail) {
        return resumeRepository.findByStudentEmail(studentEmail);
    }

    public List<Resume> getAllResumes() {
        return resumeRepository.findAll();
    }

    public Resume updateResumeStatus(Long id, String status) {
        Resume resume = resumeRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Resume not found"));
        resume.setStatus(status);
        return resumeRepository.save(resume);
    }
}