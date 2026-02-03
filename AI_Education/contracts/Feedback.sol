// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IFeedback.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract Feedback is IFeedback, Ownable {
    using SafeMath for uint256;

    // Structs
    struct CourseFeedback {
        uint256 courseId;
        uint256 rating;
        string comment;
        uint256 timestamp;
        bool isAnonymous;
    }

    struct InstructorFeedback {
        address instructor;
        uint256 rating;
        string comment;
        uint256 timestamp;
        bool isAnonymous;
    }

    // State variables
    mapping(uint256 => CourseFeedback[]) public courseFeedbacks;
    mapping(address => InstructorFeedback[]) public instructorFeedbacks;
    uint256 public minRating;
    uint256 public maxRating;
    uint256 public feedbackCount;

    // Events
    event FeedbackSubmitted(address indexed student, uint256 courseId, uint256 rating);
    event InstructorRated(address indexed student, address indexed instructor, uint256 rating);

    // Constructor
    constructor(uint256 _minRating, uint256 _maxRating) {
        minRating = _minRating;
        maxRating = _maxRating;
    }

    // Feedback submission
    function submitCourseFeedback(
        uint256 _courseId,
        uint256 _rating,
        string memory _comment,
        bool _isAnonymous
    ) external override {
        require(_rating >= minRating && _rating <= maxRating, "Invalid rating");

        feedbackCount++;
        courseFeedbacks[_courseId].push(CourseFeedback(
            _courseId,
            _rating,
            _comment,
            block.timestamp,
            _isAnonymous
        ));

        emit FeedbackSubmitted(msg.sender, _courseId, _rating);
    }

    function submitInstructorFeedback(
        address _instructor,
        uint256 _rating,
        string memory _comment,
        bool _isAnonymous
    ) external override {
        require(_rating >= minRating && _rating <= maxRating, "Invalid rating");
        require(_instructor != address(0), "Invalid instructor address");

        feedbackCount++;
        instructorFeedbacks[_instructor].push(InstructorFeedback(
            _instructor,
            _rating,
            _comment,
            block.timestamp,
            _isAnonymous
        ));

        emit InstructorRated(msg.sender, _instructor, _rating);
    }

    // View functions
    function getCourseFeedbacks(uint256 _courseId) external view override returns (CourseFeedback[] memory) {
        return courseFeedbacks[_courseId];
    }

    function getInstructorFeedbacks(address _instructor) external view override returns (InstructorFeedback[] memory) {
        return instructorFeedbacks[_instructor];
    }

    function getCourseAverageRating(uint256 _courseId) external view override returns (uint256) {
        uint256 totalRating = 0;
        uint256 feedbackCount = courseFeedbacks[_courseId].length;

        for (uint256 i = 0; i < feedbackCount; i++) {
            totalRating = totalRating.add(courseFeedbacks[_courseId][i].rating);
        }

        if (feedbackCount == 0) return 0;
        return totalRating.div(feedbackCount);
    }

    function getInstructorAverageRating(address _instructor) external view override returns (uint256) {
        uint256 totalRating = 0;
        uint256 feedbackCount = instructorFeedbacks[_instructor].length;

        for (uint256 i = 0; i < feedbackCount; i++) {
            totalRating = totalRating.add(instructorFeedbacks[_instructor][i].rating);
        }

        if (feedbackCount == 0) return 0;
        return totalRating.div(feedbackCount);
    }

    // Owner functions
    function setMinRating(uint256 _rating) external onlyOwner {
        minRating = _rating;
    }

    function setMaxRating(uint256 _rating) external onlyOwner {
        maxRating = _rating;
    }
}
