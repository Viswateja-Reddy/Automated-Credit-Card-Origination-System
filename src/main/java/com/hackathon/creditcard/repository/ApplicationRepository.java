package com.hackathon.creditcard.repository;

import com.hackathon.creditcard.entity.Application;
import com.hackathon.creditcard.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByNationalIdAndStatus(String nationalId, ApplicationStatus status);
}
