// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface AILearningPath {
    // Path management
    function createLearningPath(string memory _name, string memory _description, uint256[] memory _courses, uint256 _duration, uint256 _difficultyLevel) external;
    function startLearningPath(uint256 _pathId) external;
    function updatePathProgress(uint256 _progressId, uint256 _courseId, uint256 _score) external;

    // Analytics functions
    function calculatePathCompletionRate(uint256 _pathId) external view returns (uint256);

    // View functions
    function getLearningPath(uint256 _pathId) external view returns (uint256, string memory, string memory, uint256[] memory, uint256, uint256, bool);
    function getPathProgress(uint256 _progressId) external view returns (uint256, address, uint256, uint256, uint256, uint256, bool);
}
