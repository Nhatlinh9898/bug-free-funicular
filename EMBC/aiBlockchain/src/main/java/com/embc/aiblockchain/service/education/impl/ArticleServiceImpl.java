package com.embc.aiblockchain.service.education.impl;

import com.embc.aiblockchain.dto.education.ArticleDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.ArticleMapper;
import com.embc.aiblockchain.model.education.Article;
import com.embc.aiblockchain.repository.education.ArticleRepository;
import com.embc.aiblockchain.service.education.ArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleDTO> findAll(Pageable pageable) {
        log.debug("Fetching all articles with pagination: {}", pageable);
        return articleRepository.findAll(pageable)
                .map(articleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleDTO findById(Long id) {
        log.debug("Fetching article with id: {}", id);
        return articleRepository.findById(id)
                .map(articleMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Article", "id", id));
    }

    @Override
    @Transactional
    public ArticleDTO create(ArticleDTO articleDTO) {
        log.debug("Creating new article: {}", articleDTO);
        Article article = articleMapper.toEntity(articleDTO);
        article.setStatus(Article.ArticleStatus.DRAFT);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCommentCount(0);
        Article savedArticle = articleRepository.save(article);
        log.info("Created article with id: {}", savedArticle.getId());
        return articleMapper.toDto(savedArticle);
    }

    @Override
    @Transactional
    public ArticleDTO update(Long id, ArticleDTO articleDTO) {
        log.debug("Updating article with id {}: {}", id, articleDTO);
        Article existingArticle = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", "id", id));
        
        articleMapper.updateFromDto(articleDTO, existingArticle);
        Article updatedArticle = articleRepository.save(existingArticle);
        log.info("Updated article with id: {}", id);
        return articleMapper.toDto(updatedArticle);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.debug("Deleting article with id: {}", id);
        if (!articleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Article", "id", id);
        }
        articleRepository.deleteById(id);
        log.info("Deleted article with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleDTO> search(String keyword, Pageable pageable) {
        log.debug("Searching articles with keyword: {}, page: {}", keyword, pageable);
        return articleRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(keyword, keyword, pageable)
                .map(articleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleDTO> findByCategoryId(Long categoryId) {
        log.debug("Fetching articles by category id: {}", categoryId);
        return articleRepository.findByCategories_Id(categoryId).stream()
                .map(articleMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ArticleDTO publish(Long id) {
        log.debug("Publishing article with id: {}", id);
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", "id", id));
        
        article.setStatus(Article.ArticleStatus.PUBLISHED);
        article.setPublishedAt(LocalDateTime.now());
        Article savedArticle = articleRepository.save(article);
        log.info("Published article with id: {}", id);
        return articleMapper.toDto(savedArticle);
    }

    @Override
    @Transactional
    public ArticleDTO archive(Long id) {
        log.debug("Archiving article with id: {}", id);
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", "id", id));
        
        article.setStatus(Article.ArticleStatus.ARCHIVED);
        Article savedArticle = articleRepository.save(article);
        log.info("Archived article with id: {}", id);
        return articleMapper.toDto(savedArticle);
    }

    @Override
    @Transactional
    public void increaseViewCount(Long id) {
        log.debug("Increasing view count for article with id: {}", id);
        articleRepository.incrementViewCount(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleDTO> findPublished(Pageable pageable) {
        log.debug("Fetching published articles with pagination: {}", pageable);
        return articleRepository.findByStatus(Article.ArticleStatus.PUBLISHED, pageable)
                .map(articleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleDTO> findByStatus(String status, Pageable pageable) {
        log.debug("Fetching articles with status: {}, page: {}", status, pageable);
        Article.ArticleStatus articleStatus = Article.ArticleStatus.valueOf(status.toUpperCase());
        return articleRepository.findByStatus(articleStatus, pageable)
                .map(articleMapper::toDto);
    }
}
