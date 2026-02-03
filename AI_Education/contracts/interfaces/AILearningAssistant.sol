// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface AILearningAssistant {
    // Session management
    function startLearningSession(uint256 _courseId) external;
    function endLearningSession(uint256 _sessionId, uint256 _engagementScore) external;

    // Feedback system
    function giveFeedback(uint256 _sessionId, string memory _content) external;

    // Analytics functions
    function calculateLearningProgress(address _student, uint256 _courseId) external view returns (uint256, uint256);

    // View functions
    function getLearningSession(uint256 _sessionId) external view returns (uint256, address, uint256, uint256, uint256, uint256, uint256, bool);
    function getLearningFeedback(uint256 _sessionId) external view returns (uint256[] memory, uint256[] memory, string[] memory, uint256[] memory, bool[] memory);
}
