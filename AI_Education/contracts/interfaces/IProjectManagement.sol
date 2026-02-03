// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IProjectManagement {
    // Project management
    function createProject(
        uint256 _courseId,
        string memory _title,
        string memory _description,
        uint256 _deadline,
        uint256 _maxTeamSize
    ) external;

    function joinProject(uint256 _projectId) external;

    // Submission system
    function submitProject(uint256 _projectId, string memory _submissionURI) external;
    function gradeProject(uint256 _projectId, uint256 _score) external;

    // View functions
    function getProject(uint256 _projectId) external view returns (uint256, uint256, string memory, string memory, uint256, uint256, uint256, bool);
    function getProjectSubmission(uint256 _projectId) external view returns (address, uint256, string memory, uint256, uint256, bool);
    function getTeamMembers(uint256 _projectId) external view returns (address[] memory);
}
