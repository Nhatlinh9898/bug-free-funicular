package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.ArticleDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ArticleService extends BaseService<ArticleDTO, Long> {
    Page<ArticleDTO> search(String keyword, Pageable pageable);
    List<ArticleDTO> findByCategoryId(Long categoryId);
    ArticleDTO publish(Long id);
    ArticleDTO archive(Long id);
    void increaseViewCount(Long id);
    Page<ArticleDTO> findPublished(Pageable pageable);
    Page<ArticleDTO> findByStatus(String status, Pageable pageable);
}
