// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/AILearningAnalyticsV2.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract AILearningAnalyticsV2 is AILearningAnalyticsV2, Ownable {
    using SafeMath for uint256;

    // Structs
    struct LearningPattern {
        uint256 patternId;
        uint256 learningSpeed;
        uint256 attentionSpan;
        uint256 retentionRate;
        uint256 preferredTime;
        bool isActive;
    }

    struct LearningSession {
        uint256 sessionId;
        address student;
        uint256 courseId;
        uint256 startTime;
        uint256 endTime;
        uint256 engagementScore;
        uint256 completionRate;
        bool isCompleted;
    }

    // State variables
    mapping(address => LearningPattern) public patterns;
    mapping(uint256 => LearningSession[]) public sessions;
    mapping(uint256 => uint256) public courseEngagement;
    mapping(uint256 => uint256) public courseCompletion;
    uint256 public sessionCount;
    uint256 public minEngagementScore;
    uint256 public maxSessionDuration;

    // Events
    event PatternUpdated(address indexed student, uint256 patternId);
    event SessionStarted(uint256 indexed sessionId, address indexed student, uint256 courseId);
    event SessionCompleted(uint256 indexed sessionId, uint256 engagementScore, uint256 completionRate);

    // Constructor
    constructor(uint256 _minEngagementScore, uint256 _maxSessionDuration) {
        minEngagementScore = _minEngagementScore;
        maxSessionDuration = _maxSessionDuration;
    }

    // Pattern management
    function updateLearningPattern(
        uint256 _learningSpeed,
        uint256 _attentionSpan,
        uint256 _retentionRate,
        uint256 _preferredTime
    ) external override {
        patterns[msg.sender] = LearningPattern(
            sessionCount,
            _learningSpeed,
            _attentionSpan,
            _retentionRate,
            _preferredTime,
            true
        );

        emit PatternUpdated(msg.sender, sessionCount);
    }

    // Session tracking
    function startLearningSession(uint256 _courseId) external override {
        require(patterns[msg.sender].isActive, "No active learning pattern");
        
        sessionCount++;
        sessions[_courseId].push(LearningSession(
            sessionCount,
            msg.sender,
            _courseId,
            block.timestamp,
            0,
            0,
            0,
            false
        ));

        emit SessionStarted(sessionCount, msg.sender, _courseId);
    }

    function completeLearningSession(
        uint256 _sessionId,
        uint256 _engagementScore,
        uint256 _completionRate
    ) external override {
        require(_engagementScore >= minEngagementScore, "Engagement score too low");
        require(sessions[_sessionId].length > 0, "Session not found");
        
        LearningSession storage session = sessions[_sessionId][0];
        session.endTime = block.timestamp;
        session.engagementScore = _engagementScore;
        session.completionRate = _completionRate;
        session.isCompleted = true;

        courseEngagement[session.courseId] = courseEngagement[session.courseId].add(_engagementScore);
        courseCompletion[session.courseId] = courseCompletion[session.courseId].add(_completionRate);
        emit SessionCompleted(_sessionId, _engagementScore, _completionRate);
    }

    // Analytics functions
    function calculateLearningEfficiency(address _student) external view override returns (uint256) {
        LearningPattern memory pattern = patterns[_student];
        return pattern.learningSpeed.mul(pattern.attentionSpan).mul(pattern.retentionRate).div(10000);
    }

    function getCourseAnalytics(uint256 _courseId) external view override returns (uint256, uint256) {
        return (courseEngagement[_courseId], courseCompletion[_courseId]);
    }

    // View functions
    function getLearningPattern(address _student) external view override returns (LearningPattern memory) {
        return patterns[_student];
    }

    function getLearningSessions(uint256 _courseId) external view override returns (LearningSession[] memory) {
        return sessions[_courseId];
    }

    // Owner functions
    function setMinEngagementScore(uint256 _score) external onlyOwner {
        minEngagementScore = _score;
    }

    function setMaxSessionDuration(uint256 _duration) external onlyOwner {
        maxSessionDuration = _duration;
    }
}
