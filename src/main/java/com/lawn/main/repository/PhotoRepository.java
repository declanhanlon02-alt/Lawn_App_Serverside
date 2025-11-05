package com.lawn.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lawn.main.model.Payment;
import com.lawn.main.model.Photo;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Integer> {
	
	
}
