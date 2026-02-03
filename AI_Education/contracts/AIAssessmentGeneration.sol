// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IAIAssessmentGeneration.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract AIAssessmentGeneration is IAIAssessmentGeneration, Ownable {
    using SafeMath for uint256;

    // Structs
    struct AssessmentRequest {
        uint256 requestId;
        address requester;
        string topic;
        uint256 questionCount;
        uint256 difficultyLevel;
        uint256 assessmentTime;
        bool isCompleted;
    }

    struct GeneratedQuestion {
        uint256 questionId;
        uint256 requestId;
        string question;
        string[] options;
        uint256 correctAnswer;
        uint256 difficulty;
        bool isReviewed;
    }

    // State variables
    mapping(uint256 => AssessmentRequest) public requests;
    mapping(uint256 => GeneratedQuestion[]) public questions;
    mapping(uint256 => mapping(uint256 => bool)) public questionReviewed;
    uint256 public requestCount;
    uint256 public questionCount;
    uint256 public minDifficulty;
    uint256 public maxQuestions;

    // Events
    event AssessmentRequested(uint256 indexed requestId, string topic);
    event QuestionGenerated(uint256 indexed questionId, uint256 indexed requestId);
    event QuestionReviewed(uint256 indexed questionId, bool isApproved);

    // Constructor
    constructor(uint256 _minDifficulty, uint256 _maxQuestions) {
        minDifficulty = _minDifficulty;
        maxQuestions = _maxQuestions;
    }

    // Assessment generation
    function requestAssessment(
        string memory _topic,
        uint256 _questionCount,
        uint256 _difficultyLevel,
        uint256 _assessmentTime
    ) external override {
        require(_questionCount <= maxQuestions, "Too many questions");
        require(_difficultyLevel >= minDifficulty, "Difficulty too low");
        
        requestCount++;
        requests[requestCount] = AssessmentRequest(
            requestCount,
            msg.sender,
            _topic,
            _questionCount,
            _difficultyLevel,
            _assessmentTime,
            false
        );

        emit AssessmentRequested(requestCount, _topic);
    }

    function generateQuestion(
        uint256 _requestId,
        string memory _question,
        string[] memory _options,
        uint256 _correctAnswer,
        uint256 _difficulty
    ) external override onlyOwner {
        require(requests[_requestId].isCompleted == false, "Request already completed");
        require(_difficulty >= minDifficulty, "Difficulty too low");
        
        questionCount++;
        questions[_requestId].push(GeneratedQuestion(
            questionCount,
            _requestId,
            _question,
            _options,
            _correctAnswer,
            _difficulty,
            false
        ));

        emit QuestionGenerated(questionCount, _requestId);
    }

    function reviewQuestion(
        uint256 _requestId,
        uint256 _questionId,
        bool _isApproved
    ) external override onlyOwner {
        require(!questionReviewed[_requestId][_questionId], "Question already reviewed");
        
        questionReviewed[_requestId][_questionId] = true;
        emit QuestionReviewed(_questionId, _isApproved);
    }

    // View functions
    function getAssessmentRequest(uint256 _requestId) external view override returns (AssessmentRequest memory) {
        return requests[_requestId];
    }

    function getGeneratedQuestions(uint256 _requestId) external view override returns (GeneratedQuestion[] memory) {
        return questions[_requestId];
    }

    // Owner functions
    function setMinDifficulty(uint256 _difficulty) external onlyOwner {
        minDifficulty = _difficulty;
    }

    function setMaxQuestions(uint256 _count) external onlyOwner {
        maxQuestions = _count;
    }
}
