// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IAssessment.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract Assessment is IAssessment, Ownable {
    using SafeMath for uint256;

    // Structs
    struct Quiz {
        uint256 courseId;
        uint256 startTime;
        uint256 endTime;
        uint256 duration;
        uint256 passingScore;
        bool isActive;
    }

    struct Question {
        string question;
        string[] options;
        uint256 correctAnswer;
        uint256 points;
    }

    struct StudentScore {
        uint256 score;
        uint256 timestamp;
        bool isPassed;
    }

    // State variables
    mapping(uint256 => Quiz) public quizzes;
    mapping(uint256 => Question[]) public questions;
    mapping(uint256 => mapping(address => StudentScore)) public scores;
    uint256 public quizCount;
    uint256 public minPassingScore;
    uint256 public maxDuration;

    // Events
    event QuizCreated(uint256 indexed quizId, uint256 courseId);
    event QuestionAdded(uint256 indexed quizId, uint256 questionId);
    event QuizTaken(address indexed student, uint256 indexed quizId, uint256 score);

    // Modifiers
    modifier quizExists(uint256 _quizId) {
        require(_quizId <= quizCount, "Quiz does not exist");
        _;
    }

    modifier quizActive(uint256 _quizId) {
        require(quizzes[_quizId].isActive, "Quiz is not active");
        _;
    }

    modifier quizOpen(uint256 _quizId) {
        require(block.timestamp >= quizzes[_quizId].startTime, "Quiz not started");
        require(block.timestamp <= quizzes[_quizId].endTime, "Quiz ended");
        _;
    }

    // Constructor
    constructor(uint256 _minPassingScore, uint256 _maxDuration) {
        minPassingScore = _minPassingScore;
        maxDuration = _maxDuration;
    }

    // Quiz management
    function createQuiz(
        uint256 _courseId,
        uint256 _startTime,
        uint256 _duration,
        uint256 _passingScore
    ) external override onlyOwner {
        require(_duration <= maxDuration, "Duration too long");
        require(_passingScore >= minPassingScore, "Passing score too low");

        quizCount++;
        quizzes[quizCount] = Quiz(
            _courseId,
            _startTime,
            _startTime.add(_duration),
            _duration,
            _passingScore,
            true
        );

        emit QuizCreated(quizCount, _courseId);
    }

    function addQuestion(
        uint256 _quizId,
        string memory _question,
        string[] memory _options,
        uint256 _correctAnswer,
        uint256 _points
    ) external override onlyOwner quizExists(_quizId) {
        require(_correctAnswer < _options.length, "Invalid correct answer index");
        require(_points > 0, "Points must be positive");

        questions[_quizId].push(Question(
            _question,
            _options,
            _correctAnswer,
            _points
        ));

        emit QuestionAdded(_quizId, questions[_quizId].length - 1);
    }

    // Student assessment
    function takeQuiz(
        uint256 _quizId,
        uint256[] memory _answers
    ) external override quizExists(_quizId) quizActive(_quizId) quizOpen(_quizId) {
        require(_answers.length == questions[_quizId].length, "Invalid number of answers");

        uint256 score = 0;
        uint256 totalPoints = 0;

        for (uint256 i = 0; i < questions[_quizId].length; i++) {
            if (_answers[i] == questions[_quizId][i].correctAnswer) {
                score = score.add(questions[_quizId][i].points);
            }
            totalPoints = totalPoints.add(questions[_quizId][i].points);
        }

        bool isPassed = score >= quizzes[_quizId].passingScore;
        scores[_quizId][msg.sender] = StudentScore(
            score,
            block.timestamp,
            isPassed
        );

        emit QuizTaken(msg.sender, _quizId, score);
    }

    // View functions
    function getQuiz(uint256 _quizId) external view override returns (Quiz memory) {
        return quizzes[_quizId];
    }

    function getQuestions(uint256 _quizId) external view override returns (Question[] memory) {
        return questions[_quizId];
    }

    function getStudentScore(uint256 _quizId, address _student) external view override returns (StudentScore memory) {
        return scores[_quizId][_student];
    }

    // Owner functions
    function setMinPassingScore(uint256 _score) external onlyOwner {
        minPassingScore = _score;
    }

    function setMaxDuration(uint256 _duration) external onlyOwner {
        maxDuration = _duration;
    }

    function deactivateQuiz(uint256 _quizId) external onlyOwner quizExists(_quizId) {
        quizzes[_quizId].isActive = false;
    }
}
