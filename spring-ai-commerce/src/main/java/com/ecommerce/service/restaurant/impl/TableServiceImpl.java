package com.ecommerce.service.restaurant.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.restaurant.Table;
import com.ecommerce.repository.restaurant.TableRepository;
import com.ecommerce.service.restaurant.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TableServiceImpl implements TableService {

    private final TableRepository tableRepository;

    @Autowired
    public TableServiceImpl(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Table> findAllByRestaurantId(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Table> findAllByRestaurantId(Long restaurantId, Pageable pageable) {
        return tableRepository.findByRestaurantId(restaurantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Table> findAvailableTables(Long restaurantId, LocalDateTime startTime, LocalDateTime endTime, int partySize) {
        return tableRepository.findAvailableTablesForReservation(restaurantId, partySize, startTime, endTime);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Table> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, int minCapacity) {
        return tableRepository.findByRestaurantIdAndMinCapacity(restaurantId, minCapacity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Table> findById(Long id) {
        return tableRepository.findById(id);
    }

    @Override
    @Transactional
    public Table save(Table table) {
        return tableRepository.save(table);
    }

    @Override
    @Transactional
    public Table update(Table table) {
        if (!tableRepository.existsById(table.getId())) {
            throw new ResourceNotFoundException("Table not found with id: " + table.getId());
        }
        return tableRepository.save(table);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!tableRepository.existsById(id)) {
            throw new ResourceNotFoundException("Table not found with id: " + id);
        }
        tableRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return tableRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateTableStatus(Long id, Table.TableStatus status) {
        Table table = tableRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
        table.setStatus(status);
        tableRepository.save(table);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isTableAvailable(Long tableId, LocalDateTime startTime, LocalDateTime endTime) {
        return !tableRepository.existsByTableAndTimeRange(tableId, startTime, endTime);
    }
}
