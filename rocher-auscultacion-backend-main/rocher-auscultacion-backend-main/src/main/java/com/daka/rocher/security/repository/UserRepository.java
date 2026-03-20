package com.daka.rocher.security.repository;

import com.daka.rocher.enums.State;
import com.daka.rocher.security.models.User;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    // Custom method to check email existence excluding a specific user
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END " +
            "FROM User u WHERE u.email = :email AND u.id != :excludeUserId")
    boolean existsByEmailAndIdNot(@Param("email") String email,
                                  @Param("excludeUserId") Long excludeUserId);

    @Query("SELECT u FROM User u JOIN FETCH u.role WHERE u.email = :email")
    Optional<User> findByEmailWithRole(@Param("email") String email);

    @Query("SELECT u FROM User u JOIN FETCH u.role WHERE u.email = :identifier OR u.username = :identifier")
    Optional<User> findByEmailOrUsernameWithRole(@Param("identifier") String identifier);

    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.state = :newState WHERE u.id = :userId")
    int setUserState(@Param("userId") Long id, @Param("newState") State state);

    Page<User> findByState(State state, Pageable pageable);

    Page<User> findAll(Pageable pageable);

    Page<User> findByStateIn(Set<State> states, Pageable pageable);

    @Query(value = "SELECT * FROM usuarios ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Optional<User> findRandomUser();
}
