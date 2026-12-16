package com.devsu.demo.customer.infrastructure.persistence.jpa.repository;

import com.devsu.demo.customer.infrastructure.persistence.jpa.entity.CustomerEntity;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCustomerRepository extends JpaRepository<CustomerEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "person")
    Page<CustomerEntity> findAll(Pageable pageable);
}
