package com.embc.aiblockchain.service.company;

import com.embc.aiblockchain.dto.company.CompanyStatisticsResponse;
import com.embc.aiblockchain.model.company.AffiliatedCompany;
import com.embc.aiblockchain.model.company.Branch;
import com.embc.aiblockchain.repository.company.AffiliatedCompanyRepository;
import com.embc.aiblockchain.repository.company.BranchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyStatisticsServiceTest {

    @Mock
    private AffiliatedCompanyRepository companyRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private CompanyStatisticsService statisticsService;

    private AffiliatedCompany company1;
    private AffiliatedCompany company2;
    private Branch branch1;
    private Branch branch2;

    @BeforeEach
    void setUp() {
        company1 = new AffiliatedCompany();
        company1.setId(1L);
        company1.setCompanyCode("C001");
        company1.setCompanyName("Company 1");
        company1.setCompanyType("SUPPLIER");
        company1.setTaxCode("1234567890");
        company1.setActive(true);
        company1.setCreatedAt(LocalDateTime.now().minusMonths(2));
        company1.setUpdatedAt(LocalDateTime.now());

        company2 = new AffiliatedCompany();
        company2.setId(2L);
        company2.setCompanyCode("C002");
        company2.setCompanyName("Company 2");
        company2.setCompanyType("CUSTOMER");
        company2.setTaxCode("0987654321");
        company2.setActive(false);
        company2.setCreatedAt(LocalDateTime.now().minusMonths(1));
        company2.setUpdatedAt(LocalDateTime.now());

        branch1 = new Branch();
        branch1.setId(1L);
        branch1.setBranchCode("B001");
        branch1.setBranchName("Branch 1");
        branch1.setBranchType("BRANCH");
        branch1.setCompany(company1);
        branch1.setActive(true);
        branch1.setCreatedAt(LocalDateTime.now().minusMonths(1));
        branch1.setUpdatedAt(LocalDateTime.now());

        branch2 = new Branch();
        branch2.setId(2L);
        branch2.setBranchCode("B002");
        branch2.setBranchName("Branch 2");
        branch2.setBranchType("WAREHOUSE");
        branch2.setCompany(company1);
        branch2.setActive(false);
        branch2.setCreatedAt(LocalDateTime.now().minusDays(15));
        branch2.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void getCompanyStatistics_ShouldReturnCorrectStats() {
        // Arrange
        when(companyRepository.findAll()).thenReturn(Arrays.asList(company1, company2));
        when(branchRepository.findAll()).thenReturn(Arrays.asList(branch1, branch2));
        when(branchRepository.findByCompanyId(1L)).thenReturn(Arrays.asList(branch1, branch2));
        when(branchRepository.findByCompanyId(2L)).thenReturn(Collections.emptyList());

        // Act
        CompanyStatisticsResponse stats = statisticsService.getCompanyStatistics();

        // Assert
        assertNotNull(stats);
        assertEquals(2, stats.getTotalCompanies());
        assertEquals(1, stats.getActiveCompanies());
        assertEquals(1, stats.getInactiveCompanies());
        assertEquals(2, stats.getTotalBranches());
        assertEquals(1, stats.getActiveBranches());
        assertEquals(1, stats.getInactiveBranches());
        
        // Verify company type distribution
        assertEquals(1, stats.getCompanyTypeDistribution().get("SUPPLIER").intValue());
        assertEquals(1, stats.getCompanyTypeDistribution().get("CUSTOMER").intValue());
        
        // Verify branch type distribution
        assertEquals(1, stats.getBranchTypeDistribution().get("BRANCH").intValue());
        assertEquals(1, stats.getBranchTypeDistribution().get("WAREHOUSE").intValue());
        
        // Verify branches per company
        assertEquals(2, stats.getBranchesPerCompany().get("C001 - Company 1").intValue());
    }

    @Test
    void getCompanyStatisticsByType_WithValidType_ShouldReturnFilteredStats() {
        // Arrange
        when(companyRepository.findByCompanyType("SUPPLIER")).thenReturn(Collections.singletonList(company1));
        when(branchRepository.findByCompanyIdIn(anyList())).thenReturn(Arrays.asList(branch1, branch2));

        // Act
        CompanyStatisticsResponse stats = statisticsService.getCompanyStatisticsByType("SUPPLIER");

        // Assert
        assertNotNull(stats);
        assertEquals(1, stats.getTotalCompanies());
        assertEquals(1, stats.getActiveCompanies());
        assertEquals(0, stats.getInactiveCompanies());
        assertEquals(2, stats.getTotalBranches());
        assertEquals(1, stats.getActiveBranches());
        assertEquals(1, stats.getInactiveBranches());
        assertEquals(1, stats.getCompanyTypeDistribution().size());
        assertEquals(1, stats.getCompanyTypeDistribution().get("SUPPLIER").intValue());
    }

    @Test
    void getCompanyStatistics_WithNoData_ShouldReturnEmptyStats() {
        // Arrange
        when(companyRepository.findAll()).thenReturn(Collections.emptyList());
        when(branchRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        CompanyStatisticsResponse stats = statisticsService.getCompanyStatistics();

        // Assert
        assertNotNull(stats);
        assertEquals(0, stats.getTotalCompanies());
        assertEquals(0, stats.getActiveCompanies());
        assertEquals(0, stats.getInactiveCompanies());
        assertEquals(0, stats.getTotalBranches());
        assertEquals(0, stats.getActiveBranches());
        assertEquals(0, stats.getInactiveBranches());
    }
}
