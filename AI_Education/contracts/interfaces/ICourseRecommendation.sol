// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface ICourseRecommendation {
    // Recommendation system
    function recommendCourse(address _student, uint256 _courseId, uint256 _confidenceScore) external;
    function updateRecommendationCriteria(
        uint256 _courseId,
        uint256 _difficultyLevel,
        uint256 _prerequisites,
        uint256 _interestScore,
        uint256 _completionTime
    ) external;

    // Recommendation scoring
    function calculateRecommendationScore(address _student, uint256 _courseId) external view returns (uint256);

    // View functions
    function getRecommendations(address _student) external view returns (uint256[] memory, uint256[] memory, uint256[] memory, bool[] memory);
}
