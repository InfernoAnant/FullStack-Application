package com.admitflow.Application.Repo;

import com.admitflow.Application.Entity.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicantRepo extends JpaRepository<Applicant, Long> {

    boolean existsByInstitutionIdAndEmail(Long institutionId, String email);

    boolean existsByInstitutionIdAndMobile(Long institutionId, String mobile);

    boolean existsByInstitutionIdAndCetRollNo(Long institutionId, String cetRollNo);
}