// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface ICareerServices {
    // Job posting
    function postJob(
        string memory _title,
        string memory _description,
        uint256 _salary,
        uint256 _experienceRequired,
        uint256 _skillsRequired
    ) external;

    // Application management
    function submitApplication(uint256 _jobId, string memory _resumeURI) external;
    function reviewApplication(uint256 _jobId, address _student) external;

    // View functions
    function getJobPosting(uint256 _jobId) external view returns (string memory, string memory, uint256, uint256, uint256, bool);
    function getApplications(uint256 _jobId) external view returns (address[] memory, uint256[] memory, string[] memory, bool[] memory);
}
