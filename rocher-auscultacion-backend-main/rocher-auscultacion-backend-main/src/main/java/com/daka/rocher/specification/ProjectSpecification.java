package com.daka.rocher.specification;

import com.daka.rocher.models.Project;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class ProjectSpecification {

    public static Specification<Project> withClientId(Long clientId) {
        return (root, query, cb) ->
                clientId == null ? null : cb.equal(root.get("client").get("id"), clientId);
    }

    public static Specification<Project> withWork(String work) {
        return (root, query, cb) ->
                !StringUtils.hasText(work) ? null : cb.like(cb.lower(root.get("work")), "%" + work.toLowerCase() + "%");
    }

    public static Specification<Project> withSection(String section) {
        return (root, query, cb) ->
                !StringUtils.hasText(section) ? null : cb.like(cb.lower(root.get("section")), "%" + section.toLowerCase() + "%");
    }

    public static Specification<Project> withHighway(String highwayRoad) {
        return (root, query, cb) ->
                !StringUtils.hasText(highwayRoad) ? null : cb.like(cb.lower(root.get("highwayRoad")), "%" + highwayRoad.toLowerCase() + "%");
    }

    public static Specification<Project> withInspectionType(String inspectionType) {
        return (root, query, cb) ->
                !StringUtils.hasText(inspectionType) ? null : cb.like(cb.lower(root.get("inspectionType")), "%" + inspectionType.toLowerCase() + "%");
    }

    public static Specification<Project> withDirection(String direction) {
        return (root, query, cb) ->
                !StringUtils.hasText(direction) ? null : cb.like(cb.lower(root.get("direction")), "%" + direction.toLowerCase() + "%");
    }
}