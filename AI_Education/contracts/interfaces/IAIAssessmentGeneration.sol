// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IAIAssessmentGeneration {
    // Assessment generation
    function requestAssessment(string memory _topic, uint256 _questionCount, uint256 _difficultyLevel, uint256 _assessmentTime) external;
    function generateQuestion(uint256 _requestId, string memory _question, string[] memory _options, uint256 _correctAnswer, uint256 _difficulty) external;
    function reviewQuestion(uint256 _requestId, uint256 _questionId, bool _isApproved) external;

    // View functions
    function getAssessmentRequest(uint256 _requestId) external view returns (uint256, address, string memory, uint256, uint256, uint256, bool);
    function getGeneratedQuestions(uint256 _requestId) external view returns (uint256[] memory, uint256[] memory, string[] memory, string[][] memory, uint256[] memory, uint256[] memory, bool[] memory);
}
