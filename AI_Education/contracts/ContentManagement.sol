// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IContentManagement.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract ContentManagement is IContentManagement, Ownable {
    using SafeMath for uint256;

    // Structs
    struct CourseContent {
        uint256 courseId;
        string contentURI;
        uint256 contentType;
        uint256 difficultyLevel;
        uint256 duration;
        bool isActive;
    }

    struct ContentAccess {
        address student;
        uint256 courseId;
        uint256 contentId;
        uint256 accessTime;
        bool isLocked;
    }

    // State variables
    mapping(uint256 => CourseContent[]) public courseContents;
    mapping(uint256 => mapping(address => ContentAccess[])) public contentAccess;
    uint256 public contentCount;
    uint256 public maxContentPerCourse;
    uint256 public minDuration;

    // Events
    event ContentAdded(uint256 indexed courseId, uint256 contentId);
    event ContentAccessGranted(address indexed student, uint256 indexed contentId);
    event ContentLocked(address indexed student, uint256 indexed contentId);

    // Constructor
    constructor(uint256 _maxContentPerCourse, uint256 _minDuration) {
        maxContentPerCourse = _maxContentPerCourse;
        minDuration = _minDuration;
    }

    // Content management
    function addContent(
        uint256 _courseId,
        string memory _contentURI,
        uint256 _contentType,
        uint256 _difficultyLevel,
        uint256 _duration
    ) external override onlyOwner {
        require(_duration >= minDuration, "Duration too short");
        require(courseContents[_courseId].length < maxContentPerCourse, "Course content limit reached");

        contentCount++;
        courseContents[_courseId].push(CourseContent(
            _courseId,
            _contentURI,
            _contentType,
            _difficultyLevel,
            _duration,
            true
        ));

        emit ContentAdded(_courseId, contentCount);
    }

    function updateContent(
        uint256 _courseId,
        uint256 _contentId,
        string memory _contentURI,
        uint256 _contentType,
        uint256 _difficultyLevel,
        uint256 _duration
    ) external override onlyOwner {
        require(_duration >= minDuration, "Duration too short");
        
        CourseContent storage content = courseContents[_courseId][_contentId];
        content.contentURI = _contentURI;
        content.contentType = _contentType;
        content.difficultyLevel = _difficultyLevel;
        content.duration = _duration;
    }

    // Access control
    function grantContentAccess(
        address _student,
        uint256 _courseId,
        uint256 _contentId
    ) external override {
        require(_student != address(0), "Invalid student address");
        
        contentAccess[_courseId][_student].push(ContentAccess(
            _student,
            _courseId,
            _contentId,
            block.timestamp,
            false
        ));

        emit ContentAccessGranted(_student, _contentId);
    }

    function lockContent(
        address _student,
        uint256 _courseId,
        uint256 _contentId
    ) external override {
        for (uint256 i = 0; i < contentAccess[_courseId][_student].length; i++) {
            if (contentAccess[_courseId][_student][i].contentId == _contentId) {
                contentAccess[_courseId][_student][i].isLocked = true;
                emit ContentLocked(_student, _contentId);
                break;
            }
        }
    }

    // View functions
    function getCourseContent(uint256 _courseId) external view override returns (CourseContent[] memory) {
        return courseContents[_courseId];
    }

    function getContentAccess(
        address _student,
        uint256 _courseId
    ) external view override returns (ContentAccess[] memory) {
        return contentAccess[_courseId][_student];
    }

    // Owner functions
    function setMaxContentPerCourse(uint256 _count) external onlyOwner {
        maxContentPerCourse = _count;
    }

    function setMinDuration(uint256 _duration) external onlyOwner {
        minDuration = _duration;
    }
}
