// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IAITutoringSession.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract AITutoringSession is IAITutoringSession, Ownable {
    using SafeMath for uint256;

    // Structs
    struct TutoringSession {
        uint256 sessionId;
        address student;
        uint256 courseId;
        uint256 startTime;
        uint256 endTime;
        uint256 duration;
        uint256 score;
        bool isCompleted;
    }

    struct LearningPattern {
        uint256 patternId;
        uint256 learningSpeed;
        uint256 preferredTime;
        uint256 attentionSpan;
        bool isActive;
    }

    // State variables
    mapping(uint256 => TutoringSession) public sessions;
    mapping(address => LearningPattern) public patterns;
    mapping(uint256 => uint256[]) public courseSessions;
    uint256 public sessionCount;
    uint256 public maxDuration;
    uint256 public minScore;

    // Events
    event SessionStarted(uint256 indexed sessionId, address indexed student, uint256 courseId);
    event SessionCompleted(uint256 indexed sessionId, uint256 score);
    event PatternUpdated(address indexed student, uint256 patternId);

    // Constructor
    constructor(uint256 _maxDuration, uint256 _minScore) {
        maxDuration = _maxDuration;
        minScore = _minScore;
    }

    // Session management
    function startSession(uint256 _courseId) external override {
        require(patterns[msg.sender].isActive, "No learning pattern set");
        
        sessionCount++;
        sessions[sessionCount] = TutoringSession(
            sessionCount,
            msg.sender,
            _courseId,
            block.timestamp,
            0,
            0,
            0,
            false
        );

        courseSessions[_courseId].push(sessionCount);
        emit SessionStarted(sessionCount, msg.sender, _courseId);
    }

    function completeSession(
        uint256 _sessionId,
        uint256 _score
    ) external override {
        require(sessions[_sessionId].student == msg.sender, "Not your session");
        require(!sessions[_sessionId].isCompleted, "Session already completed");
        require(_score >= minScore, "Score too low");
        
        sessions[_sessionId].endTime = block.timestamp;
        sessions[_sessionId].duration = sessions[_sessionId].endTime.sub(sessions[_sessionId].startTime);
        sessions[_sessionId].score = _score;
        sessions[_sessionId].isCompleted = true;

        emit SessionCompleted(_sessionId, _score);
    }

    // Learning pattern management
    function updateLearningPattern(
        uint256 _learningSpeed,
        uint256 _preferredTime,
        uint256 _attentionSpan
    ) external override {
        patterns[msg.sender] = LearningPattern(
            sessionCount,
            _learningSpeed,
            _preferredTime,
            _attentionSpan,
            true
        );

        emit PatternUpdated(msg.sender, sessionCount);
    }

    // View functions
    function getSession(uint256 _sessionId) external view override returns (TutoringSession memory) {
        return sessions[_sessionId];
    }

    function getLearningPattern(address _student) external view override returns (LearningPattern memory) {
        return patterns[_student];
    }

    function getSessionsByCourse(uint256 _courseId) external view override returns (uint256[] memory) {
        return courseSessions[_courseId];
    }

    // Owner functions
    function setMaxDuration(uint256 _duration) external onlyOwner {
        maxDuration = _duration;
    }

    function setMinScore(uint256 _score) external onlyOwner {
        minScore = _score;
    }
}
