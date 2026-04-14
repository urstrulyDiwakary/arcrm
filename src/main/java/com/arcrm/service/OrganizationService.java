package com.arcrm.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.Organization;
import com.arcrm.repository.OrganizationRepo;

@Service
public class OrganizationService {
	
	@Autowired
	private OrganizationRepo organizationRepo;
	
	
	public Organization saveOrganization(Organization organization) {
		return organizationRepo.save(organization);
	}

}
