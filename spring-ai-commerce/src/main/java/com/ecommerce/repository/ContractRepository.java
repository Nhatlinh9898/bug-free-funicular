package com.ecommerce.repository;

import com.ecommerce.model.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {
    List<Contract> findByCreatorId(Long creatorId);
    List<Contract> findByCounterpartyId(Long counterpartyId);
    List<Contract> findByStatus(String status);
    Contract findByContractId(String contractId);
    List<Contract> findByStartDateBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);
    List<Contract> findByExecutionDateNotNull();
}
