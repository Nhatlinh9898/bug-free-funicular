package com.embc.aiblockchain.controller.company;

import com.embc.aiblockchain.dto.company.AffiliatedCompanyRequest;
import com.embc.aiblockchain.dto.company.BranchRequest;
import com.embc.aiblockchain.dto.company.CompanyBranchResponse;
import com.embc.aiblockchain.dto.company.CompanyStatisticsResponse;
import com.embc.aiblockchain.service.company.CompanyManagementService;
import com.embc.aiblockchain.service.company.CompanyStatisticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CompanyManagementControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CompanyManagementService companyService;

    @Mock
    private CompanyStatisticsService statisticsService;

    @InjectMocks
    private CompanyManagementController companyController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(companyController).build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCompany_ShouldReturnCreated() throws Exception {
        AffiliatedCompanyRequest request = new AffiliatedCompanyRequest();
        request.setCompanyCode("C001");
        request.setCompanyName("Test Company");
        request.setCompanyType("SUPPLIER");
        request.setTaxCode("1234567890");

        CompanyBranchResponse response = new CompanyBranchResponse();
        response.setId(1L);
        response.setCompanyCode("C001");
        response.setCompanyName("Test Company");

        when(companyService.createCompany(any(AffiliatedCompanyRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyCode", is("C001")))
                .andExpect(jsonPath("$.companyName", is("Test Company")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createCompany_WithUserRole_ShouldReturnForbidden() throws Exception {
        AffiliatedCompanyRequest request = new AffiliatedCompanyRequest();
        request.setCompanyCode("C001");
        request.setCompanyName("Test Company");
        request.setCompanyType("SUPPLIER");
        request.setTaxCode("1234567890");

        mockMvc.perform(post("/api/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getCompanyStatistics_ShouldReturnStatistics() throws Exception {
        CompanyStatisticsResponse stats = new CompanyStatisticsResponse();
        stats.setTotalCompanies(10);
        stats.setActiveCompanies(8);
        stats.setInactiveCompanies(2);

        when(statisticsService.getCompanyStatistics()).thenReturn(stats);

        mockMvc.perform(get("/api/companies/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCompanies", is(10)))
                .andExpect(jsonPath("$.activeCompanies", is(8)))
                .andExpect(jsonPath("$.inactiveCompanies", is(2)));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBranch_WithValidData_ShouldReturnCreated() throws Exception {
        BranchRequest request = new BranchRequest();
        request.setBranchCode("B001");
        request.setBranchName("Test Branch");
        request.setBranchType("BRANCH");
        request.setCompanyId(1L);

        CompanyBranchResponse response = new CompanyBranchResponse();
        response.setId(1L);
        response.setBranchCode("B001");
        response.setBranchName("Test Branch");

        when(companyService.createBranch(any(BranchRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/companies/branches")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.branchCode", is("B001")))
                .andExpect(jsonPath("$.branchName", is("Test Branch")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void searchCompanies_WithSearchTerm_ShouldReturnMatchingCompanies() throws Exception {
        CompanyBranchResponse company1 = new CompanyBranchResponse();
        company1.setId(1L);
        company1.setCompanyCode("C001");
        company1.setCompanyName("Test Company 1");

        CompanyBranchResponse company2 = new CompanyBranchResponse();
        company2.setId(2L);
        company2.setCompanyCode("C002");
        company2.setCompanyName("Test Company 2");

        when(companyService.searchCompanies(
                eq("Test"), 
                isNull(), 
                isNull(), 
                anyInt(), 
                anyInt()
        )).thenReturn(Arrays.asList(company1, company2));

        mockMvc.perform(get("/api/companies/search")
                .param("searchTerm", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].companyCode", is("C001")))
                .andExpect(jsonPath("$[1].companyCode", is("C002")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCompany_WithValidId_ShouldReturnNoContent() throws Exception {
        doNothing().when(companyService).deleteCompany(1L);

        mockMvc.perform(delete("/api/companies/1"))
                .andExpect(status().isNoContent());

        verify(companyService, times(1)).deleteCompany(1L);
    }
}
