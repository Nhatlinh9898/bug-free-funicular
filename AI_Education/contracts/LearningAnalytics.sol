// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/ILearningAnalytics.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract LearningAnalytics is ILearningAnalytics, Ownable {
    using SafeMath for uint256;

    // Structs
    struct CourseAnalytics {
        uint256 courseId;
        uint256 totalStudents;
        uint256 completedStudents;
        uint256 averageScore;
        uint256 completionRate;
        uint256 engagementRate;
    }

    struct StudentAnalytics {
        uint256 studentId;
        uint256 coursesCompleted;
        uint256 totalScore;
        uint256 averageScore;
        uint256 engagementScore;
        uint256 lastActive;
    }

    // State variables
    mapping(uint256 => CourseAnalytics) public courseAnalytics;
    mapping(address => StudentAnalytics) public studentAnalytics;
    uint256 public engagementThreshold;
    uint256 public maxCoursesPerStudent;

    // Events
    event AnalyticsUpdated(uint256 indexed courseId, uint256 totalStudents, uint256 completionRate);
    event StudentAnalyticsUpdated(address indexed student, uint256 coursesCompleted, uint256 engagementScore);

    // Constructor
    constructor(uint256 _engagementThreshold, uint256 _maxCoursesPerStudent) {
        engagementThreshold = _engagementThreshold;
        maxCoursesPerStudent = _maxCoursesPerStudent;
    }

    // Analytics management
    function updateCourseAnalytics(
        uint256 _courseId,
        uint256 _students,
        uint256 _completed,
        uint256 _score,
        uint256 _engagement
    ) external override onlyOwner {
        courseAnalytics[_courseId] = CourseAnalytics(
            _courseId,
            _students,
            _completed,
            _score,
            _completed.mul(100).div(_students),
            _engagement
        );

        emit AnalyticsUpdated(_courseId, _students, _completed.mul(100).div(_students));
    }

    function updateStudentAnalytics(
        address _student,
        uint256 _coursesCompleted,
        uint256 _score,
        uint256 _engagement
    ) external override {
        require(_engagement >= engagementThreshold, "Engagement too low");
        
        StudentAnalytics storage analytics = studentAnalytics[_student];
        analytics.coursesCompleted = analytics.coursesCompleted.add(_coursesCompleted);
        analytics.totalScore = analytics.totalScore.add(_score);
        analytics.engagementScore = analytics.engagementScore.add(_engagement);
        analytics.lastActive = block.timestamp;

        emit StudentAnalyticsUpdated(_student, analytics.coursesCompleted, analytics.engagementScore);
    }

    // Analysis functions
    function calculateCoursePerformance(uint256 _courseId) external view override returns (uint256, uint256, uint256) {
        CourseAnalytics memory analytics = courseAnalytics[_courseId];
        uint256 completionRate = analytics.completedStudents.mul(100).div(analytics.totalStudents);
        uint256 engagementRate = analytics.engagementRate.mul(100).div(analytics.totalStudents);
        return (completionRate, engagementRate, analytics.averageScore);
    }

    function calculateStudentPerformance(address _student) external view override returns (uint256, uint256, uint256) {
        StudentAnalytics memory analytics = studentAnalytics[_student];
        uint256 avgScore = analytics.totalScore.div(analytics.coursesCompleted);
        uint256 avgEngagement = analytics.engagementScore.div(analytics.coursesCompleted);
        return (analytics.coursesCompleted, avgScore, avgEngagement);
    }

    // View functions
    function getCourseAnalytics(uint256 _courseId) external view override returns (CourseAnalytics memory) {
        return courseAnalytics[_courseId];
    }

    function getStudentAnalytics(address _student) external view override returns (StudentAnalytics memory) {
        return studentAnalytics[_student];
    }

    // Owner functions
    function setEngagementThreshold(uint256 _threshold) external onlyOwner {
        engagementThreshold = _threshold;
    }

    function setMaxCoursesPerStudent(uint256 _count) external onlyOwner {
        maxCoursesPerStudent = _count;
    }
}
