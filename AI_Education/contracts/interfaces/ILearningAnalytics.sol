// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface ILearningAnalytics {
    // Analytics management
    function updateCourseAnalytics(
        uint256 _courseId,
        uint256 _students,
        uint256 _completed,
        uint256 _score,
        uint256 _engagement
    ) external;

    function updateStudentAnalytics(
        address _student,
        uint256 _coursesCompleted,
        uint256 _score,
        uint256 _engagement
    ) external;

    // Analysis functions
    function calculateCoursePerformance(uint256 _courseId) external view returns (uint256, uint256, uint256);
    function calculateStudentPerformance(address _student) external view returns (uint256, uint256, uint256);

    // View functions
    function getCourseAnalytics(uint256 _courseId) external view returns (uint256, uint256, uint256, uint256, uint256);
    function getStudentAnalytics(address _student) external view returns (uint256, uint256, uint256, uint256, uint256);
}
