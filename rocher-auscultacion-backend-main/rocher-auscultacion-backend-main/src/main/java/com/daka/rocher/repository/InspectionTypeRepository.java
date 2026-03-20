package com.daka.rocher.repository;

import com.daka.rocher.models.InspectionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InspectionTypeRepository extends JpaRepository<InspectionType, Long>, JpaSpecificationExecutor<InspectionType> {
}
