// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IEducation.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract Education is IEducation, Ownable {
    using SafeMath for uint256;

    // Structs
    struct Course {
        string name;
        uint256 duration;
        uint256 maxStudents;
        uint256 price;
        bool isActive;
    }

    struct Student {
        uint256 enrolledCourses;
        mapping(uint256 => bool) courses;
        uint256 balance;
    }

    // State variables
    mapping(uint256 => Course) public courses;
    mapping(address => Student) public students;
    uint256 public courseCount;
    uint256 public studentCount;
    uint256 public minCoursePrice;
    uint256 public maxCourseDuration;

    // Events
    event CourseCreated(uint256 indexed courseId, string name, uint256 duration);
    event CourseUpdated(uint256 indexed courseId, string name, uint256 duration);
    event CourseDeleted(uint256 indexed courseId);
    event StudentEnrolled(address indexed student, uint256 indexed courseId);
    event CourseCompleted(address indexed student, uint256 indexed courseId);

    // Modifiers
    modifier courseExists(uint256 _courseId) {
        require(_courseId <= courseCount, "Course does not exist");
        _;
    }

    modifier studentNotEnrolled(uint256 _courseId) {
        require(!students[msg.sender].courses[_courseId], "Already enrolled");
        _;
    }

    // Constructor
    constructor(uint256 _minCoursePrice, uint256 _maxCourseDuration) {
        minCoursePrice = _minCoursePrice;
        maxCourseDuration = _maxCourseDuration;
    }

    // Course management functions
    function createCourse(
        string memory _name,
        uint256 _duration,
        uint256 _maxStudents,
        uint256 _price
    ) external override onlyOwner {
        require(_price >= minCoursePrice, "Price too low");
        require(_duration <= maxCourseDuration, "Duration too long");

        courseCount++;
        courses[courseCount] = Course(
            _name,
            _duration,
            _maxStudents,
            _price,
            true
        );

        emit CourseCreated(courseCount, _name, _duration);
    }

    function updateCourse(
        uint256 _courseId,
        string memory _name,
        uint256 _duration,
        uint256 _maxStudents,
        uint256 _price
    ) external override onlyOwner courseExists(_courseId) {
        require(_price >= minCoursePrice, "Price too low");
        require(_duration <= maxCourseDuration, "Duration too long");

        Course storage course = courses[_courseId];
        course.name = _name;
        course.duration = _duration;
        course.maxStudents = _maxStudents;
        course.price = _price;

        emit CourseUpdated(_courseId, _name, _duration);
    }

    function deleteCourse(uint256 _courseId) external override onlyOwner courseExists(_courseId) {
        courses[_courseId].isActive = false;
        emit CourseDeleted(_courseId);
    }

    // Student enrollment functions
    function enroll(uint256 _courseId) external payable override courseExists(_courseId) studentNotEnrolled(_courseId) {
        Course storage course = courses[_courseId];
        require(course.isActive, "Course is not active");
        require(msg.value >= course.price, "Insufficient payment");
        require(course.maxStudents > students[_courseId].enrolledCourses, "Course is full");

        students[msg.sender].courses[_courseId] = true;
        students[msg.sender].enrolledCourses++;
        students[msg.sender].balance += msg.value;

        emit StudentEnrolled(msg.sender, _courseId);
    }

    function completeCourse(uint256 _courseId) external override courseExists(_courseId) {
        require(students[msg.sender].courses[_courseId], "Not enrolled");
        require(courses[_courseId].isActive, "Course is not active");

        students[msg.sender].courses[_courseId] = false;
        students[msg.sender].enrolledCourses--;

        emit CourseCompleted(msg.sender, _courseId);
    }

    // View functions
    function getCourse(uint256 _courseId) external view override returns (Course memory) {
        return courses[_courseId];
    }

    function getStudentCourses(address _student) external view override returns (uint256[] memory) {
        uint256[] memory courseIds = new uint256[](students[_student].enrolledCourses);
        uint256 counter = 0;
        
        for (uint256 i = 1; i <= courseCount; i++) {
            if (students[_student].courses[i]) {
                courseIds[counter] = i;
                counter++;
            }
        }
        
        return courseIds;
    }

    // Owner functions
    function setMinCoursePrice(uint256 _price) external onlyOwner {
        minCoursePrice = _price;
    }

    function setMaxCourseDuration(uint256 _duration) external onlyOwner {
        maxCourseDuration = _duration;
    }

    // Withdraw funds
    function withdraw(uint256 _amount) external onlyOwner {
        require(address(this).balance >= _amount, "Insufficient balance");
        payable(owner()).transfer(_amount);
    }
}
