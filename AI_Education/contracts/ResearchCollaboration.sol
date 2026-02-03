// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IResearchCollaboration.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract ResearchCollaboration is IResearchCollaboration, Ownable {
    using SafeMath for uint256;

    // Structs
    struct ResearchProject {
        uint256 projectId;
        string title;
        string description;
        uint256 deadline;
        uint256 minTeamSize;
        uint256 maxTeamSize;
        uint256 currentTeamSize;
        bool isActive;
    }

    struct ResearchTeam {
        uint256 teamId;
        uint256 projectId;
        uint256[] members;
        uint256 progress;
        uint256 lastUpdate;
        bool isComplete;
    }

    // State variables
    mapping(uint256 => ResearchProject) public projects;
    mapping(uint256 => ResearchTeam) public teams;
    mapping(uint256 => mapping(address => bool)) public teamMembers;
    uint256 public projectCount;
    uint256 public teamCount;
    uint256 public minProgressUpdate;
    uint256 public maxProjectsPerUser;

    // Events
    event ProjectCreated(uint256 indexed projectId, string title);
    event TeamFormed(uint256 indexed teamId, uint256 projectId);
    event MemberJoined(uint256 indexed teamId, address indexed member);
    event ProgressUpdated(uint256 indexed teamId, uint256 progress);

    // Constructor
    constructor(uint256 _minProgressUpdate, uint256 _maxProjectsPerUser) {
        minProgressUpdate = _minProgressUpdate;
        maxProjectsPerUser = _maxProjectsPerUser;
    }

    // Project management
    function createResearchProject(
        string memory _title,
        string memory _description,
        uint256 _deadline,
        uint256 _minTeamSize,
        uint256 _maxTeamSize
    ) external override onlyOwner {
        require(_minTeamSize <= _maxTeamSize, "Invalid team size");
        
        projectCount++;
        projects[projectCount] = ResearchProject(
            projectCount,
            _title,
            _description,
            _deadline,
            _minTeamSize,
            _maxTeamSize,
            0,
            true
        );

        emit ProjectCreated(projectCount, _title);
    }

    // Team management
    function formTeam(
        uint256 _projectId,
        address[] memory _members
    ) external override {
        require(projects[_projectId].isActive, "Project is not active");
        require(_members.length >= projects[_projectId].minTeamSize, "Team too small");
        require(_members.length <= projects[_projectId].maxTeamSize, "Team too large");
        
        teamCount++;
        teams[teamCount] = ResearchTeam(
            teamCount,
            _projectId,
            _members,
            0,
            block.timestamp,
            false
        );

        for (uint256 i = 0; i < _members.length; i++) {
            teamMembers[teamCount][_members[i]] = true;
        }

        emit TeamFormed(teamCount, _projectId);
    }

    function updateProgress(
        uint256 _teamId,
        uint256 _progress
    ) external override {
        require(teams[_teamId].isComplete == false, "Team already complete");
        require(teamMembers[_teamId][msg.sender], "Not a team member");
        require(_progress >= teams[_teamId].progress.add(minProgressUpdate), "Progress update too small");
        
        teams[_teamId].progress = _progress;
        teams[_teamId].lastUpdate = block.timestamp;

        if (_progress >= 100) {
            teams[_teamId].isComplete = true;
        }

        emit ProgressUpdated(_teamId, _progress);
    }

    // View functions
    function getResearchProject(uint256 _projectId) external view override returns (ResearchProject memory) {
        return projects[_projectId];
    }

    function getResearchTeam(uint256 _teamId) external view override returns (ResearchTeam memory) {
        return teams[_teamId];
    }

    function getTeamMembers(uint256 _teamId) external view override returns (address[] memory) {
        return teams[_teamId].members;
    }

    // Owner functions
    function setMinProgressUpdate(uint256 _update) external onlyOwner {
        minProgressUpdate = _update;
    }

    function setMaxProjectsPerUser(uint256 _count) external onlyOwner {
        maxProjectsPerUser = _count;
    }
}
