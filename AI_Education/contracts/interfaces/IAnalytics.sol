// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IAnalytics {
    // Student analytics
    function updateStudentActivity(address _student, uint256 _courseId, bool _isCompletion) external;
    function updateStudentQuizScore(address _student, uint256 _score, bool _isPassed) external;
    function getStudentAnalytics(address _student) external view returns (uint256, uint256, uint256, uint256, uint256, uint256);

    // Course analytics
    function updateCourseAnalytics(uint256 _courseId, uint256 _completionTime, uint256 _score) external;
    function getCourseAnalytics(uint256 _courseId) external view returns (uint256, uint256, uint256, uint256);
    function getInactiveStudents() external view returns (address[] memory);
}
