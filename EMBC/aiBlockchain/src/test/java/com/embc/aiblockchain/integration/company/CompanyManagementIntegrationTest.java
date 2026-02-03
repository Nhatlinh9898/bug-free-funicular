package com.embc.aiblockchain.integration.company;

import com.embc.aiblockchain.dto.company.AffiliatedCompanyRequest;
import com.embc.aiblockchain.dto.company.BranchRequest;
import com.embc.aiblockchain.model.company.AffiliatedCompany;
import com.embc.aiblockchain.model.company.Branch;
import com.embc.aiblockchain.repository.company.AffiliatedCompanyRepository;
import com.embc.aiblockchain.repository.company.BranchRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CompanyManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AffiliatedCompanyRepository companyRepository;

    @Autowired
    private BranchRepository branchRepository;

    private AffiliatedCompany testCompany;
    private Branch testBranch;

    @BeforeEach
    void setUp() {
        // Clear data before each test
        branchRepository.deleteAll();
        companyRepository.deleteAll();

        // Create test data
        testCompany = new AffiliatedCompany();
        testCompany.setCompanyCode("TEST001");
        testCompany.setCompanyName("Test Company");
        testCompany.setCompanyType("SUPPLIER");
        testCompany.setTaxCode("1234567890");
        testCompany.setActive(true);
        testCompany.setCreatedAt(LocalDateTime.now());
        testCompany.setUpdatedAt(LocalDateTime.now());
        testCompany = companyRepository.save(testCompany);

        testBranch = new Branch();
        testBranch.setBranchCode("BR001");
        testBranch.setBranchName("Test Branch");
        testBranch.setBranchType("BRANCH");
        testBranch.setCompany(testCompany);
        testBranch.setActive(true);
        testBranch.setCreatedAt(LocalDateTime.now());
        testBranch.setUpdatedAt(LocalDateTime.now());
        testBranch = branchRepository.save(testBranch);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCompany_WithValidData_ShouldReturnCreated() throws Exception {
        AffiliatedCompanyRequest request = new AffiliatedCompanyRequest();
        request.setCompanyCode("NEW001");
        request.setCompanyName("New Company");
        request.setCompanyType("CUSTOMER");
        request.setTaxCode("0987654321");
        request.setAddress("123 Test St");
        request.setEmail("test@example.com");
        request.setPhone("0123456789");
        request.setContactPerson("John Doe");
        request.setContactPhone("0987654321");
        request.setDescription("Test description");

        mockMvc.perform(post("/api/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyCode", is("NEW001")))
                .andExpect(jsonPath("$.companyName", is("New Company")))
                .andExpect(jsonPath("$.companyType", is("CUSTOMER")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBranch_WithValidData_ShouldReturnCreated() throws Exception {
        BranchRequest request = new BranchRequest();
        request.setBranchCode("NEWBR001");
        request.setBranchName("New Branch");
        request.setBranchType("WAREHOUSE");
        request.setCompanyId(testCompany.getId());
        request.setAddress("456 Test Ave");
        request.setEmail("branch@example.com");
        request.setPhone("0123456789");
        request.setManagerName("Jane Smith");
        request.setManagerPhone("0987654321");
        request.setDescription("Test branch description");

        mockMvc.perform(post("/api/companies/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.branchCode", is("NEWBR001")))
                .andExpect(jsonPath("$.branchName", is("New Branch")))
                .andExpect(jsonPath("$.branchType", is("WAREHOUSE")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getCompany_WithValidId_ShouldReturnCompany() throws Exception {
        mockMvc.perform(get("/api/companies/{id}", testCompany.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(testCompany.getId().intValue())))
                .andExpect(jsonPath("$.companyCode", is("TEST001")))
                .andExpect(jsonPath("$.companyName", is("Test Company")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateCompany_WithValidData_ShouldReturnUpdatedCompany() throws Exception {
        AffiliatedCompanyRequest request = new AffiliatedCompanyRequest();
        request.setCompanyCode("UPD001");
        request.setCompanyName("Updated Company");
        request.setCompanyType("SUPPLIER");
        request.setTaxCode("1234567890");

        mockMvc.perform(put("/api/companies/{id}", testCompany.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyCode", is("UPD001")))
                .andExpect(jsonPath("$.companyName", is("Updated Company")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCompany_WithValidId_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/companies/{id}", testCompany.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getCompanyStatistics_ShouldReturnStatistics() throws Exception {
        mockMvc.perform(get("/api/companies/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCompanies", is(1)))
                .andExpect(jsonPath("$.totalBranches", is(1)));
    }
}
