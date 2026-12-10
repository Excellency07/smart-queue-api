package com.backend.smart_queue_system.dao.repository;

import com.backend.smart_queue_system.dao.entity.Customer;
import com.backend.smart_queue_system.model.enums.CustomerStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface QueueRepository extends JpaRepository<Customer, UUID> {
    Optional<Customer> findFirstByStatusOrderByCreatedAtAsc(CustomerStatus status);

    List<Customer> findByStatusOrderByCreatedAtAsc(CustomerStatus status);

    @Query(
        value = "SELECT id FROM queue_lock WHERE id = 1 FOR UPDATE",
        nativeQuery = true
    )
    Integer acquireQueueLock();

	int countByStatus(CustomerStatus status);

    List<Customer> findAllByOrderByCreatedAtAsc();
}
