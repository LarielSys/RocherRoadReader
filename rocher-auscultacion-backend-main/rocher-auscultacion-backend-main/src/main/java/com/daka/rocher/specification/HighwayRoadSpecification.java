package com.daka.rocher.specification;

import com.daka.rocher.models.HighwayRoad;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class HighwayRoadSpecification {

    public static Specification<HighwayRoad> withIdentifier(String identifier) {
        return (root, query, cb) -> 
            !StringUtils.hasText(identifier) ? null : cb.equal(root.get("identifier"), identifier);
    }

    public static Specification<HighwayRoad> withName(String name) {
        return (root, query, cb) -> 
            !StringUtils.hasText(name) ? null : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<HighwayRoad> withType(String type) {
        return (root, query, cb) -> 
            !StringUtils.hasText(type) ? null : cb.equal(root.get("type"), type);
    }
}