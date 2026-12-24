package com.admitflow.Application.Repo;

import com.admitflow.Application.Entity.Application;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepo extends JpaRepository<Application, Long> {

    Optional<Application> findByApplicationIdAndInstitutionId(Long applicationId, Long institutionId);
}