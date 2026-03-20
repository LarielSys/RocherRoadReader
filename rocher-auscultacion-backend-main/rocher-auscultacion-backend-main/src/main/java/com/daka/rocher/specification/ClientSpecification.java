package com.daka.rocher.specification;

import com.daka.rocher.models.Client;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class ClientSpecification {

    public static Specification<Client> withIdentifier(String identifier) {
        return (root, query, cb) -> 
            !StringUtils.hasText(identifier) ? null : cb.equal(root.get("identifier"), identifier);
    }

    public static Specification<Client> withName(String name) {
        return (root, query, cb) -> 
            !StringUtils.hasText(name) ? null : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Client> withRfc(String rfc) {
        return (root, query, cb) -> 
            !StringUtils.hasText(rfc) ? null : cb.equal(root.get("rfc"), rfc);
    }

    public static Specification<Client> withCity(String city) {
        return (root, query, cb) -> 
            !StringUtils.hasText(city) ? null : cb.like(cb.lower(root.get("city")), "%" + city.toLowerCase() + "%");
    }
}