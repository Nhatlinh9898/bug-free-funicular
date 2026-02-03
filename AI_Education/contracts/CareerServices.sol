// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/ICareerServices.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract CareerServices is ICareerServices, Ownable {
    using SafeMath for uint256;

    // Structs
    struct JobPosting {
        string title;
        string description;
        uint256 salary;
        uint256 experienceRequired;
        uint256 skillsRequired;
        bool isActive;
    }

    struct JobApplication {
        address student;
        uint256 jobId;
        uint256 applicationTime;
        string resumeURI;
        bool isReviewed;
    }

    // State variables
    mapping(uint256 => JobPosting) public jobPostings;
    mapping(uint256 => mapping(address => JobApplication)) public applications;
    uint256 public jobCount;
    uint256 public maxSalary;
    uint256 public minExperience;

    // Events
    event JobPosted(uint256 indexed jobId, string title, uint256 salary);
    event ApplicationSubmitted(address indexed student, uint256 indexed jobId);
    event ApplicationReviewed(address indexed student, uint256 indexed jobId);

    // Constructor
    constructor(uint256 _maxSalary, uint256 _minExperience) {
        maxSalary = _maxSalary;
        minExperience = _minExperience;
    }

    // Job posting
    function postJob(
        string memory _title,
        string memory _description,
        uint256 _salary,
        uint256 _experienceRequired,
        uint256 _skillsRequired
    ) external override onlyOwner {
        require(_salary <= maxSalary, "Salary too high");
        require(_experienceRequired >= minExperience, "Experience too low");

        jobCount++;
        jobPostings[jobCount] = JobPosting(
            _title,
            _description,
            _salary,
            _experienceRequired,
            _skillsRequired,
            true
        );

        emit JobPosted(jobCount, _title, _salary);
    }

    // Application management
    function submitApplication(
        uint256 _jobId,
        string memory _resumeURI
    ) external override {
        require(jobPostings[_jobId].isActive, "Job posting is not active");
        
        applications[_jobId][msg.sender] = JobApplication(
            msg.sender,
            _jobId,
            block.timestamp,
            _resumeURI,
            false
        );

        emit ApplicationSubmitted(msg.sender, _jobId);
    }

    function reviewApplication(
        uint256 _jobId,
        address _student
    ) external override onlyOwner {
        require(applications[_jobId][_student].isReviewed == false, "Application already reviewed");
        
        applications[_jobId][_student].isReviewed = true;
        emit ApplicationReviewed(_student, _jobId);
    }

    // View functions
    function getJobPosting(uint256 _jobId) external view override returns (JobPosting memory) {
        return jobPostings[_jobId];
    }

    function getApplications(uint256 _jobId) external view override returns (address[] memory, uint256[] memory, string[] memory, bool[] memory) {
        address[] memory applicants = new address[](applications[_jobId].length);
        uint256[] memory times = new uint256[](applications[_jobId].length);
        string[] memory resumes = new string[](applications[_jobId].length);
        bool[] memory reviewed = new bool[](applications[_jobId].length);
        uint256 counter = 0;

        for (uint256 i = 0; i < applications[_jobId].length; i++) {
            if (applications[_jobId][i].student != address(0)) {
                applicants[counter] = applications[_jobId][i].student;
                times[counter] = applications[_jobId][i].applicationTime;
                resumes[counter] = applications[_jobId][i].resumeURI;
                reviewed[counter] = applications[_jobId][i].isReviewed;
                counter++;
            }
        }

        return (applicants, times, resumes, reviewed);
    }

    // Owner functions
    function setMaxSalary(uint256 _salary) external onlyOwner {
        maxSalary = _salary;
    }

    function setMinExperience(uint256 _experience) external onlyOwner {
        minExperience = _experience;
    }
}
