// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IAITutor.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract AITutor is IAITutor, Ownable {
    using SafeMath for uint256;

    // Structs
    struct StudentProfile {
        uint256 learningSpeed;
        uint256 preferredLearningStyle;
        uint256 lastInteraction;
        uint256 engagementScore;
    }

    struct LearningMaterial {
        uint256 courseId;
        string contentURI;
        uint256 difficultyLevel;
        uint256 learningStyle;
        bool isActive;
    }

    // State variables
    mapping(address => StudentProfile) public studentProfiles;
    mapping(uint256 => LearningMaterial[]) public courseMaterials;
    uint256 public minEngagementThreshold;
    uint256 public maxLearningSpeed;
    uint256 public materialCount;

    // Events
    event StudentProfileUpdated(address indexed student);
    event MaterialAdded(uint256 indexed courseId, uint256 materialId);
    event MaterialRecommended(address indexed student, uint256 materialId);

    // Constructor
    constructor(uint256 _minEngagementThreshold, uint256 _maxLearningSpeed) {
        minEngagementThreshold = _minEngagementThreshold;
        maxLearningSpeed = _maxLearningSpeed;
    }

    // Student management
    function updateStudentProfile(
        address _student,
        uint256 _learningSpeed,
        uint256 _preferredLearningStyle
    ) external override {
        require(_student != address(0), "Invalid student address");
        require(_learningSpeed <= maxLearningSpeed, "Learning speed too high");

        StudentProfile storage profile = studentProfiles[_student];
        profile.learningSpeed = _learningSpeed;
        profile.preferredLearningStyle = _preferredLearningStyle;
        profile.lastInteraction = block.timestamp;
        profile.engagementScore = profile.engagementScore.add(1);

        emit StudentProfileUpdated(_student);
    }

    // Material management
    function addLearningMaterial(
        uint256 _courseId,
        string memory _contentURI,
        uint256 _difficultyLevel,
        uint256 _learningStyle
    ) external override onlyOwner {
        materialCount++;
        courseMaterials[_courseId].push(LearningMaterial(
            _courseId,
            _contentURI,
            _difficultyLevel,
            _learningStyle,
            true
        ));

        emit MaterialAdded(_courseId, materialCount);
    }

    // Recommendation system
    function getRecommendedMaterial(address _student, uint256 _courseId) external view override returns (uint256) {
        StudentProfile memory profile = studentProfiles[_student];
        uint256 bestMatch = 0;
        uint256 highestScore = 0;

        for (uint256 i = 0; i < courseMaterials[_courseId].length; i++) {
            LearningMaterial memory material = courseMaterials[_courseId][i];
            
            // Calculate compatibility score
            uint256 score = 0;
            if (material.learningStyle == profile.preferredLearningStyle) {
                score = score.add(50);
            }
            
            if (material.difficultyLevel <= profile.learningSpeed) {
                score = score.add(30);
            }
            
            if (score > highestScore) {
                highestScore = score;
                bestMatch = i;
            }
        }

        return bestMatch;
    }

    // View functions
    function getStudentProfile(address _student) external view override returns (StudentProfile memory) {
        return studentProfiles[_student];
    }

    function getCourseMaterials(uint256 _courseId) external view override returns (LearningMaterial[] memory) {
        return courseMaterials[_courseId];
    }

    // Owner functions
    function setMinEngagementThreshold(uint256 _threshold) external onlyOwner {
        minEngagementThreshold = _threshold;
    }

    function setMaxLearningSpeed(uint256 _speed) external onlyOwner {
        maxLearningSpeed = _speed;
    }
}
