// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/AIContentRecommendation.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract AIContentRecommendation is AIContentRecommendation, Ownable {
    using SafeMath for uint256;

    // Structs
    struct ContentRecommendation {
        uint256 recommendationId;
        address student;
        uint256 contentId;
        uint256 confidenceScore;
        uint256 relevanceScore;
        bool isViewed;
    }

    struct ContentCriteria {
        uint256 difficultyLevel;
        uint256 topicRelevance;
        uint256 studentInterest;
        uint256 completionTime;
        bool isActive;
    }

    // State variables
    mapping(uint256 => ContentRecommendation) public recommendations;
    mapping(uint256 => ContentCriteria) public criteria;
    mapping(address => uint256[]) public studentRecommendations;
    uint256 public recommendationCount;
    uint256 public minConfidenceScore;
    uint256 public maxRecommendationsPerStudent;

    // Events
    event ContentRecommended(uint256 indexed recommendationId, address indexed student, uint256 contentId);
    event RecommendationViewed(uint256 indexed recommendationId);
    event CriteriaUpdated(uint256 indexed contentId);

    // Constructor
    constructor(uint256 _minConfidenceScore, uint256 _maxRecommendationsPerStudent) {
        minConfidenceScore = _minConfidenceScore;
        maxRecommendationsPerStudent = _maxRecommendationsPerStudent;
    }

    // Recommendation system
    function recommendContent(
        address _student,
        uint256 _contentId,
        uint256 _confidenceScore
    ) external override onlyOwner {
        require(_confidenceScore >= minConfidenceScore, "Confidence score too low");
        require(studentRecommendations[_student].length < maxRecommendationsPerStudent, "Max recommendations reached");
        
        recommendationCount++;
        recommendations[recommendationCount] = ContentRecommendation(
            recommendationCount,
            _student,
            _contentId,
            _confidenceScore,
            0,
            false
        );

        studentRecommendations[_student].push(recommendationCount);
        emit ContentRecommended(recommendationCount, _student, _contentId);
    }

    function updateRecommendationCriteria(
        uint256 _contentId,
        uint256 _difficultyLevel,
        uint256 _topicRelevance,
        uint256 _studentInterest,
        uint256 _completionTime
    ) external override onlyOwner {
        criteria[_contentId] = ContentCriteria(
            _difficultyLevel,
            _topicRelevance,
            _studentInterest,
            _completionTime,
            true
        );

        emit CriteriaUpdated(_contentId);
    }

    function markAsViewed(uint256 _recommendationId) external override {
        require(recommendations[_recommendationId].student == msg.sender, "Not your recommendation");
        require(!recommendations[_recommendationId].isViewed, "Already viewed");
        
        recommendations[_recommendationId].isViewed = true;
        emit RecommendationViewed(_recommendationId);
    }

    // Analytics functions
    function calculateRelevanceScore(
        uint256 _recommendationId
    ) external view override returns (uint256) {
        ContentCriteria memory crit = criteria[recommendations[_recommendationId].contentId];
        uint256 score = 0;

        score = score.add(crit.difficultyLevel.mul(20));
        score = score.add(crit.topicRelevance.mul(30));
        score = score.add(crit.studentInterest.mul(40));
        score = score.add(crit.completionTime.mul(10));

        return score;
    }

    // View functions
    function getRecommendations(address _student) external view override returns (ContentRecommendation[] memory) {
        uint256[] memory recIds = studentRecommendations[_student];
        ContentRecommendation[] memory recs = new ContentRecommendation[](recIds.length);

        for (uint256 i = 0; i < recIds.length; i++) {
            recs[i] = recommendations[recIds[i]];
        }

        return recs;
    }

    function getRecommendationCriteria(uint256 _contentId) external view override returns (ContentCriteria memory) {
        return criteria[_contentId];
    }

    // Owner functions
    function setMinConfidenceScore(uint256 _score) external onlyOwner {
        minConfidenceScore = _score;
    }

    function setMaxRecommendationsPerStudent(uint256 _count) external onlyOwner {
        maxRecommendationsPerStudent = _count;
    }
}
