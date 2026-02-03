// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IAssessment {
    // Quiz management
    function createQuiz(
        uint256 _courseId,
        uint256 _startTime,
        uint256 _duration,
        uint256 _passingScore
    ) external;

    function addQuestion(
        uint256 _quizId,
        string memory _question,
        string[] memory _options,
        uint256 _correctAnswer,
        uint256 _points
    ) external;

    // Student assessment
    function takeQuiz(
        uint256 _quizId,
        uint256[] memory _answers
    ) external;

    // View functions
    function getQuiz(uint256 _quizId) external view returns (uint256, uint256, uint256, uint256, uint256, bool);
    function getQuestions(uint256 _quizId) external view returns (string[] memory, string[][] memory, uint256[] memory, uint256[] memory);
    function getStudentScore(uint256 _quizId, address _student) external view returns (uint256, uint256, bool);
}
