package com.lawn.main.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lawn.main.model.Role;
import com.lawn.main.model.User;

public interface UserRepository extends JpaRepository<User, Integer> {

	boolean existsByUsername(String username);
	boolean existsByEmail(String email);
	Optional<User> findByUsername(String username);
	List<User> findByRoleIn(List<Role> roles);
}