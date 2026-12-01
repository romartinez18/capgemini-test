package com.capgemini.test.code.repositories;

import com.capgemini.test.code.domain.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
}
