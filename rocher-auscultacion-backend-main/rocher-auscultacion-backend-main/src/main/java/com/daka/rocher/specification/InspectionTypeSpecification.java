package com.daka.rocher.specification;

import com.daka.rocher.models.InspectionType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class InspectionTypeSpecification {

    public static Specification<InspectionType> withInspectionType(String inspectionType) {
        return (root, query, cb) -> 
            !StringUtils.hasText(inspectionType) ? null : cb.equal(root.get("inspectionType"), inspectionType);
    }

    public static Specification<InspectionType> withStatus(String status) {
        return (root, query, cb) -> 
            !StringUtils.hasText(status) ? null : cb.equal(root.get("status"), status);
    }
}