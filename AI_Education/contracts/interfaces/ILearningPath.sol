// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface ILearningPath {
    // Path management
    function createPath(
        string memory _name,
        string memory _description,
        uint256[] memory _courses,
        uint256 _duration,
        uint256 _difficultyLevel
    ) external;

    function startPath(uint256 _pathId) external;
    function updateProgress(uint256 _pathId, uint256 _courseId, uint256 _score) external;

    // View functions
    function getLearningPath(uint256 _pathId) external view returns (uint256, string memory, string memory, uint256[] memory, uint256, uint256, bool);
    function getPathProgress(address _student, uint256 _pathId) external view returns (uint256, uint256, uint256, uint256, bool);
    function getAvailablePaths(address _student) external view returns (uint256[] memory);
}
