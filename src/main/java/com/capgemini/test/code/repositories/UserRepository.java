package com.capgemini.test.code.repositories;

import com.capgemini.test.code.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmailIgnoreCase(String email);
    @Query("select u from User u where u.id = :id and u.room.id = :roomId")
    Optional<User> findByIdAndRoomId(@Param("id") Long id, @Param("roomId") Long roomId);
}
