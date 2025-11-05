package com.lawn.main.service;

import com.lawn.main.dto.CustomerSearchDto;
import com.lawn.main.model.Customer;
import com.lawn.main.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CustomerService {
	private final CustomerRepository repo;
	public CustomerService(CustomerRepository repo){this.repo=repo;}
	
	public List<CustomerSearchDto> search( Integer cid,Integer uid,String name,String email,String phone,String address ){
		return repo.search(cid,uid,name,email,phone,address);
	}

	public Integer getCustomerIdByUserId(Integer userId) {
		Customer customer = repo.getById(userId);
		return customer.getCustomerId();
	}
}
