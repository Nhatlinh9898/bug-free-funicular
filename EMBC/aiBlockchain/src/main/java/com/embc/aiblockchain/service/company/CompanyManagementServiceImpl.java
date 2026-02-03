package com.embc.aiblockchain.service.company;

import com.embc.aiblockchain.dto.company.*;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.company.AffiliatedCompany;
import com.embc.aiblockchain.model.company.Branch;
import com.embc.aiblockchain.repository.company.AffiliatedCompanyRepository;
import com.embc.aiblockchain.repository.company.BranchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyManagementServiceImpl implements ICompanyManagementService {

    private final AffiliatedCompanyRepository companyRepository;
    private final BranchRepository branchRepository;

    @Override
    public Page<CompanyBranchResponse> getAllCompanies(String companyType, String search, Pageable pageable) {
        if (search != null && !search.trim().isEmpty()) {
            return companyRepository.searchCompanies(search, pageable)
                .map(this::convertToResponse);
        } else if (companyType != null && !companyType.trim().isEmpty()) {
            return companyRepository.findByCompanyType(companyType, pageable)
                .map(this::convertToResponse);
        } else {
            return companyRepository.findAll(pageable)
                .map(this::convertToResponse);
        }
    }

    @Override
    public CompanyBranchResponse getCompanyById(Long id) {
        return companyRepository.findById(id)
            .map(this::convertToResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));
    }

    @Override
    public CompanyBranchResponse getCompany(Long id) {
        return getCompanyById(id);
    }

    @Override
    public Page<CompanyBranchResponse> searchCompanies(String keyword, Pageable pageable) {
        return companyRepository.searchCompanies(keyword, pageable)
            .map(this::convertToResponse);
    }

    @Override
    @Transactional
    public CompanyBranchResponse createCompany(AffiliatedCompanyRequest request) {
        log.info("Creating new company: {}", request.getCompanyName());
        
        AffiliatedCompany company = new AffiliatedCompany();
        company.setCompanyCode(request.getCompanyCode());
        company.setCompanyName(request.getCompanyName());
        company.setCompanyType(request.getCompanyType());
        company.setTaxCode(request.getTaxCode());
        company.setAddress(request.getAddress());
        company.setPhoneNumber(request.getPhoneNumber());
        company.setEmail(request.getEmail());
        company.setWebsite(request.getWebsite());
        company.setLegalRepresentative(request.getLegalRepresentative());
        company.setDescription(request.getDescription());
        company.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        
        company = companyRepository.save(company);
        log.info("Created company with ID: {}", company.getId());
        
        return convertToResponse(company);
    }

    @Override
    @Transactional
    public CompanyBranchResponse updateCompany(Long id, AffiliatedCompanyRequest request) {
        log.info("Updating company with ID: {}", id);
        
        AffiliatedCompany company = companyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
            
        company.setCompanyName(request.getCompanyName());
        company.setCompanyType(request.getCompanyType());
        company.setTaxCode(request.getTaxCode());
        company.setAddress(request.getAddress());
        company.setPhoneNumber(request.getPhoneNumber());
        company.setEmail(request.getEmail());
        company.setWebsite(request.getWebsite());
        company.setLegalRepresentative(request.getLegalRepresentative());
        company.setDescription(request.getDescription());
        if (request.getIsActive() != null) {
            company.setIsActive(request.getIsActive());
        }
        
        company = companyRepository.save(company);
        log.info("Updated company with ID: {}", company.getId());
        
        return convertToResponse(company);
    }

    @Override
    @Transactional
    public void deleteCompany(Long id) {
        log.info("Deleting company with ID: {}", id);
        
        if (!companyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Company", "id", id);
        }
        
        companyRepository.deleteById(id);
        log.info("Deleted company with ID: {}", id);
    }

    @Override
    @Transactional
    public BranchResponse createBranch(BranchRequest request) {
        log.info("Creating new branch for company ID: {}", request.getCompanyId());
        
        AffiliatedCompany company = companyRepository.findById(request.getCompanyId())
            .orElseThrow(() -> new ResourceNotFoundException("Company", "id", request.getCompanyId()));
            
        Branch branch = new Branch();
        branch.setBranchCode(request.getBranchCode());
        branch.setBranchName(request.getBranchName());
        branch.setBranchType(request.getBranchType());
        branch.setCompany(company);
        branch.setAddress(request.getAddress());
        branch.setPhoneNumber(request.getPhoneNumber());
        branch.setEmail(request.getEmail());
        branch.setManagerName(request.getManagerName());
        branch.setManagerPhone(request.getManagerPhone());
        branch.setDescription(request.getDescription());
        branch.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        
        branch = branchRepository.save(branch);
        log.info("Created branch with ID: {} for company ID: {}", branch.getId(), company.getId());
        
        return convertToBranchResponse(branch);
    }

    @Override
    @Transactional
    public BranchResponse updateBranch(Long id, BranchRequest request) {
        log.info("Updating branch with ID: {}", id);
        
        Branch branch = branchRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Branch not found with id: " + id));
            
        if (request.getCompanyId() != null && !request.getCompanyId().equals(branch.getCompany().getId())) {
            AffiliatedCompany company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + request.getCompanyId()));
            branch.setCompany(company);
        }
        
        if (request.getBranchName() != null) branch.setBranchName(request.getBranchName());
        if (request.getBranchType() != null) branch.setBranchType(request.getBranchType());
        if (request.getAddress() != null) branch.setAddress(request.getAddress());
        if (request.getPhoneNumber() != null) branch.setPhoneNumber(request.getPhoneNumber());
        if (request.getEmail() != null) branch.setEmail(request.getEmail());
        if (request.getManagerName() != null) branch.setManagerName(request.getManagerName());
        if (request.getManagerPhone() != null) branch.setManagerPhone(request.getManagerPhone());
        if (request.getDescription() != null) branch.setDescription(request.getDescription());
        if (request.getIsActive() != null) branch.setIsActive(request.getIsActive());
        
        branch = branchRepository.save(branch);
        log.info("Updated branch with ID: {}", branch.getId());
        
        return convertToBranchResponse(branch);
    }

    @Override
    @Transactional
    public void deleteBranch(Long id) {
        log.info("Deleting branch with ID: {}", id);
        
        if (!branchRepository.existsById(id)) {
            throw new ResourceNotFoundException("Branch", "id", id);
        }
        
        branchRepository.deleteById(id);
        log.info("Deleted branch with ID: {}", id);
    }

    @Override
    public BranchResponse getBranch(Long id) {
        log.debug("Fetching branch with ID: {}", id);
        
        return branchRepository.findById(id)
            .map(this::convertToBranchResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Branch", "id", id));
    }

    @Override
    public Page<BranchResponse> getBranchesByCompany(Long companyId, Pageable pageable) {
        log.debug("Fetching branches for company ID: {}", companyId);
        
        if (!companyRepository.existsById(companyId)) {
            throw new ResourceNotFoundException("Company", "id", companyId);
        }
        
        return branchRepository.findByCompanyId(companyId, pageable)
            .map(this::convertToBranchResponse);
    }

    private CompanyBranchResponse convertToResponse(AffiliatedCompany company) {
        return CompanyBranchResponse.builder()
            .id(company.getId())
            .companyCode(company.getCompanyCode())
            .companyName(company.getCompanyName())
            .companyType(company.getCompanyType())
            .taxCode(company.getTaxCode())
            .address(company.getAddress())
            .phoneNumber(company.getPhoneNumber())
            .email(company.getEmail())
            .website(company.getWebsite())
            .legalRepresentative(company.getLegalRepresentative())
            .description(company.getDescription())
            .isActive(company.getIsActive())
            .createdAt(company.getCreatedAt())
            .updatedAt(company.getUpdatedAt())
            .build();
    }

    private BranchResponse convertToBranchResponse(Branch branch) {
        return BranchResponse.builder()
            .id(branch.getId())
            .branchCode(branch.getBranchCode())
            .branchName(branch.getBranchName())
            .branchType(branch.getBranchType())
            .address(branch.getAddress())
            .phoneNumber(branch.getPhoneNumber())
            .email(branch.getEmail())
            .managerName(branch.getManagerName())
            .managerPhone(branch.getManagerPhone())
            .description(branch.getDescription())
            .isActive(branch.getIsActive())
            .companyId(branch.getCompany().getId())
            .companyName(branch.getCompany().getCompanyName())
            .createdAt(branch.getCreatedAt())
            .updatedAt(branch.getUpdatedAt())
            .build();
    }
}
