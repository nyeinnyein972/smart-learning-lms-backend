package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.hmi.s_lms.entity.Batch;
import com.hmi.s_lms.entity.Organization;
import com.hmi.s_lms.repository.BatchRepository;
import com.hmi.s_lms.repository.OrganizationRepository;

@Service
public class BatchServiceImpl implements BatchService {
    
    private final BatchRepository batchRepository;
    private final OrganizationRepository organizationRepository;  

    public BatchServiceImpl(BatchRepository batchRepository, 
                            OrganizationRepository organizationRepository) {
        this.batchRepository = batchRepository;
        this.organizationRepository = organizationRepository;
    }

    @Override
    public Batch createBatch(Batch batch, String orgSlug) {
        Organization organization = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
        
        batch.setOrganization(organization);
        
        if (batch.getJoinCode() == null || batch.getJoinCode().isEmpty()) {
            batch.setJoinCode(generateJoinCode());
        }
        
        return batchRepository.save(batch);
    }

    @Override
    public List<Batch> getAllBatches(String orgSlug) {
        Organization organization = organizationRepository.findBySlug(orgSlug)
                .orElseThrow(() -> new RuntimeException("Organization not found with slug: " + orgSlug));
        
        return batchRepository.findByOrganizationId(organization.getId());
    }

    @Override
    public Optional<Batch> getBatchById(Long id) {
        return batchRepository.findById(id);
    }

    @Override
    public Batch updateBatch(Batch batch, Long id) {
        Batch existing = batchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Batch not found with id: " + id));
        
        existing.setName(batch.getName());
        existing.setYear(batch.getYear());
        
        if (batch.getJoinCode() != null && !batch.getJoinCode().isEmpty()) {
            existing.setJoinCode(batch.getJoinCode());
        }
        
        
        return batchRepository.save(existing);
    }

    @Override
    public void deleteBatch(Long id) {
        if (!batchRepository.existsById(id)) {
            throw new RuntimeException("Batch not found with id: " + id);
        }
        batchRepository.deleteById(id);
    }

    @Override
    public Optional<Batch> getBatchByJoinCode(String joinCode) {
        return batchRepository.findByJoinCode(joinCode);
    }
    
    private String generateJoinCode() {
        return "BATCH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

	


}