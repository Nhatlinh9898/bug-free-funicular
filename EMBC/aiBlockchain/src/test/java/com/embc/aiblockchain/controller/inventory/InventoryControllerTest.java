package com.embc.aiblockchain.controller.inventory;

import com.embc.aiblockchain.dto.inventory.InventoryItemRequest;
import com.embc.aiblockchain.dto.inventory.InventoryTransactionRequest;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.inventory.InventoryItem;
import com.embc.aiblockchain.model.inventory.InventoryTransaction;
import com.embc.aiblockchain.security.UserPrincipal;
import com.embc.aiblockchain.service.inventory.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class InventoryControllerTest {

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private InventoryController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void shouldCreateInventoryItemSuccessfully() {
        // Arrange
        InventoryItemRequest request = createTestInventoryItemRequest();
        UserPrincipal userPrincipal = createTestUserPrincipal();
        InventoryItem expectedItem = createTestInventoryItem();

        when(inventoryService.createItem(any(InventoryItem.class), anyLong()))
                .thenReturn(expectedItem);

        // Act
        ResponseEntity<InventoryItem> response = controller.createItem(request, userPrincipal);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertEquals(expectedItem, response.getBody());
    }

    @Test
    void shouldUpdateInventoryItemSuccessfully() {
        // Arrange
        Long itemId = 1L;
        InventoryItemRequest request = createTestInventoryItemRequest();
        UserPrincipal userPrincipal = createTestUserPrincipal();
        InventoryItem expectedItem = createTestInventoryItem();

        when(inventoryService.updateItem(anyLong(), any(InventoryItem.class), anyLong()))
                .thenReturn(expectedItem);

        // Act
        ResponseEntity<InventoryItem> response = controller.updateItem(itemId, request, userPrincipal);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertEquals(expectedItem, response.getBody());
    }

    @Test
    void shouldDeleteInventoryItemSuccessfully() {
        // Arrange
        Long itemId = 1L;

        // Act
        ResponseEntity<Void> response = controller.deleteItem(itemId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT.value(), response.getStatusCodeValue());
        verify(inventoryService, times(1)).deleteItem(itemId);
    }

    @Test
    void shouldGetInventoryItemById() {
        // Arrange
        Long itemId = 1L;
        InventoryItem expectedItem = createTestInventoryItem();

        when(inventoryService.getItemById(anyLong()))
                .thenReturn(expectedItem);

        // Act
        ResponseEntity<InventoryItem> response = controller.getItemById(itemId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertEquals(expectedItem, response.getBody());
    }

    @Test
    void shouldSearchInventoryItems() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<InventoryItem> items = List.of(createTestInventoryItem());
        Page<InventoryItem> page = new PageImpl<>(items);

        when(inventoryService.searchItems(anyString(), anyString(), anyBoolean(), any(Pageable.class)))
                .thenReturn(page);

        // Act
        ResponseEntity<Page<InventoryItem>> response = controller.searchItems(
                "search", "category", true, pageable);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());
    }

    @Test
    void shouldRecordInventoryTransactionSuccessfully() {
        // Arrange
        InventoryTransactionRequest request = createTestInventoryTransactionRequest();
        UserPrincipal userPrincipal = createTestUserPrincipal();
        InventoryTransaction expectedTransaction = createTestInventoryTransaction();

        when(inventoryService.recordTransaction(any(InventoryTransaction.class), anyLong()))
                .thenReturn(expectedTransaction);

        // Act
        ResponseEntity<InventoryTransaction> response = controller.recordTransaction(request, userPrincipal);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertEquals(expectedTransaction, response.getBody());
    }

    @Test
    void shouldGetItemTransactions() {
        // Arrange
        Long itemId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        List<InventoryTransaction> transactions = List.of(createTestInventoryTransaction());
        Page<InventoryTransaction> page = new PageImpl<>(transactions);

        when(inventoryService.getItemTransactions(
                anyLong(), any(LocalDateTime.class), any(LocalDateTime.class), any(), any(Pageable.class)))
                .thenReturn(page);

        // Act
        ResponseEntity<Page<InventoryTransaction>> response = controller.getItemTransactions(
                itemId, null, null, null, pageable);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK.value(), response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());
    }

    private InventoryItemRequest createTestInventoryItemRequest() {
        InventoryItemRequest request = new InventoryItemRequest();
        request.setSku("SKU123");
        request.setName("Test Item");
        request.setDescription("Test description");
        request.setCategory("Test Category");
        request.setUnitOfMeasure("PCS");
        request.setUnitPrice(BigDecimal.valueOf(100));
        request.setCurrentQuantity(100);
        request.setMinimumQuantity(10);
        request.setReorderLevel(20);
        request.setLocation("Test Location");
        request.setIsActive(true);
        return request;
    }

    private InventoryItem createTestInventoryItem() {
        InventoryItem item = new InventoryItem();
        item.setId(1L);
        item.setSku("SKU123");
        item.setName("Test Item");
        item.setDescription("Test description");
        item.setCategory("Test Category");
        item.setUnitOfMeasure("PCS");
        item.setUnitPrice(BigDecimal.valueOf(100));
        item.setCurrentQuantity(100);
        item.setMinimumQuantity(10);
        item.setReorderLevel(20);
        item.setLocation("Test Location");
        item.setIsActive(true);
        return item;
    }

    private InventoryTransactionRequest createTestInventoryTransactionRequest() {
        InventoryTransactionRequest request = new InventoryTransactionRequest();
        request.setItemId(1L);
        request.setTransactionType(InventoryTransaction.TransactionType.PURCHASE);
        request.setQuantity(10);
        request.setUnitPrice(BigDecimal.valueOf(100));
        request.setTotalValue(BigDecimal.valueOf(1000));
        request.setReferenceNumber("REF123");
        request.setNotes("Test transaction");
        return request;
    }

    private InventoryTransaction createTestInventoryTransaction() {
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setId(1L);
        transaction.setItem(createTestInventoryItem());
        transaction.setTransactionType(InventoryTransaction.TransactionType.PURCHASE);
        transaction.setQuantity(10);
        transaction.setUnitPrice(BigDecimal.valueOf(100));
        transaction.setTotalValue(BigDecimal.valueOf(1000));
        transaction.setReferenceNumber("REF123");
        transaction.setNotes("Test transaction");
        return transaction;
    }

    private UserPrincipal createTestUserPrincipal() {
        return new UserPrincipal(1L, "test@example.com", "Test User", "password");
    }
}
