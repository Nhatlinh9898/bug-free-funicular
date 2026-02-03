package com.embc.aiblockchain.dto.education;

import com.embc.aiblockchain.model.education.Article;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ArticleDTO extends BaseDTO {
    private Long id;
    
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must be less than 200 characters")
    private String title;
    
    @NotBlank(message = "Content is required")
    private String content;
    
    @NotBlank(message = "Author ID is required")
    private String authorId;
    
    private String authorName;
    
    @NotNull(message = "Status is required")
    private Article.ArticleStatus status;
    
    private Set<CategoryDTO> categories;
    private Set<AttachmentDTO> attachments;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishedAt;
    
    // For response only
    private String excerpt;
    private Integer viewCount = 0;
    private Integer likeCount = 0;
    private Integer commentCount = 0;
    
    // For creation/update
    private Set<Long> categoryIds;
    private Set<Long> attachmentIds;
}
