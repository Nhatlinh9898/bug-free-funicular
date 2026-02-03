// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/AILearningAssistant.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract AILearningAssistant is AILearningAssistant, Ownable {
    using SafeMath for uint256;

    // Structs
    struct LearningSession {
        uint256 sessionId;
        address student;
        uint256 courseId;
        uint256 startTime;
        uint256 endTime;
        uint256 duration;
        uint256 engagementScore;
        bool isActive;
    }

    struct LearningFeedback {
        uint256 feedbackId;
        uint256 sessionId;
        string content;
        uint256 timestamp;
        bool isReviewed;
    }

    // State variables
    mapping(uint256 => LearningSession) public sessions;
    mapping(uint256 => LearningFeedback[]) public feedback;
    mapping(address => uint256[]) public studentSessions;
    uint256 public sessionCount;
    uint256 public feedbackCount;
    uint256 public minEngagementScore;
    uint256 public maxSessionDuration;

    // Events
    event SessionStarted(uint256 indexed sessionId, address indexed student, uint256 courseId);
    event SessionEnded(uint256 indexed sessionId, uint256 duration, uint256 engagementScore);
    event FeedbackGiven(uint256 indexed feedbackId, uint256 indexed sessionId);

    // Constructor
    constructor(uint256 _minEngagementScore, uint256 _maxSessionDuration) {
        minEngagementScore = _minEngagementScore;
        maxSessionDuration = _maxSessionDuration;
    }

    // Session management
    function startLearningSession(uint256 _courseId) external override {
        sessionCount++;
        sessions[sessionCount] = LearningSession(
            sessionCount,
            msg.sender,
            _courseId,
            block.timestamp,
            0,
            0,
            0,
            true
        );

        studentSessions[msg.sender].push(sessionCount);
        emit SessionStarted(sessionCount, msg.sender, _courseId);
    }

    function endLearningSession(
        uint256 _sessionId,
        uint256 _engagementScore
    ) external override {
        require(sessions[_sessionId].student == msg.sender, "Not your session");
        require(sessions[_sessionId].isActive, "Session already ended");
        require(_engagementScore >= minEngagementScore, "Engagement score too low");
        
        sessions[_sessionId].endTime = block.timestamp;
        sessions[_sessionId].duration = sessions[_sessionId].endTime.sub(sessions[_sessionId].startTime);
        sessions[_sessionId].engagementScore = _engagementScore;
        sessions[_sessionId].isActive = false;

        emit SessionEnded(_sessionId, sessions[_sessionId].duration, _engagementScore);
    }

    // Feedback system
    function giveFeedback(
        uint256 _sessionId,
        string memory _content
    ) external override {
        require(sessions[_sessionId].student == msg.sender, "Not your session");
        require(!sessions[_sessionId].isActive, "Session still active");
        
        feedbackCount++;
        feedback[_sessionId].push(LearningFeedback(
            feedbackCount,
            _sessionId,
            _content,
            block.timestamp,
            false
        ));

        emit FeedbackGiven(feedbackCount, _sessionId);
    }

    // Analytics functions
    function calculateLearningProgress(
        address _student,
        uint256 _courseId
    ) external view override returns (uint256, uint256) {
        uint256 totalDuration = 0;
        uint256 totalEngagement = 0;
        uint256 sessionCount = 0;

        for (uint256 i = 0; i < studentSessions[_student].length; i++) {
            uint256 sessionId = studentSessions[_student][i];
            if (sessions[sessionId].courseId == _courseId && !sessions[sessionId].isActive) {
                totalDuration = totalDuration.add(sessions[sessionId].duration);
                totalEngagement = totalEngagement.add(sessions[sessionId].engagementScore);
                sessionCount++;
            }
        }

        uint256 averageDuration = totalDuration.div(sessionCount);
        uint256 averageEngagement = totalEngagement.div(sessionCount);
        return (averageDuration, averageEngagement);
    }

    // View functions
    function getLearningSession(uint256 _sessionId) external view override returns (LearningSession memory) {
        return sessions[_sessionId];
    }

    function getLearningFeedback(uint256 _sessionId) external view override returns (LearningFeedback[] memory) {
        return feedback[_sessionId];
    }

    // Owner functions
    function setMinEngagementScore(uint256 _score) external onlyOwner {
        minEngagementScore = _score;
    }

    function setMaxSessionDuration(uint256 _duration) external onlyOwner {
        maxSessionDuration = _duration;
    }
}
