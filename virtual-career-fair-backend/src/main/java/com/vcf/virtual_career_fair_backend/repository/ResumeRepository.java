package com.vcf.virtual_career_fair_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vcf.virtual_career_fair_backend.model.Resume;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByStudentEmail(String studentEmail);
}