// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IFeedback {
    // Feedback submission
    function submitCourseFeedback(
        uint256 _courseId,
        uint256 _rating,
        string memory _comment,
        bool _isAnonymous
    ) external;

    function submitInstructorFeedback(
        address _instructor,
        uint256 _rating,
        string memory _comment,
        bool _isAnonymous
    ) external;

    // View functions
    function getCourseFeedbacks(uint256 _courseId) external view returns (uint256[] memory, uint256[] memory, string[] memory, uint256[] memory, bool[] memory);
    function getInstructorFeedbacks(address _instructor) external view returns (address[] memory, uint256[] memory, string[] memory, uint256[] memory, bool[] memory);
    function getCourseAverageRating(uint256 _courseId) external view returns (uint256);
    function getInstructorAverageRating(address _instructor) external view returns (uint256);
}
