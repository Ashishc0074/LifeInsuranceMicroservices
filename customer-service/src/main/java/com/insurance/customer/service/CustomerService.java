package com.insurance.customer.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.insurance.customer.dto.CustomerRequest;
import com.insurance.customer.dto.CustomerResponse;

public interface CustomerService {

	CustomerResponse createCustomer(CustomerRequest request);

	CustomerResponse getCustomerById(Long customerId);

	List<CustomerResponse> getAllCustomers();

	CustomerResponse updateCustomer(Long customerId, CustomerRequest request);

	void deleteCustomer(Long customerId);

	CustomerResponse getCustomerByEmail(String email);

	List<CustomerResponse> searchByName(String name);

	List<CustomerResponse> searchByCity(String city);

	Page<CustomerResponse> getCustomersWithPagination(int page, int size, String sortBy, String direction);

	CustomerResponse updateCustomerStatus(Long customerId, String status);
}