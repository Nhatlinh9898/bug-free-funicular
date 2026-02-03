// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IContentManagement {
    // Content management
    function addContent(
        uint256 _courseId,
        string memory _contentURI,
        uint256 _contentType,
        uint256 _difficultyLevel,
        uint256 _duration
    ) external;

    function updateContent(
        uint256 _courseId,
        uint256 _contentId,
        string memory _contentURI,
        uint256 _contentType,
        uint256 _difficultyLevel,
        uint256 _duration
    ) external;

    // Access control
    function grantContentAccess(
        address _student,
        uint256 _courseId,
        uint256 _contentId
    ) external;

    function lockContent(
        address _student,
        uint256 _courseId,
        uint256 _contentId
    ) external;

    // View functions
    function getCourseContent(uint256 _courseId) external view returns (uint256[] memory, string[] memory, uint256[] memory, uint256[] memory, uint256[] memory, bool[] memory);
    function getContentAccess(address _student, uint256 _courseId) external view returns (address[] memory, uint256[] memory, uint256[] memory, uint256[] memory, bool[] memory);
}
