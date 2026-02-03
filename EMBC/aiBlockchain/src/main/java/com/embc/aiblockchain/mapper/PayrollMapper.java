package com.embc.aiblockchain.mapper;

import com.embc.aiblockchain.dto.payroll.*;
import com.embc.aiblockchain.model.payroll.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PayrollMapper {

    PayrollMapper INSTANCE = Mappers.getMapper(PayrollMapper.class);

    // EmployeeTimekeeping mappings
    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(timekeeping.getEmployee().getFullName())")
    TimekeepingDTO toTimekeepingDTO(EmployeeTimekeeping timekeeping);
    
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    EmployeeTimekeeping toEmployeeTimekeeping(TimekeepingDTO dto);

    // LeaveRequest mappings
    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(leaveRequest.getEmployee().getFullName())")
    @Mapping(target = "approverId", source = "approvedBy.id")
    @Mapping(target = "approverName", expression = "java(leaveRequest.getApprovedBy() != null ? leaveRequest.getApprovedBy().getFullName() : null)")
    LeaveRequestDTO toLeaveRequestDTO(LeaveRequest leaveRequest);
    
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "approvedBy", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    LeaveRequest toLeaveRequest(LeaveRequestDTO dto);

    // SalaryStructure mappings
    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(salaryStructure.getEmployee().getFullName())")
    SalaryStructureDTO toSalaryStructureDTO(SalaryStructure salaryStructure);
    
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    SalaryStructure toSalaryStructure(SalaryStructureDTO dto);

    // PayrollPeriod mappings
    PayrollPeriodDTO toPayrollPeriodDTO(PayrollPeriod payrollPeriod);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    PayrollPeriod toPayrollPeriod(PayrollPeriodDTO dto);

    // PayrollDetail mappings
    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", expression = "java(payrollDetail.getEmployee().getFullName())")
    @Mapping(target = "departmentId", expression = "java(payrollDetail.getEmployee().getDepartment() != null ? payrollDetail.getEmployee().getDepartment().getId() : null)")
    @Mapping(target = "departmentName", expression = "java(payrollDetail.getEmployee().getDepartment() != null ? payrollDetail.getEmployee().getDepartment().getName() : null)")
    @Mapping(target = "payrollPeriodId", source = "payrollPeriod.id")
    @Mapping(target = "payrollPeriodName", source = "payrollPeriod.name")
    PayrollDetailDTO toPayrollDetailDTO(PayrollDetail payrollDetail);
    
    @Mapping(target = "employee", ignore = true)
    @Mapping(target = "payrollPeriod", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    PayrollDetail toPayrollDetail(PayrollDetailDTO dto);

    // List mappings
    List<TimekeepingDTO> toTimekeepingDTOs(List<EmployeeTimekeeping> timekeepingList);
    List<LeaveRequestDTO> toLeaveRequestDTOs(List<LeaveRequest> leaveRequests);
    List<SalaryStructureDTO> toSalaryStructureDTOs(List<SalaryStructure> salaryStructures);
    List<PayrollPeriodDTO> toPayrollPeriodDTOs(List<PayrollPeriod> payrollPeriods);
    List<PayrollDetailDTO> toPayrollDetailDTOs(List<PayrollDetail> payrollDetails);
    
    // Helper methods for mapping enums
    @Named("stringToTimekeepingStatus")
    default EmployeeTimekeeping.TimekeepingStatus stringToTimekeepingStatus(String status) {
        return status != null ? EmployeeTimekeeping.TimekeepingStatus.valueOf(status) : null;
    }
    
    @Named("stringToLeaveStatus")
    default LeaveRequest.LeaveStatus stringToLeaveStatus(String status) {
        return status != null ? LeaveRequest.LeaveStatus.valueOf(status) : null;
    }
    
    @Named("stringToLeaveType")
    default LeaveRequest.LeaveType stringToLeaveType(String type) {
        return type != null ? LeaveRequest.LeaveType.valueOf(type) : null;
    }
    
    @Named("stringToPayrollStatus")
    default PayrollPeriod.PayrollStatus stringToPayrollStatus(String status) {
        return status != null ? PayrollPeriod.PayrollStatus.valueOf(status) : null;
    }
}
