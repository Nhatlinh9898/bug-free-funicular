// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IStudentProfile {
    // Profile management
    function updateProfile(string memory _name, string memory _bio) external;
    function verifyProfile(address _student) external;

    // Achievement system
    function earnAchievement(address _student, string memory _title, string memory _description) external;

    // Update statistics
    function updateStatistics(
        address _student,
        uint256 _courses,
        uint256 _completed,
        uint256 _quizzes,
        uint256 _passed,
        uint256 _score
    ) external;

    // View functions
    function getProfile(address _student) external view returns (string memory, string memory, uint256, uint256, uint256, uint256, uint256, uint256, bool);
    function getAchievements(address _student) external view returns (uint256[] memory, string[] memory, string[] memory, uint256[] memory, bool[] memory);
}
