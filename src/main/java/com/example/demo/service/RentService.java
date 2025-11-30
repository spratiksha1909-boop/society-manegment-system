package com.example.demo.service;

import com.example.demo.model.Tenant;
import com.example.demo.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RentService {

    private final TenantRepository tenantRepository;

    @Autowired
    public RentService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    /**
     * Retrieves the tenant's payment status based on the authenticated username.
     * @param username The username of the currently logged-in user.
     * @return The Tenant object, if found.
     */
    public Optional<Tenant> getTenantStatusByUsername(String username) {
        // This is the CRITICAL STEP to fetch data for the correct user.
        return tenantRepository.findByUsername(username);
    }
}