// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IAnalytics.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract Analytics is IAnalytics, Ownable {
    using SafeMath for uint256;

    // Structs
    struct StudentPerformance {
        uint256 totalCourses;
        uint256 completedCourses;
        uint256 totalQuizzes;
        uint256 passedQuizzes;
        uint256 averageScore;
        uint256 lastActive;
    }

    struct CourseAnalytics {
        uint256 enrolledStudents;
        uint256 completedStudents;
        uint256 averageCompletionTime;
        uint256 averageScore;
    }

    // State variables
    mapping(address => StudentPerformance) public studentAnalytics;
    mapping(uint256 => CourseAnalytics) public courseAnalytics;
    uint256 public minActivityThreshold;
    uint256 public maxInactiveDays;

    // Events
    event StudentActivityUpdated(address indexed student, uint256 timestamp);
    event CourseAnalyticsUpdated(uint256 indexed courseId);

    // Constructor
    constructor(uint256 _minActivityThreshold, uint256 _maxInactiveDays) {
        minActivityThreshold = _minActivityThreshold;
        maxInactiveDays = _maxInactiveDays;
    }

    // Student analytics functions
    function updateStudentActivity(address _student, uint256 _courseId, bool _isCompletion) external override {
        require(_student != address(0), "Invalid student address");
        
        StudentPerformance storage perf = studentAnalytics[_student];
        perf.lastActive = block.timestamp;
        
        if (_isCompletion) {
            perf.completedCourses = perf.completedCourses.add(1);
        } else {
            perf.totalCourses = perf.totalCourses.add(1);
        }
        
        emit StudentActivityUpdated(_student, block.timestamp);
    }

    function updateStudentQuizScore(address _student, uint256 _score, bool _isPassed) external override {
        require(_student != address(0), "Invalid student address");
        
        StudentPerformance storage perf = studentAnalytics[_student];
        perf.totalQuizzes = perf.totalQuizzes.add(1);
        
        if (_isPassed) {
            perf.passedQuizzes = perf.passedQuizzes.add(1);
        }
        
        // Update average score
        uint256 totalQuizzes = perf.totalQuizzes;
        uint256 currentScore = perf.averageScore.mul(totalQuizzes.sub(1));
        perf.averageScore = currentScore.add(_score).div(totalQuizzes);
        
        emit StudentActivityUpdated(_student, block.timestamp);
    }

    // Course analytics functions
    function updateCourseAnalytics(uint256 _courseId, uint256 _completionTime, uint256 _score) external override {
        require(_courseId > 0, "Invalid course ID");
        
        CourseAnalytics storage analytics = courseAnalytics[_courseId];
        analytics.completedStudents = analytics.completedStudents.add(1);
        
        // Update average completion time
        uint256 totalStudents = analytics.completedStudents;
        uint256 currentTime = analytics.averageCompletionTime.mul(totalStudents.sub(1));
        analytics.averageCompletionTime = currentTime.add(_completionTime).div(totalStudents);
        
        // Update average score
        uint256 currentScore = analytics.averageScore.mul(totalStudents.sub(1));
        analytics.averageScore = currentScore.add(_score).div(totalStudents);
        
        emit CourseAnalyticsUpdated(_courseId);
    }

    // View functions
    function getStudentAnalytics(address _student) external view override returns (StudentPerformance memory) {
        return studentAnalytics[_student];
    }

    function getCourseAnalytics(uint256 _courseId) external view override returns (CourseAnalytics memory) {
        return courseAnalytics[_courseId];
    }

    function getInactiveStudents() external view override returns (address[] memory) {
        address[] memory inactiveStudents = new address[](0);
        
        // This is a simplified example - in a real implementation, we would need
        // to iterate through all students, which would require additional data structures
        // or pagination mechanisms
        
        return inactiveStudents;
    }

    // Owner functions
    function setMinActivityThreshold(uint256 _threshold) external onlyOwner {
        minActivityThreshold = _threshold;
    }

    function setMaxInactiveDays(uint256 _days) external onlyOwner {
        maxInactiveDays = _days;
    }
}
