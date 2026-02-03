package com.embc.aiblockchain.dto.company;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class CompanyStatisticsResponse {
    
    @Schema(description = "Tổng số công ty", example = "10")
    private int totalCompanies;
    
    @Schema(description = "Số công ty đang hoạt động", example = "8")
    private int activeCompanies;
    
    @Schema(description = "Số công ty tạm ngưng hoạt động", example = "2")
    private int inactiveCompanies;
    
    @Schema(description = "Phân loại công ty theo loại")
    private Map<String, Integer> companyTypeDistribution;
    
    @Schema(description = "Tổng số chi nhánh", example = "50")
    private int totalBranches;
    
    @Schema(description = "Số chi nhánh đang hoạt động", example = "45")
    private int activeBranches;
    
    @Schema(description = "Số chi nhánh tạm ngưng hoạt động", example = "5")
    private int inactiveBranches;
    
    @Schema(description = "Phân loại chi nhánh theo loại")
    private Map<String, Integer> branchTypeDistribution;
    
    @Schema(description = "Phân loại chi nhánh theo công ty")
    private Map<String, Integer> branchesPerCompany;
    
    @Schema(description = "Thống kê theo thời gian")
    private List<TimeBasedStats> timeBasedStats;
    
    @Schema(description = "Công ty có nhiều chi nhánh nhất")
    private TopCompany topCompany;
    
    @Data
    public static class TimeBasedStats {
        @Schema(description = "Thời gian", example = "2025-06")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM")
        private LocalDate period;
        
        @Schema(description = "Số công ty mới", example = "2")
        private int newCompanies;
        
        @Schema(description = "Số chi nhánh mới", example = "5")
        private int newBranches;
        
        @Schema(description = "Số công ty tạm ngưng", example = "1")
        private int inactiveCompanies;
        
        @Schema(description = "Số chi nhánh tạm ngưng", example = "2")
        private int inactiveBranches;
    }
    
    @Data
    public static class TopCompany {
        @Schema(description = "ID công ty", example = "1")
        private Long companyId;
        
        @Schema(description = "Mã công ty", example = "C001")
        private String companyCode;
        
        @Schema(description = "Tên công ty", example = "Công ty TNHH A")
        private String companyName;
        
        @Schema(description = "Số lượng chi nhánh", example = "10")
        private int branchCount;
    }
}
