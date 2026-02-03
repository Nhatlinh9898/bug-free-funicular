package com.embc.aiblockchain.repository.company;

import com.embc.aiblockchain.model.company.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
    Optional<Branch> findByBranchCode(String branchCode);
    Optional<Branch> findByBranchName(String branchName);
    List<Branch> findByCompanyId(Long companyId);
    List<Branch> findByCompanyIdAndIsActiveTrue(Long companyId);
    List<Branch> findByBranchCodeContainingIgnoreCase(String searchTerm);
    List<Branch> findByBranchNameContainingIgnoreCase(String searchTerm);
    List<Branch> findByBranchType(String branchType);
}
