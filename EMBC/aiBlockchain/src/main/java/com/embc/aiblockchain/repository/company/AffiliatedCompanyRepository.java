package com.embc.aiblockchain.repository.company;

import com.embc.aiblockchain.model.company.AffiliatedCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AffiliatedCompanyRepository extends JpaRepository<AffiliatedCompany, Long> {
    Optional<AffiliatedCompany> findByCompanyCode(String companyCode);
    Optional<AffiliatedCompany> findByCompanyName(String companyName);
    List<AffiliatedCompany> findByIsActiveTrue();
    List<AffiliatedCompany> findByCompanyType(String companyType);
    List<AffiliatedCompany> findByCompanyCodeContainingIgnoreCase(String searchTerm);
    List<AffiliatedCompany> findByCompanyNameContainingIgnoreCase(String searchTerm);
}
