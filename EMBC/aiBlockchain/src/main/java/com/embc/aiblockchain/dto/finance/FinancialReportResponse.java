package com.embc.aiblockchain.dto.finance;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FinancialReportResponse {
    
    @Schema(description = "Report type", example = "BALANCE_SHEET")
    private String reportType;
    
    @Schema(description = "Report date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate reportDate;
    
    @Schema(description = "Total assets", example = "1000000.00")
    private BigDecimal totalAssets;
    
    @Schema(description = "Total liabilities", example = "500000.00")
    private BigDecimal totalLiabilities;
    
    @Schema(description = "Total equity", example = "500000.00")
    private BigDecimal totalEquity;
    
    @Schema(description = "Net income", example = "100000.00")
    private BigDecimal netIncome;
    
    @Schema(description = "Cash flow from operations", example = "50000.00")
    private BigDecimal cashFlowOperations;
    
    @Schema(description = "Cash flow from investing", example = "-20000.00")
    private BigDecimal cashFlowInvesting;
    
    @Schema(description = "Cash flow from financing", example = "30000.00")
    private BigDecimal cashFlowFinancing;
    
    @Schema(description = "Net cash flow", example = "60000.00")
    private BigDecimal netCashFlow;
    
    @Schema(description = "Current ratio", example = "2.0")
    private Double currentRatio;
    
    @Schema(description = "Quick ratio", example = "1.5")
    private Double quickRatio;
    
    @Schema(description = "Debt to equity ratio", example = "0.5")
    private Double debtToEquityRatio;
    
    @Schema(description = "Return on assets", example = "0.1")
    private Double returnOnAssets;
    
    @Schema(description = "Return on equity", example = "0.2")
    private Double returnOnEquity;
    
    @Schema(description = "Revenue growth rate", example = "0.05")
    private Double revenueGrowthRate;
    
    @Schema(description = "Profit margin", example = "0.2")
    private Double profitMargin;
    
    @Schema(description = "Operating margin", example = "0.3")
    private Double operatingMargin;
    
    @Schema(description = "Net profit margin", example = "0.25")
    private Double netProfitMargin;
    
    @Schema(description = "Asset turnover", example = "1.2")
    private Double assetTurnover;
    
    @Schema(description = "Inventory turnover", example = "4.0")
    private Double inventoryTurnover;
    
    @Schema(description = "Days sales outstanding", example = "30")
    private Integer daysSalesOutstanding;
    
    @Schema(description = "Days inventory outstanding", example = "45")
    private Integer daysInventoryOutstanding;
    
    @Schema(description = "Days payable outstanding", example = "60")
    private Integer daysPayableOutstanding;
    
    @Schema(description = "Cash conversion cycle", example = "15")
    private Integer cashConversionCycle;
}
