package com.insurance.customer.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.insurance.customer.dto.CustomerRequest;
import com.insurance.customer.dto.CustomerResponse;
import com.insurance.customer.service.CustomerService;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    // 1. REGISTER CUSTOMER
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CustomerRequest request) {

        CustomerResponse response =
                customerService.createCustomer(request);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }

    // 2. GET CUSTOMER BY ID
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                customerService.getCustomerById(customerId));
    }

    // 3. GET ALL CUSTOMERS
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        return ResponseEntity.ok(
                customerService.getAllCustomers());
    }

    // 4. UPDATE CUSTOMER
    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long customerId,
            @Valid @RequestBody CustomerRequest request) {

        return ResponseEntity.ok(
                customerService.updateCustomer(customerId, request));
    }

    // 5. DELETE CUSTOMER
    @DeleteMapping("/{customerId}")
    public ResponseEntity<String> deleteCustomer(
            @PathVariable Long customerId) {

        customerService.deleteCustomer(customerId);

        return ResponseEntity.ok(
                "Customer deleted successfully");
    }

    // 6. GET CUSTOMER BY EMAIL
    @GetMapping("/email/{email}")
    public ResponseEntity<CustomerResponse> getCustomerByEmail(
            @PathVariable String email) {

        return ResponseEntity.ok(
                customerService.getCustomerByEmail(email));
    }

    // 7. SEARCH BY NAME
    @GetMapping("/search/name")
    public ResponseEntity<List<CustomerResponse>> searchByName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                customerService.searchByName(name));
    }

    // 8. SEARCH BY CITY
    @GetMapping("/search/city")
    public ResponseEntity<List<CustomerResponse>> searchByCity(
            @RequestParam String city) {

        return ResponseEntity.ok(
                customerService.searchByCity(city));
    }

    // 9. PAGINATION AND SORTING
    @GetMapping("/pagination")
    public ResponseEntity<Page<CustomerResponse>> getCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "customerId") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        return ResponseEntity.ok(
                customerService.getCustomersWithPagination(
                        page, size, sortBy, direction));
    }

    // 10. ACTIVATE / DEACTIVATE CUSTOMER
    @PatchMapping("/{customerId}/status")
    public ResponseEntity<CustomerResponse> updateStatus(
            @PathVariable Long customerId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                customerService.updateCustomerStatus(
                        customerId, status));
    }
}