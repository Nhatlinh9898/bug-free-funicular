package com.embc.aiblockchain.dto.education;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class DiscussionTopicDTO {
    private Long id;
    private String title;
    private String content;
    private Long authorId;
    private String authorName;
    private String authorAvatar;
    private String subject;
    private String topicType; // QUESTION, DISCUSSION, ANNOUNCEMENT, POLL, IDEA, FEEDBACK
    private String status; // ACTIVE, CLOSED, ARCHIVED, DELETED, PINNED
    private Integer viewCount;
    private Integer replyCount;
    private Integer likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastActivityAt;
    private Long lastActivityBy;
    private String lastActivityByName;
    private Set<String> tags;
    private Boolean isPinned;
    private Boolean isLocked;
    private Boolean isAnonymous;
    private String difficultyLevel; // BEGINNER, INTERMEDIATE, ADVANCED, EXPERT
    private String language;
    private String category;
    private String subcategory;
    private String coverImageUrl;
    private String attachmentUrl;
    private String attachmentType;
    private String privacyLevel; // PUBLIC, PRIVATE, RESTRICTED, UNLISTED
    private String moderationStatus; // PENDING, APPROVED, REJECTED, FLAGGED
    private String moderationNotes;
    private Long moderatedBy;
    private LocalDateTime moderatedAt;
    private String externalId;
    private String externalSource;
    private String externalUrl;
    private String relatedContent;
    private String relatedTopics;
    private String relatedUsers;
    private String relatedGroups;
    private String relatedTags;
    private String relatedCategories;
    private String metadata;
}
