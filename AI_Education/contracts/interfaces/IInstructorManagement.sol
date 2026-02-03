// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IInstructorManagement {
    // Instructor management
    function addInstructor(string memory _name, string memory _bio) external;
    function assignCourse(address _instructor, uint256 _courseId) external;
    function updateInstructor(string memory _name, string memory _bio) external;
    function deactivateInstructor(address _instructor) external;

    // Rating system
    function updateRating(address _instructor, uint256 _rating) external;

    // View functions
    function getInstructor(address _instructor) external view returns (uint256, string memory, string memory, uint256, uint256, uint256, uint256, bool);
    function getCoursesTaught(address _instructor) external view returns (uint256[] memory);
}
