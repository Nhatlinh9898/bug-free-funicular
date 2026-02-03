package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.BaseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BaseService<D extends BaseDTO, ID> {
    D create(D dto);
    D update(ID id, D dto);
    D getById(ID id);
    void delete(ID id);
    Page<D> findAll(Pageable pageable);
    List<D> findAll();
}
