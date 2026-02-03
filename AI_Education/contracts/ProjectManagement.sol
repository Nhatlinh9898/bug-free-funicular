// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IProjectManagement.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract ProjectManagement is IProjectManagement, Ownable {
    using SafeMath for uint256;

    // Structs
    struct Project {
        uint256 projectId;
        uint256 courseId;
        string title;
        string description;
        uint256 deadline;
        uint256 maxTeamSize;
        uint256 currentTeamSize;
        bool isActive;
    }

    struct ProjectSubmission {
        address teamLeader;
        uint256 projectId;
        string submissionURI;
        uint256 submissionTime;
        uint256 score;
        bool isGraded;
    }

    // State variables
    mapping(uint256 => Project) public projects;
    mapping(uint256 => mapping(address => bool)) public teamMembers;
    mapping(uint256 => ProjectSubmission) public submissions;
    uint256 public projectCount;
    uint256 public maxProjectsPerCourse;
    uint256 public minTeamSize;

    // Events
    event ProjectCreated(uint256 indexed projectId, uint256 courseId, string title);
    event TeamMemberAdded(uint256 indexed projectId, address indexed member);
    event ProjectSubmitted(uint256 indexed projectId, address indexed teamLeader);
    event ProjectGraded(uint256 indexed projectId, uint256 score);

    // Constructor
    constructor(uint256 _maxProjectsPerCourse, uint256 _minTeamSize) {
        maxProjectsPerCourse = _maxProjectsPerCourse;
        minTeamSize = _minTeamSize;
    }

    // Project management
    function createProject(
        uint256 _courseId,
        string memory _title,
        string memory _description,
        uint256 _deadline,
        uint256 _maxTeamSize
    ) external override onlyOwner {
        require(_maxTeamSize >= minTeamSize, "Team size too small");
        
        projectCount++;
        projects[projectCount] = Project(
            projectCount,
            _courseId,
            _title,
            _description,
            _deadline,
            _maxTeamSize,
            0,
            true
        );

        emit ProjectCreated(projectCount, _courseId, _title);
    }

    function joinProject(uint256 _projectId) external override {
        require(projects[_projectId].isActive, "Project is not active");
        require(!teamMembers[_projectId][msg.sender], "Already a team member");
        require(projects[_projectId].currentTeamSize < projects[_projectId].maxTeamSize, "Team is full");

        teamMembers[_projectId][msg.sender] = true;
        projects[_projectId].currentTeamSize = projects[_projectId].currentTeamSize.add(1);
        emit TeamMemberAdded(_projectId, msg.sender);
    }

    // Submission system
    function submitProject(
        uint256 _projectId,
        string memory _submissionURI
    ) external override {
        require(projects[_projectId].isActive, "Project is not active");
        require(teamMembers[_projectId][msg.sender], "Not a team member");
        require(submissions[_projectId].submissionTime == 0, "Project already submitted");
        require(block.timestamp <= projects[_projectId].deadline, "Submission deadline passed");

        submissions[_projectId] = ProjectSubmission(
            msg.sender,
            _projectId,
            _submissionURI,
            block.timestamp,
            0,
            false
        );

        emit ProjectSubmitted(_projectId, msg.sender);
    }

    function gradeProject(
        uint256 _projectId,
        uint256 _score
    ) external override onlyOwner {
        require(submissions[_projectId].submissionTime > 0, "Project not submitted");
        require(!submissions[_projectId].isGraded, "Project already graded");

        submissions[_projectId].score = _score;
        submissions[_projectId].isGraded = true;
        emit ProjectGraded(_projectId, _score);
    }

    // View functions
    function getProject(uint256 _projectId) external view override returns (Project memory) {
        return projects[_projectId];
    }

    function getProjectSubmission(uint256 _projectId) external view override returns (ProjectSubmission memory) {
        return submissions[_projectId];
    }

    function getTeamMembers(uint256 _projectId) external view override returns (address[] memory) {
        address[] memory members = new address[](projects[_projectId].currentTeamSize);
        uint256 counter = 0;

        for (uint256 i = 0; i < teamMembers[_projectId].length; i++) {
            if (teamMembers[_projectId][i]) {
                members[counter] = i;
                counter++;
            }
        }

        return members;
    }

    // Owner functions
    function setMaxProjectsPerCourse(uint256 _count) external onlyOwner {
        maxProjectsPerCourse = _count;
    }

    function setMinTeamSize(uint256 _size) external onlyOwner {
        minTeamSize = _size;
    }
}
