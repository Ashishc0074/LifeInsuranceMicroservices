package com.insurance.customer.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.insurance.customer.entity.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

	Optional<Customer> findByEmail(String email);

	Optional<Customer> findByMobile(String mobile);

	boolean existsByEmail(String email);

	boolean existsByMobile(String mobile);

	boolean existsByKycId(String kycId);

	boolean existsByEmailAndCustomerIdNot(String email, Long customerId);

	boolean existsByMobileAndCustomerIdNot(String mobile, Long customerId);

	boolean existsByKycIdAndCustomerIdNot(String kycId, Long customerId);

}