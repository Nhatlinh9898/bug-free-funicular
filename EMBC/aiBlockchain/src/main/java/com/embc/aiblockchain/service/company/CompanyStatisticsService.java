package com.embc.aiblockchain.service.company;

import com.embc.aiblockchain.dto.company.CompanyStatisticsResponse;
import com.embc.aiblockchain.model.company.AffiliatedCompany;
import com.embc.aiblockchain.model.company.Branch;
import com.embc.aiblockchain.repository.company.AffiliatedCompanyRepository;
import com.embc.aiblockchain.repository.company.BranchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyStatisticsService implements ICompanyStatisticsService {
    
    private final AffiliatedCompanyRepository companyRepository;
    private final BranchRepository branchRepository;
    
    @Override
    public CompanyStatisticsResponse getCompanyStatistics() {
        log.info("Generating company statistics");
        
        CompanyStatisticsResponse stats = new CompanyStatisticsResponse();
        
        // Get all companies and calculate basic statistics
        List<AffiliatedCompany> companies = companyRepository.findAll();
        
        // Basic company statistics
        stats.setTotalCompanies(companies.size());
        stats.setActiveCompanies((int) companies.stream()
                .filter(AffiliatedCompany::getIsActive)
                .count());
        stats.setInactiveCompanies(stats.getTotalCompanies() - stats.getActiveCompanies());
        
        // Company type distribution
        Map<String, Integer> companyTypeDistribution = companies.stream()
                .collect(Collectors.groupingBy(
                        AffiliatedCompany::getCompanyType,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
        stats.setCompanyTypeDistribution(companyTypeDistribution);
        
        // Branch statistics
        List<Branch> branches = branchRepository.findAll();
        stats.setTotalBranches(branches.size());
        stats.setActiveBranches((int) branches.stream()
                .filter(Branch::getIsActive)
                .count());
        stats.setInactiveBranches(stats.getTotalBranches() - stats.getActiveBranches());
        
        // Additional statistics
        stats.setNewCompaniesThisMonth(countNewCompaniesThisMonth());
        stats.setNewBranchesThisMonth(countNewBranchesThisMonth());
        stats.setTopCompaniesByBranches(getTopCompaniesByBranches(5));
        
        // Branch type distribution
        Map<String, Integer> branchTypeDistribution = branches.stream()
                .collect(Collectors.groupingBy(
                        Branch::getBranchType,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
        stats.setBranchTypeDistribution(branchTypeDistribution);
        
        // Branches per company
        Map<String, Integer> branchesPerCompany = companies.stream()
                .collect(Collectors.toMap(
                        company -> company.getCompanyCode() + " - " + company.getCompanyName(),
                        company -> branchRepository.findByCompanyId(company.getId()).size()
                ));
        stats.setBranchesPerCompany(branchesPerCompany);
        
        // Time-based statistics (last 6 months)
        List<CompanyStatisticsResponse.TimeBasedStats> timeBasedStats = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 0; i < 6; i++) {
            YearMonth period = YearMonth.from(now.minusMonths(i));
            CompanyStatisticsResponse.TimeBasedStats statsByPeriod = new CompanyStatisticsResponse.TimeBasedStats();
            statsByPeriod.setPeriod(period.atDay(1));
            
            // New companies
            statsByPeriod.setNewCompanies((int) companies.stream()
                    .filter(company -> company.getCreatedAt().getMonthValue() == period.getMonthValue()
                            && company.getCreatedAt().getYear() == period.getYear())
                    .count());
            
            // New branches
            statsByPeriod.setNewBranches((int) branches.stream()
                    .filter(branch -> branch.getCreatedAt().getMonthValue() == period.getMonthValue()
                            && branch.getCreatedAt().getYear() == period.getYear())
                    .count());
            
            // Inactive companies
            statsByPeriod.setInactiveCompanies((int) companies.stream()
                    .filter(company -> company.getUpdatedAt().getMonthValue() == period.getMonthValue()
                            && company.getUpdatedAt().getYear() == period.getYear()
                            && !company.getIsActive())
                    .count());
            
            // Inactive branches
            statsByPeriod.setInactiveBranches((int) branches.stream()
                    .filter(branch -> branch.getUpdatedAt().getMonthValue() == period.getMonthValue()
                            && branch.getUpdatedAt().getYear() == period.getYear()
                            && !branch.getIsActive())
                    .count());
            
            timeBasedStats.add(statsByPeriod);
        }
        stats.setTimeBasedStats(timeBasedStats);
        
        // Top company by number of branches
        Optional<Map.Entry<String, Integer>> topCompanyEntry = branchesPerCompany.entrySet().stream()
                .max(Map.Entry.comparingByValue());
        if (topCompanyEntry.isPresent()) {
            CompanyStatisticsResponse.TopCompany topCompany = new CompanyStatisticsResponse.TopCompany();
            String[] companyInfo = topCompanyEntry.get().getKey().split(" - ");
            topCompany.setCompanyId(companies.stream()
                    .filter(c -> c.getCompanyCode().equals(companyInfo[0]))
                    .findFirst()
                    .map(AffiliatedCompany::getId)
                    .orElse(null));
            topCompany.setCompanyCode(companyInfo[0]);
            topCompany.setCompanyName(companyInfo[1]);
            topCompany.setBranchCount(topCompanyEntry.get().getValue());
            stats.setTopCompany(topCompany);
        }
        
        log.debug("Generated statistics: {}", stats);
        return stats;
    
    @Override
    public CompanyStatisticsResponse getCompanyStatisticsByType(String companyType) {
        log.info("Generating company statistics for type: {}", companyType);
        
        CompanyStatisticsResponse stats = new CompanyStatisticsResponse();
        
        // Get companies by type
        List<AffiliatedCompany> companies = companyRepository.findByCompanyType(companyType);
        stats.setTotalCompanies(companies.size());
        stats.setActiveCompanies((int) companies.stream()
                .filter(AffiliatedCompany::getIsActive)
                .count());
        stats.setInactiveCompanies(stats.getTotalCompanies() - stats.getActiveCompanies());
        
        // Get branches for companies of this type
        List<Branch> branches = branchRepository.findByCompany_CompanyType(companyType);
        stats.setTotalBranches(branches.size());
        stats.setActiveBranches((int) branches.stream()
                .filter(Branch::getIsActive)
                .count());
        stats.setInactiveBranches(stats.getTotalBranches() - stats.getActiveBranches());
        
        // Branch type distribution
        Map<String, Integer> branchTypeDistribution = branches.stream()
                .collect(Collectors.groupingBy(
                        Branch::getBranchType,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
        stats.setBranchTypeDistribution(branchTypeDistribution);
        
        // Branches per company
        Map<String, Integer> branchesPerCompany = companies.stream()
                .collect(Collectors.toMap(
                        company -> company.getCompanyCode() + " - " + company.getCompanyName(),
                        company -> branchRepository.findByCompanyId(company.getId()).size()
                ));
        stats.setBranchesPerCompany(branchesPerCompany);
        
        // Additional statistics for this company type
        stats.setNewCompaniesThisMonth(countNewCompaniesThisMonth(companyType));
        stats.setNewBranchesThisMonth(countNewBranchesThisMonth(companyType));
        
        // Set top companies for this type
        List<Map<String, Object>> topCompanies = companies.stream()
                .map(company -> {
                    Map<String, Object> companyData = new HashMap<>();
                    companyData.put("id", company.getId());
                    companyData.put("name", company.getCompanyName());
                    companyData.put("branchCount", branchRepository.countByCompanyId(company.getId()));
                    return companyData;
                })
                .sorted((c1, c2) -> ((Integer) c2.get("branchCount")).compareTo((Integer) c1.get("branchCount")))
                .limit(5)
                .collect(Collectors.toList());
        
        stats.setTopCompaniesByBranches(topCompanies);
        
        log.debug("Generated statistics for type {}: {}", companyType, stats);
        return stats;
    }
    
    @Override
    public Map<String, Object> getCompanyGrowthStatistics(LocalDate startDate, LocalDate endDate, String groupBy) {
        log.info("Generating company growth statistics from {} to {} grouped by {}", startDate, endDate, groupBy);
        
        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> growthData = new ArrayList<>();
        
        // Get all companies created in the date range
        List<AffiliatedCompany> companies = companyRepository
                .findByCreatedAtBetween(
                        startDate.atStartOfDay(),
                        endDate.plusDays(1).atStartOfDay()
                );
        
        // Group by time period
        Map<String, Long> companiesByPeriod = companies.stream()
                .collect(Collectors.groupingBy(
                        company -> formatDateByPeriod(company.getCreatedAt().toLocalDate(), groupBy),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
        
        // Fill in missing periods with zero
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            String period = formatDateByPeriod(current, groupBy);
            companiesByPeriod.putIfAbsent(period, 0L);
            current = incrementDateByPeriod(current, groupBy);
        }
        
        // Sort by period
        List<Map.Entry<String, Long>> sortedEntries = new ArrayList<>(companiesByPeriod.entrySet());
        sortedEntries.sort(Map.Entry.comparingByKey());
        
        // Prepare response
        sortedEntries.forEach(entry -> {
            Map<String, Object> dataPoint = new HashMap<>();
            dataPoint.put("period", entry.getKey());
            dataPoint.put("count", entry.getValue());
            growthData.add(dataPoint);
        });
        
        result.put("totalCompanies", companies.size());
        result.put("growthData", growthData);
        
        log.debug("Generated growth statistics: {}", result);
        return result;
    }
    
    @Override
    public Map<String, Object> getBranchStatisticsByCompanyType() {
        log.info("Generating branch statistics by company type");
        
        Map<String, Object> result = new HashMap<>();
        
        // Get all company types
        List<String> companyTypes = companyRepository.findAllCompanyTypes();
        
        // Calculate branch statistics for each company type
        Map<String, Object> statsByType = new LinkedHashMap<>();
        
        for (String type : companyTypes) {
            Map<String, Object> typeStats = new HashMap<>();
            
            // Count branches by status for this company type
            long totalBranches = branchRepository.countByCompany_CompanyType(type);
            long activeBranches = branchRepository.countByCompany_CompanyTypeAndIsActiveTrue(type);
            
            typeStats.put("totalBranches", totalBranches);
            typeStats.put("activeBranches", activeBranches);
            typeStats.put("inactiveBranches", totalBranches - activeBranches);
            
            // Add average branches per company
            long companyCount = companyRepository.countByCompanyType(type);
            double avgBranches = companyCount > 0 ? (double) totalBranches / companyCount : 0;
            typeStats.put("averageBranchesPerCompany", String.format("%.2f", avgBranches));
            
            statsByType.put(type, typeStats);
        }
        
        result.put("branchStatisticsByType", statsByType);
        
        log.debug("Generated branch statistics by company type: {}", result);
        return result;
    }
    
    @Override
    public Map<String, Object> getNewCompanyRegistrations(LocalDate startDate, LocalDate endDate) {
        log.info("Generating new company registrations from {} to {}", startDate, endDate);
        
        Map<String, Object> result = new HashMap<>();
        
        // Get new companies in date range
        List<AffiliatedCompany> newCompanies = companyRepository
                .findByCreatedAtBetween(
                        startDate.atStartOfDay(),
                        endDate.plusDays(1).atStartOfDay()
                );
        
        // Group by company type
        Map<String, Long> registrationsByType = newCompanies.stream()
                .collect(Collectors.groupingBy(
                        AffiliatedCompany::getCompanyType,
                        Collectors.counting()
                ));
        
        // Calculate daily registration trend
        Map<LocalDate, Long> dailyRegistrations = newCompanies.stream()
                .collect(Collectors.groupingBy(
                        company -> company.getCreatedAt().toLocalDate(),
                        Collectors.counting()
                ));
        
        // Fill in missing days with zero
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            dailyRegistrations.putIfAbsent(current, 0L);
            current = current.plusDays(1);
        }
        
        // Sort daily registrations by date
        List<Map<String, Object>> sortedDailyRegistrations = dailyRegistrations.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    Map<String, Object> dayData = new HashMap<>();
                    dayData.put("date", entry.getKey().toString());
                    dayData.put("count", entry.getValue());
                    return dayData;
                })
                .collect(Collectors.toList());
        
        result.put("totalRegistrations", newCompanies.size());
        result.put("registrationsByType", registrationsByType);
        result.put("dailyRegistrations", sortedDailyRegistrations);
        
        log.debug("Generated new company registrations: {}", result);
        return result;
    }
    
    @Override
    public Map<String, Object> getCompanyStatusChanges(LocalDate startDate, LocalDate endDate) {
        log.info("Generating company status changes from {} to {}", startDate, endDate);
        
        Map<String, Object> result = new HashMap<>();
        
        // Get status changes in date range (assuming you have an audit log or history table)
        // This is a simplified example - you'll need to implement the actual query based on your audit log
        List<Object[]> statusChanges = companyRepository.findStatusChangesInDateRange(
                startDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay()
        );
        
        // Process status changes
        Map<String, Long> changesByType = new HashMap<>();
        changesByType.put("ACTIVATED", 0L);
        changesByType.put("DEACTIVATED", 0L);
        
        for (Object[] change : statusChanges) {
            String changeType = (String) change[0];
            long count = (long) change[1];
            changesByType.merge(changeType, count, Long::sum);
        }
        
        // Calculate net change
        long netChange = changesByType.getOrDefault("ACTIVATED", 0L) - 
                         changesByType.getOrDefault("DEACTIVATED", 0L);
        
        result.put("totalChanges", statusChanges.size());
        result.put("changesByType", changesByType);
        result.put("netChange", netChange);
        
        log.debug("Generated company status changes: {}", result);
        return result;
    }
    
    // Helper methods
    private String formatDateByPeriod(LocalDate date, String period) {
        return switch (period.toUpperCase()) {
            case "DAY" -> date.toString();
            case "WEEK" -> String.format("%d-W%02d", date.getYear(), (date.getDayOfYear() - 1) / 7 + 1);
            case "MONTH" -> String.format("%d-%02d", date.getYear(), date.getMonthValue());
            case "YEAR" -> String.valueOf(date.getYear());
            default -> throw new IllegalArgumentException("Invalid period: " + period);
        };
    }
    
    private LocalDate incrementDateByPeriod(LocalDate date, String period) {
        return switch (period.toUpperCase()) {
            case "DAY" -> date.plusDays(1);
            case "WEEK" -> date.plusWeeks(1);
            case "MONTH" -> date.plusMonths(1);
            case "YEAR" -> date.plusYears(1);
            default -> throw new IllegalArgumentException("Invalid period: " + period);
        };
    }
    
    private long countNewCompaniesThisMonth() {
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        return companyRepository.countByCreatedAtAfter(firstDayOfMonth.atStartOfDay());
    }
    
    private long countNewCompaniesThisMonth(String companyType) {
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        return companyRepository.countByCompanyTypeAndCreatedAtAfter(
                companyType, firstDayOfMonth.atStartOfDay());
    }
    
    private long countNewBranchesThisMonth() {
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        return branchRepository.countByCreatedAtAfter(firstDayOfMonth.atStartOfDay());
    }
    
    private long countNewBranchesThisMonth(String companyType) {
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        return branchRepository.countByCompany_CompanyTypeAndCreatedAtAfter(
                companyType, firstDayOfMonth.atStartOfDay());
    }
    
    private List<Map<String, Object>> getTopCompaniesByBranches(int limit) {
        return companyRepository.findAll(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "branchCount")))
                .stream()
                .map(company -> {
                    Map<String, Object> companyData = new HashMap<>();
                    companyData.put("id", company.getId());
                    companyData.put("name", company.getCompanyName());
                    companyData.put("branchCount", company.getBranches().size());
                    return companyData;
                })
                .collect(Collectors.toList());
    }
}
