package org.example.ainust.controller;

import java.util.List;

import org.example.ainust.entity.Organization;
import org.example.ainust.service.OrganizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OrganizationController {
    @Autowired
    private OrganizationService organizationService;

    @GetMapping("/organizations")
    public List<Organization> getOrganizations() {
        return organizationService.getOrganizations();
    }
    @GetMapping("/organizations/{id}")
    public Organization getOrganizationById(@PathVariable String id) {
        return organizationService.getOrganizationById(id);
    }
}
