package com.daka.rocher.specification;

import com.daka.rocher.enums.Direction;
import com.daka.rocher.enums.LaneType;
import com.daka.rocher.models.Lane;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class LaneSpecification {

    public static Specification<Lane> withLaneKey(String laneKey) {
        return (root, query, cb) ->
                !StringUtils.hasText(laneKey) ? null : cb.equal(root.get("laneKey"), laneKey);
    }

    public static Specification<Lane> withLaneType(LaneType laneType) {
        return (root, query, cb) ->
                laneType == null ? null : cb.equal(root.get("laneType"), laneType);
    }

    public static Specification<Lane> withDirection(Direction direction) {
        return (root, query, cb) ->
                direction == null ? null : cb.equal(root.get("direction"), direction);
    }
}