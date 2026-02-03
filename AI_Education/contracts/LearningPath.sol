// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/ILearningPath.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract LearningPath is ILearningPath, Ownable {
    using SafeMath for uint256;

    // Structs
    struct LearningPath {
        uint256 pathId;
        string name;
        string description;
        uint256[] courses;
        uint256 duration;
        uint256 difficultyLevel;
        bool isActive;
    }

    struct PathProgress {
        uint256 pathId;
        uint256 currentCourse;
        uint256 completionTime;
        uint256 score;
        bool isCompleted;
    }

    // State variables
    mapping(uint256 => LearningPath) public paths;
    mapping(address => mapping(uint256 => PathProgress)) public progress;
    uint256 public pathCount;
    uint256 public maxPathsPerStudent;
    uint256 public minDuration;

    // Events
    event PathCreated(uint256 indexed pathId, string name);
    event PathStarted(address indexed student, uint256 pathId);
    event PathCompleted(address indexed student, uint256 pathId, uint256 score);

    // Constructor
    constructor(uint256 _maxPathsPerStudent, uint256 _minDuration) {
        maxPathsPerStudent = _maxPathsPerStudent;
        minDuration = _minDuration;
    }

    // Path management
    function createPath(
        string memory _name,
        string memory _description,
        uint256[] memory _courses,
        uint256 _duration,
        uint256 _difficultyLevel
    ) external override onlyOwner {
        require(_duration >= minDuration, "Duration too short");
        
        pathCount++;
        paths[pathCount] = LearningPath(
            pathCount,
            _name,
            _description,
            _courses,
            _duration,
            _difficultyLevel,
            true
        );

        emit PathCreated(pathCount, _name);
    }

    function startPath(uint256 _pathId) external override {
        require(paths[_pathId].isActive, "Path is not active");
        require(progress[msg.sender][_pathId].pathId == 0, "Already started this path");
        
        progress[msg.sender][_pathId] = PathProgress(
            _pathId,
            0,
            block.timestamp,
            0,
            false
        );

        emit PathStarted(msg.sender, _pathId);
    }

    function updateProgress(
        uint256 _pathId,
        uint256 _courseId,
        uint256 _score
    ) external override {
        require(paths[_pathId].isActive, "Path is not active");
        require(progress[msg.sender][_pathId].pathId > 0, "Path not started");
        
        PathProgress storage p = progress[msg.sender][_pathId];
        p.currentCourse = _courseId;
        p.score = p.score.add(_score);

        // Check if path is completed
        if (p.currentCourse == paths[_pathId].courses.length.sub(1)) {
            p.isCompleted = true;
            emit PathCompleted(msg.sender, _pathId, p.score);
        }
    }

    // View functions
    function getLearningPath(uint256 _pathId) external view override returns (LearningPath memory) {
        return paths[_pathId];
    }

    function getPathProgress(address _student, uint256 _pathId) external view override returns (PathProgress memory) {
        return progress[_student][_pathId];
    }

    function getAvailablePaths(address _student) external view override returns (uint256[] memory) {
        uint256[] memory availablePaths = new uint256[](pathCount);
        uint256 counter = 0;

        for (uint256 i = 1; i <= pathCount; i++) {
            if (paths[i].isActive && progress[_student][i].pathId == 0) {
                availablePaths[counter] = i;
                counter++;
            }
        }

        return availablePaths;
    }

    // Owner functions
    function setMaxPathsPerStudent(uint256 _count) external onlyOwner {
        maxPathsPerStudent = _count;
    }

    function setMinDuration(uint256 _duration) external onlyOwner {
        minDuration = _duration;
    }
}
