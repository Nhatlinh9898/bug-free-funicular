package com.embc.aiblockchain.validator.education;

import com.embc.aiblockchain.dto.education.StudentProfileDTO;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class StudentValidator implements Validator {
    @Override
    public boolean supports(Class<?> clazz) {
        return StudentProfileDTO.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        StudentProfileDTO student = (StudentProfileDTO) target;

        if (student.getBasicInfo() == null) {
            errors.rejectValue("basicInfo", "required", "Basic info is required");
        }

        if (student.getBasicInfo() != null) {
            if (student.getBasicInfo().getStudentId() == null) {
                errors.rejectValue("basicInfo.studentId", "required", "Student ID is required");
            }

            if (student.getBasicInfo().getStudentName() == null || student.getBasicInfo().getStudentName().isEmpty()) {
                errors.rejectValue("basicInfo.studentName", "required", "Student name is required");
            }

            if (student.getBasicInfo().getProgram() == null || student.getBasicInfo().getProgram().isEmpty()) {
                errors.rejectValue("basicInfo.program", "required", "Program is required");
            }
        }
    }
}
