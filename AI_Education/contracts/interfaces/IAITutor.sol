// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IAITutor {
    // Student management
    function updateStudentProfile(
        address _student,
        uint256 _learningSpeed,
        uint256 _preferredLearningStyle
    ) external;

    // Material management
    function addLearningMaterial(
        uint256 _courseId,
        string memory _contentURI,
        uint256 _difficultyLevel,
        uint256 _learningStyle
    ) external;

    // Recommendation system
    function getRecommendedMaterial(address _student, uint256 _courseId) external view returns (uint256);

    // View functions
    function getStudentProfile(address _student) external view returns (uint256, uint256, uint256, uint256);
    function getCourseMaterials(uint256 _courseId) external view returns (uint256[] memory, string[] memory, uint256[] memory, uint256[] memory, bool[] memory);
}
