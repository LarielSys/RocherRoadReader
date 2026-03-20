package com.daka.rocher.specification;

import com.daka.rocher.security.models.User;
import com.daka.rocher.enums.RoleName;
import com.daka.rocher.enums.State;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.JoinType;

import java.util.Set;

public class UserSpecifications {

    public static Specification<User> withIds(Set<Long> ids) {
        return (root, query, cb) ->
                ids == null || ids.isEmpty() ?
                        cb.conjunction() :
                        root.get("id").in(ids);
    }

    public static Specification<User> withFirstName(String firstName) {
        return (root, query, cb) ->
                !StringUtils.hasText(firstName) ?
                        cb.conjunction() :
                        cb.like(cb.lower(root.get("firstName")), "%" + firstName.toLowerCase() + "%");
    }

    public static Specification<User> withPaternalLastName(String paternalLastName) {
        return (root, query, cb) ->
                !StringUtils.hasText(paternalLastName) ?
                        cb.conjunction() :
                        cb.like(cb.lower(root.get("paternalLastName")), "%" + paternalLastName.toLowerCase() + "%");
    }

    public static Specification<User> withMaternalLastName(String maternalLastName) {
        return (root, query, cb) ->
                !StringUtils.hasText(maternalLastName) ?
                        cb.conjunction() :
                        cb.like(cb.lower(root.get("maternalLastName")), "%" + maternalLastName.toLowerCase() + "%");
    }

    public static Specification<User> withPhone(String phone) {
        return (root, query, cb) ->
                !StringUtils.hasText(phone) ?
                        cb.conjunction() :
                        cb.like(root.get("phone"), "%" + phone + "%");
    }

    public static Specification<User> withEmail(String email) {
        return (root, query, cb) ->
                !StringUtils.hasText(email) ?
                        cb.conjunction() :
                        cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%");
    }

    public static Specification<User> withRole(RoleName role) {
        return (root, query, cb) ->
                role == null ?
                        cb.conjunction() :
                        cb.equal(root.join("role", JoinType.LEFT).get("name"), role);
    }

    public static Specification<User> withState(State state) {
        return (root, query, cb) ->
                state == null ?
                        cb.conjunction() :
                        cb.equal(root.get("state"), state);
    }

    public static Specification<User> withStates(Set<State> states) {
        return (root, query, cb) ->
                states == null || states.isEmpty() ?
                        cb.conjunction() :
                        root.get("state").in(states);
    }
}