// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/ICourseRecommendation.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract CourseRecommendation is ICourseRecommendation, Ownable {
    using SafeMath for uint256;

    // Structs
    struct CourseRecommendation {
        uint256 courseId;
        uint256 confidenceScore;
        uint256 timestamp;
        bool isActive;
    }

    struct RecommendationCriteria {
        uint256 difficultyLevel;
        uint256 prerequisites;
        uint256 interestScore;
        uint256 completionTime;
        bool isRecommended;
    }

    // State variables
    mapping(address => mapping(uint256 => CourseRecommendation)) public recommendations;
    mapping(uint256 => RecommendationCriteria) public criteria;
    uint256 public minConfidenceScore;
    uint256 public maxRecommendations;

    // Events
    event CourseRecommended(address indexed student, uint256 courseId, uint256 confidenceScore);
    event RecommendationUpdated(uint256 indexed courseId);

    // Constructor
    constructor(uint256 _minConfidenceScore, uint256 _maxRecommendations) {
        minConfidenceScore = _minConfidenceScore;
        maxRecommendations = _maxRecommendations;
    }

    // Recommendation system
    function recommendCourse(
        address _student,
        uint256 _courseId,
        uint256 _confidenceScore
    ) external override onlyOwner {
        require(_confidenceScore >= minConfidenceScore, "Confidence score too low");
        
        recommendations[_student][_courseId] = CourseRecommendation(
            _courseId,
            _confidenceScore,
            block.timestamp,
            true
        );

        emit CourseRecommended(_student, _courseId, _confidenceScore);
    }

    function updateRecommendationCriteria(
        uint256 _courseId,
        uint256 _difficultyLevel,
        uint256 _prerequisites,
        uint256 _interestScore,
        uint256 _completionTime
    ) external override onlyOwner {
        criteria[_courseId] = RecommendationCriteria(
            _difficultyLevel,
            _prerequisites,
            _interestScore,
            _completionTime,
            true
        );

        emit RecommendationUpdated(_courseId);
    }

    // Recommendation scoring
    function calculateRecommendationScore(
        address _student,
        uint256 _courseId
    ) external view override returns (uint256) {
        RecommendationCriteria memory crit = criteria[_courseId];
        uint256 score = 0;

        // Calculate score based on criteria
        score = score.add(crit.difficultyLevel.mul(20));
        score = score.add(crit.prerequisites.mul(30));
        score = score.add(crit.interestScore.mul(40));
        score = score.add(crit.completionTime.mul(10));

        return score;
    }

    // View functions
    function getRecommendations(address _student) external view override returns (uint256[] memory, uint256[] memory, uint256[] memory, bool[] memory) {
        uint256[] memory courseIds = new uint256[](maxRecommendations);
        uint256[] memory scores = new uint256[](maxRecommendations);
        uint256[] memory timestamps = new uint256[](maxRecommendations);
        bool[] memory active = new bool[](maxRecommendations);
        uint256 counter = 0;

        for (uint256 i = 0; i < maxRecommendations; i++) {
            if (recommendations[_student][i].isActive) {
                courseIds[counter] = recommendations[_student][i].courseId;
                scores[counter] = recommendations[_student][i].confidenceScore;
                timestamps[counter] = recommendations[_student][i].timestamp;
                active[counter] = recommendations[_student][i].isActive;
                counter++;
            }
        }

        return (courseIds, scores, timestamps, active);
    }

    // Owner functions
    function setMinConfidenceScore(uint256 _score) external onlyOwner {
        minConfidenceScore = _score;
    }

    function setMaxRecommendations(uint256 _count) external onlyOwner {
        maxRecommendations = _count;
    }
}
