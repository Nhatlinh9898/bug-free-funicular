package com.embc.aiblockchain.service.company;

import com.embc.aiblockchain.dto.company.AffiliatedCompanyRequest;
import com.embc.aiblockchain.dto.company.BranchRequest;
import com.embc.aiblockchain.dto.company.BranchResponse;
import com.embc.aiblockchain.dto.company.CompanyBranchResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICompanyManagementService {
    
    // Company Management
    Page<CompanyBranchResponse> getAllCompanies(String companyType, String search, Pageable pageable);
    
    CompanyBranchResponse getCompanyById(Long id);
    
    CompanyBranchResponse getCompany(Long id);
    
    Page<CompanyBranchResponse> searchCompanies(String keyword, Pageable pageable);
    
    CompanyBranchResponse createCompany(AffiliatedCompanyRequest request);
    
    CompanyBranchResponse updateCompany(Long id, AffiliatedCompanyRequest request);
    
    void deleteCompany(Long id);
    
    // Branch Management
    BranchResponse createBranch(BranchRequest request);
    
    BranchResponse updateBranch(Long id, BranchRequest request);
    
    void deleteBranch(Long id);
    
    BranchResponse getBranch(Long id);
    
    Page<BranchResponse> getBranchesByCompany(Long companyId, Pageable pageable);
}
