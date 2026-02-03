// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/AILearningPath.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract AILearningPath is AILearningPath, Ownable {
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
        uint256 progressId;
        address student;
        uint256 pathId;
        uint256 currentCourse;
        uint256 completionTime;
        uint256 score;
        bool isCompleted;
    }

    // State variables
    mapping(uint256 => LearningPath) public paths;
    mapping(uint256 => PathProgress) public progress;
    mapping(address => uint256[]) public studentPaths;
    uint256 public pathCount;
    uint256 public progressCount;
    uint256 public minDuration;
    uint256 public maxDifficulty;

    // Events
    event PathCreated(uint256 indexed pathId, string name);
    event PathStarted(uint256 indexed progressId, address indexed student, uint256 pathId);
    event PathCompleted(uint256 indexed progressId, uint256 score);

    // Constructor
    constructor(uint256 _minDuration, uint256 _maxDifficulty) {
        minDuration = _minDuration;
        maxDifficulty = _maxDifficulty;
    }

    // Path management
    function createLearningPath(
        string memory _name,
        string memory _description,
        uint256[] memory _courses,
        uint256 _duration,
        uint256 _difficultyLevel
    ) external override onlyOwner {
        require(_duration >= minDuration, "Duration too short");
        require(_difficultyLevel <= maxDifficulty, "Difficulty too high");
        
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

    function startLearningPath(uint256 _pathId) external override {
        require(paths[_pathId].isActive, "Path is not active");
        
        progressCount++;
        progress[progressCount] = PathProgress(
            progressCount,
            msg.sender,
            _pathId,
            0,
            0,
            0,
            false
        );

        studentPaths[msg.sender].push(progressCount);
        emit PathStarted(progressCount, msg.sender, _pathId);
    }

    function updatePathProgress(
        uint256 _progressId,
        uint256 _courseId,
        uint256 _score
    ) external override {
        require(progress[_progressId].student == msg.sender, "Not your progress");
        require(!progress[_progressId].isCompleted, "Path already completed");
        
        PathProgress storage p = progress[_progressId];
        p.currentCourse = _courseId;
        p.score = p.score.add(_score);
        p.completionTime = block.timestamp;

        if (p.currentCourse == paths[p.pathId].courses.length.sub(1)) {
            p.isCompleted = true;
            emit PathCompleted(_progressId, p.score);
        }
    }

    // Analytics functions
    function calculatePathCompletionRate(
        uint256 _pathId
    ) external view override returns (uint256) {
        uint256 completed = 0;
        uint256 total = 0;

        for (uint256 i = 0; i < progressCount; i++) {
            if (progress[i].pathId == _pathId) {
                total++;
                if (progress[i].isCompleted) {
                    completed++;
                }
            }
        }

        return completed.mul(100).div(total);
    }

    // View functions
    function getLearningPath(uint256 _pathId) external view override returns (LearningPath memory) {
        return paths[_pathId];
    }

    function getPathProgress(uint256 _progressId) external view override returns (PathProgress memory) {
        return progress[_progressId];
    }

    // Owner functions
    function setMinDuration(uint256 _duration) external onlyOwner {
        minDuration = _duration;
    }

    function setMaxDifficulty(uint256 _difficulty) external onlyOwner {
        maxDifficulty = _difficulty;
    }
}
