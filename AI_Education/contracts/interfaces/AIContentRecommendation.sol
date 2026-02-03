// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface AIContentRecommendation {
    // Recommendation system
    function recommendContent(address _student, uint256 _contentId, uint256 _confidenceScore) external;
    function updateRecommendationCriteria(uint256 _contentId, uint256 _difficultyLevel, uint256 _topicRelevance, uint256 _studentInterest, uint256 _completionTime) external;
    function markAsViewed(uint256 _recommendationId) external;

    // Analytics functions
    function calculateRelevanceScore(uint256 _recommendationId) external view returns (uint256);

    // View functions
    function getRecommendations(address _student) external view returns (uint256[] memory, address[] memory, uint256[] memory, uint256[] memory, uint256[] memory, bool[] memory);
    function getRecommendationCriteria(uint256 _contentId) external view returns (uint256, uint256, uint256, uint256, bool);
}
