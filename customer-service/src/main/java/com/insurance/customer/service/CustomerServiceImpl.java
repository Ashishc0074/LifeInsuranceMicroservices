package com.insurance.customer.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.insurance.customer.dto.CustomerRequest;
import com.insurance.customer.dto.CustomerResponse;
import com.insurance.customer.entity.Customer;
import com.insurance.customer.exception.BusinessValidationException;
import com.insurance.customer.exception.CustomerNotFoundException;
import com.insurance.customer.exception.DuplicateEmailException;
import com.insurance.customer.repository.CustomerRepository;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

	@Autowired
	private CustomerRepository customerRepository;

	// CREATE CUSTOMER
	@Override
	public CustomerResponse createCustomer(CustomerRequest request) {

		if (customerRepository.existsByEmail(request.getEmail())) {
			throw new DuplicateEmailException("Email already registered");
		}

		if (customerRepository.existsByMobile(request.getMobile())) {
			throw new BusinessValidationException("Mobile number already registered");
		}

		if (request.getKycId() != null && !request.getKycId().trim().isEmpty()
				&& customerRepository.existsByKycId(request.getKycId())) {

			throw new BusinessValidationException("KYC ID already registered");
		}

		Customer customer = new Customer();

		copyRequestToEntity(request, customer);

		Customer savedCustomer = customerRepository.save(customer);

		return convertToResponse(savedCustomer);
	}

	// GET CUSTOMER BY ID
	@Override
	@Transactional(readOnly = true)
	public CustomerResponse getCustomerById(Long customerId) {

		Customer customer = findCustomer(customerId);

		return convertToResponse(customer);
	}

	// GET ALL CUSTOMERS
	@Override
	@Transactional(readOnly = true)
	public List<CustomerResponse> getAllCustomers() {

		return customerRepository.findAll().stream().map(this::convertToResponse).collect(Collectors.toList());
	}

	// UPDATE CUSTOMER
	@Override
	public CustomerResponse updateCustomer(Long customerId, CustomerRequest request) {

		Customer customer = findCustomer(customerId);

		if (customerRepository.existsByEmailAndCustomerIdNot(request.getEmail(), customerId)) {

			throw new DuplicateEmailException("Email already belongs to another customer");
		}

		if (customerRepository.existsByMobileAndCustomerIdNot(request.getMobile(), customerId)) {

			throw new BusinessValidationException("Mobile number already belongs to another customer");
		}

		if (request.getKycId() != null && !request.getKycId().trim().isEmpty()
				&& customerRepository.existsByKycIdAndCustomerIdNot(request.getKycId(), customerId)) {

			throw new BusinessValidationException("KYC ID already belongs to another customer");
		}

		copyRequestToEntity(request, customer);

		Customer updatedCustomer = customerRepository.save(customer);

		return convertToResponse(updatedCustomer);
	}

	// DELETE CUSTOMER
	@Override
	public void deleteCustomer(Long customerId) {

		Customer customer = findCustomer(customerId);

		customerRepository.delete(customer);
	}

	// GET CUSTOMER BY EMAIL
	@Override
	@Transactional(readOnly = true)
	public CustomerResponse getCustomerByEmail(String email) {

		Customer customer = customerRepository.findByEmail(email)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found with email: " + email));

		return convertToResponse(customer);
	}

	// SEARCH CUSTOMER BY NAME
	@Override
	@Transactional(readOnly = true)
	public List<CustomerResponse> searchByName(String name) {

		return customerRepository.findAll().stream()
				.filter(c -> c.getName() != null && c.getName().toLowerCase().contains(name.toLowerCase()))
				.map(this::convertToResponse).collect(Collectors.toList());
	}

	// SEARCH CUSTOMER BY CITY
	@Override
	@Transactional(readOnly = true)
	public List<CustomerResponse> searchByCity(String city) {

		return customerRepository.findAll().stream()
				.filter(c -> c.getCity() != null && c.getCity().equalsIgnoreCase(city)).map(this::convertToResponse)
				.collect(Collectors.toList());
	}

	// PAGINATION AND SORTING
	@Override
	@Transactional(readOnly = true)
	public Page<CustomerResponse> getCustomersWithPagination(int page, int size, String sortBy, String direction) {

		if (page < 0 || size < 1 || size > 100) {
			throw new BusinessValidationException("Invalid pagination values");
		}

		String[] allowedFields = { "customerId", "name", "email", "city", "createdAt" };

		boolean validField = false;

		for (String field : allowedFields) {
			if (field.equals(sortBy)) {
				validField = true;
				break;
			}
		}

		if (!validField) {
			throw new BusinessValidationException("Invalid sorting field");
		}

		Sort.Direction sortDirection;

		try {
			sortDirection = Sort.Direction.fromString(direction);
		} catch (IllegalArgumentException ex) {
			throw new BusinessValidationException("Sort direction must be ASC or DESC");
		}

		Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

		return customerRepository.findAll(pageable).map(this::convertToResponse);
	}

	// ACTIVATE OR DEACTIVATE CUSTOMER
	@Override
	public CustomerResponse updateCustomerStatus(Long customerId, String status) {

		Customer customer = findCustomer(customerId);

		if (!"ACTIVE".equalsIgnoreCase(status) && !"INACTIVE".equalsIgnoreCase(status)) {

			throw new BusinessValidationException("Status must be ACTIVE or INACTIVE");
		}

		customer.setStatus(status.toUpperCase());

		return convertToResponse(customerRepository.save(customer));
	}

	// COMMON CUSTOMER LOOKUP
	private Customer findCustomer(Long customerId) {

		return customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));
	}

	// COPY REQUEST DATA TO ENTITY
	private void copyRequestToEntity(CustomerRequest request, Customer customer) {

		customer.setName(request.getName());
		customer.setEmail(request.getEmail());
		customer.setMobile(request.getMobile());
		customer.setGender(request.getGender());
		customer.setDob(request.getDob());
		customer.setAddress(request.getAddress());
		customer.setCity(request.getCity());
		customer.setState(request.getState());
		customer.setPincode(request.getPincode());
		customer.setKycId(request.getKycId());
	}

	// CONVERT ENTITY TO RESPONSE DTO
	private CustomerResponse convertToResponse(Customer customer) {

		CustomerResponse response = new CustomerResponse();

		response.setCustomerId(customer.getCustomerId());
		response.setName(customer.getName());
		response.setEmail(customer.getEmail());
		response.setMobile(customer.getMobile());
		response.setGender(customer.getGender());
		response.setDob(customer.getDob());
		response.setAddress(customer.getAddress());
		response.setCity(customer.getCity());
		response.setState(customer.getState());
		response.setPincode(customer.getPincode());
		response.setKycId(customer.getKycId());
		response.setStatus(customer.getStatus());
		response.setCreatedAt(customer.getCreatedAt());
		response.setUpdatedAt(customer.getUpdatedAt());

		return response;
	}
}