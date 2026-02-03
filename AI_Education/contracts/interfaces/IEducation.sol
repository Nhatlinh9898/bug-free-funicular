// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IEducation {
    // Course management
    function createCourse(
        string memory _name,
        uint256 _duration,
        uint256 _maxStudents,
        uint256 _price
    ) external;

    function updateCourse(
        uint256 _courseId,
        string memory _name,
        uint256 _duration,
        uint256 _maxStudents,
        uint256 _price
    ) external;

    function deleteCourse(uint256 _courseId) external;

    // Student enrollment
    function enroll(uint256 _courseId) external payable;
    function completeCourse(uint256 _courseId) external;

    // View functions
    function getCourse(uint256 _courseId) external view returns (string memory, uint256, uint256, uint256, bool);
    function getStudentCourses(address _student) external view returns (uint256[] memory);
}
