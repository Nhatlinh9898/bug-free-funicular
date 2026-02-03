// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IResearchCollaboration {
    // Project management
    function createResearchProject(string memory _title, string memory _description, uint256 _deadline, uint256 _minTeamSize, uint256 _maxTeamSize) external;

    // Team management
    function formTeam(uint256 _projectId, address[] memory _members) external;
    function updateProgress(uint256 _teamId, uint256 _progress) external;

    // View functions
    function getResearchProject(uint256 _projectId) external view returns (uint256, string memory, string memory, uint256, uint256, uint256, uint256, bool);
    function getResearchTeam(uint256 _teamId) external view returns (uint256, uint256, uint256[] memory, uint256, uint256, bool);
    function getTeamMembers(uint256 _teamId) external view returns (address[] memory);
}
