package com.embc.aiblockchain.mapper.education;

import com.embc.aiblockchain.dto.education.StudentProfileDTO;
import com.embc.aiblockchain.model.education.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface StudentMapper {
    StudentMapper INSTANCE = Mappers.getMapper(StudentMapper.class);

    @Mapping(source = "studentId", target = "id")
    Student toEntity(StudentProfileDTO dto);

    @Mapping(source = "id", target = "studentId")
    StudentProfileDTO toDto(Student entity);
}
