// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IStudentProfile.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract StudentProfile is IStudentProfile, Ownable {
    using SafeMath for uint256;

    // Structs
    struct Profile {
        string name;
        string bio;
        uint256 totalCourses;
        uint256 completedCourses;
        uint256 totalQuizzes;
        uint256 passedQuizzes;
        uint256 averageScore;
        uint256 lastActive;
        bool isVerified;
    }

    struct Achievement {
        uint256 achievementId;
        string title;
        string description;
        uint256 timestamp;
        bool isActive;
    }

    // State variables
    mapping(address => Profile) public profiles;
    mapping(address => Achievement[]) public achievements;
    uint256 public achievementCount;
    uint256 public minActivityThreshold;
    uint256 public maxBioLength;

    // Events
    event ProfileUpdated(address indexed student);
    event AchievementEarned(address indexed student, uint256 achievementId);
    event ProfileVerified(address indexed student);

    // Constructor
    constructor(uint256 _minActivityThreshold, uint256 _maxBioLength) {
        minActivityThreshold = _minActivityThreshold;
        maxBioLength = _maxBioLength;
    }

    // Profile management
    function updateProfile(
        string memory _name,
        string memory _bio
    ) external override {
        require(bytes(_bio).length <= maxBioLength, "Bio too long");
        
        Profile storage profile = profiles[msg.sender];
        profile.name = _name;
        profile.bio = _bio;
        profile.lastActive = block.timestamp;

        emit ProfileUpdated(msg.sender);
    }

    function verifyProfile(address _student) external override onlyOwner {
        profiles[_student].isVerified = true;
        emit ProfileVerified(_student);
    }

    // Achievement system
    function earnAchievement(
        address _student,
        string memory _title,
        string memory _description
    ) external override onlyOwner {
        achievementCount++;
        achievements[_student].push(Achievement(
            achievementCount,
            _title,
            _description,
            block.timestamp,
            true
        ));

        emit AchievementEarned(_student, achievementCount);
    }

    // Update statistics
    function updateStatistics(
        address _student,
        uint256 _courses,
        uint256 _completed,
        uint256 _quizzes,
        uint256 _passed,
        uint256 _score
    ) external override {
        Profile storage profile = profiles[_student];
        profile.totalCourses = profile.totalCourses.add(_courses);
        profile.completedCourses = profile.completedCourses.add(_completed);
        profile.totalQuizzes = profile.totalQuizzes.add(_quizzes);
        profile.passedQuizzes = profile.passedQuizzes.add(_passed);
        
        // Update average score
        uint256 totalQuizzes = profile.totalQuizzes;
        uint256 currentScore = profile.averageScore.mul(totalQuizzes.sub(1));
        profile.averageScore = currentScore.add(_score).div(totalQuizzes);

        profile.lastActive = block.timestamp;
    }

    // View functions
    function getProfile(address _student) external view override returns (Profile memory) {
        return profiles[_student];
    }

    function getAchievements(address _student) external view override returns (Achievement[] memory) {
        return achievements[_student];
    }

    // Owner functions
    function setMinActivityThreshold(uint256 _threshold) external onlyOwner {
        minActivityThreshold = _threshold;
    }

    function setMaxBioLength(uint256 _length) external onlyOwner {
        maxBioLength = _length;
    }
}
