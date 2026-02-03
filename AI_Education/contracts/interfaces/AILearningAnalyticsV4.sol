// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface AILearningAnalyticsV4 {
    // Pattern management
    function updateLearningPattern(uint256 _learningSpeed, uint256 _attentionSpan, uint256 _retentionRate, uint256 _preferredTime, uint256 _learningStyle, uint256 _learningMode) external;

    // Session tracking
    function startLearningSession(uint256 _courseId) external;
    function completeLearningSession(uint256 _sessionId, uint256 _engagementScore, uint256 _completionRate, uint256 _learningEfficiency, uint256 _modeScore) external;

    // Analytics functions
    function calculateLearningEfficiency(address _student) external view returns (uint256);
    function getCourseAnalytics(uint256 _courseId) external view returns (uint256, uint256, uint256, uint256);

    // View functions
    function getLearningPattern(address _student) external view returns (uint256, uint256, uint256, uint256, uint256, uint256, uint256, bool);
    function getLearningSessions(uint256 _courseId) external view returns (uint256[] memory, address[] memory, uint256[] memory, uint256[] memory, uint256[] memory, uint256[] memory, uint256[] memory, uint256[] memory, bool[] memory);
}
