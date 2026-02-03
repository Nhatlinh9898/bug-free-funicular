// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IAITutoringSession {
    // Session management
    function startSession(uint256 _courseId) external;
    function completeSession(uint256 _sessionId, uint256 _score) external;

    // Learning pattern management
    function updateLearningPattern(uint256 _learningSpeed, uint256 _preferredTime, uint256 _attentionSpan) external;

    // View functions
    function getSession(uint256 _sessionId) external view returns (uint256, address, uint256, uint256, uint256, uint256, uint256, bool);
    function getLearningPattern(address _student) external view returns (uint256, uint256, uint256, uint256, bool);
    function getSessionsByCourse(uint256 _courseId) external view returns (uint256[] memory);
}
