package org.example.ainust.service;

import java.util.List;

import org.example.ainust.entity.Organization;
import org.example.ainust.mapper.OrganizationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrganizationService {
    @Autowired
    private OrganizationMapper organizationMapper;

    public List<Organization> getOrganizations() {
        return organizationMapper.selectAll();
    }
     public Organization getOrganizationById(String id) {
        return organizationMapper.selectById(id);
    }
 
}
