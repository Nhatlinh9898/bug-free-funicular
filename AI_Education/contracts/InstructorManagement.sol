// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IInstructorManagement.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract InstructorManagement is IInstructorManagement, Ownable {
    using SafeMath for uint256;

    // Structs
    struct Instructor {
        uint256 instructorId;
        string name;
        string bio;
        uint256 rating;
        uint256 totalRatings;
        uint256 coursesTaught;
        uint256 studentsTaught;
        bool isActive;
    }

    struct CourseAssignment {
        uint256 courseId;
        uint256 assignmentTime;
        bool isActive;
    }

    // State variables
    mapping(address => Instructor) public instructors;
    mapping(address => CourseAssignment[]) public assignments;
    uint256 public instructorCount;
    uint256 public minRating;
    uint256 public maxBioLength;

    // Events
    event InstructorAdded(address indexed instructor, uint256 instructorId);
    event CourseAssigned(address indexed instructor, uint256 courseId);
    event InstructorDeactivated(address indexed instructor);

    // Constructor
    constructor(uint256 _minRating, uint256 _maxBioLength) {
        minRating = _minRating;
        maxBioLength = _maxBioLength;
    }

    // Instructor management
    function addInstructor(
        string memory _name,
        string memory _bio
    ) external override onlyOwner {
        require(bytes(_bio).length <= maxBioLength, "Bio too long");
        
        instructorCount++;
        instructors[msg.sender] = Instructor(
            instructorCount,
            _name,
            _bio,
            0,
            0,
            0,
            0,
            true
        );

        emit InstructorAdded(msg.sender, instructorCount);
    }

    function assignCourse(
        address _instructor,
        uint256 _courseId
    ) external override onlyOwner {
        require(instructors[_instructor].isActive, "Instructor is not active");
        
        assignments[_instructor].push(CourseAssignment(
            _courseId,
            block.timestamp,
            true
        ));

        instructors[_instructor].coursesTaught = instructors[_instructor].coursesTaught.add(1);
        emit CourseAssigned(_instructor, _courseId);
    }

    function updateInstructor(
        string memory _name,
        string memory _bio
    ) external override {
        require(instructors[msg.sender].isActive, "Instructor is not active");
        require(bytes(_bio).length <= maxBioLength, "Bio too long");
        
        instructors[msg.sender].name = _name;
        instructors[msg.sender].bio = _bio;
    }

    // Rating system
    function updateRating(
        address _instructor,
        uint256 _rating
    ) external override {
        require(_rating >= minRating, "Rating too low");
        require(instructors[_instructor].isActive, "Instructor is not active");
        
        Instructor storage instructor = instructors[_instructor];
        uint256 totalRatings = instructor.totalRatings.add(1);
        uint256 currentRating = instructor.rating.mul(instructor.totalRatings);
        instructor.rating = currentRating.add(_rating).div(totalRatings);
        instructor.totalRatings = totalRatings;
    }

    // View functions
    function getInstructor(address _instructor) external view override returns (Instructor memory) {
        return instructors[_instructor];
    }

    function getCoursesTaught(address _instructor) external view override returns (uint256[] memory) {
        uint256[] memory courseIds = new uint256[](assignments[_instructor].length);
        for (uint256 i = 0; i < assignments[_instructor].length; i++) {
            courseIds[i] = assignments[_instructor][i].courseId;
        }
        return courseIds;
    }

    // Owner functions
    function deactivateInstructor(address _instructor) external override onlyOwner {
        require(instructors[_instructor].isActive, "Instructor is already deactivated");
        instructors[_instructor].isActive = false;
        emit InstructorDeactivated(_instructor);
    }

    function setMinRating(uint256 _rating) external onlyOwner {
        minRating = _rating;
    }

    function setMaxBioLength(uint256 _length) external onlyOwner {
        maxBioLength = _length;
    }
}
