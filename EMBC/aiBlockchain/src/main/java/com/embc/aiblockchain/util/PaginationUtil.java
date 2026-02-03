package com.embc.aiblockchain.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PaginationUtil {
    
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final String DEFAULT_SORT = "id";
    private static final Sort.Direction DEFAULT_DIRECTION = Sort.Direction.ASC;
    
    private PaginationUtil() {
        // Private constructor to prevent instantiation
    }
    
    public static Pageable getPageable(Integer page, Integer size, String sortBy, String direction) {
        int pageNumber = (page != null && page >= 0) ? page : DEFAULT_PAGE;
        int pageSize = (size != null && size > 0) ? size : DEFAULT_SIZE;
        String sortField = (sortBy != null && !sortBy.trim().isEmpty()) ? sortBy : DEFAULT_SORT;
        Sort.Direction sortDirection = (direction != null && direction.equalsIgnoreCase("desc")) 
            ? Sort.Direction.DESC 
            : DEFAULT_DIRECTION;
            
        return PageRequest.of(pageNumber, pageSize, Sort.by(sortDirection, sortField));
    }
    
    public static Pageable getPageable(Integer page, Integer size) {
        return getPageable(page, size, null, null);
    }
    
    public static Pageable getPageable(Integer page, Integer size, String sortBy) {
        return getPageable(page, size, sortBy, null);
    }
}
