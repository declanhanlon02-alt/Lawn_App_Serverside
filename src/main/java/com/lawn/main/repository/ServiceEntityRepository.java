package com.lawn.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lawn.main.model.ServiceEntity;

public interface ServiceEntityRepository extends JpaRepository<ServiceEntity, Integer> {
    
}