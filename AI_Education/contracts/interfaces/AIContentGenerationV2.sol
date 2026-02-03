// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface AIContentGenerationV2 {
    // Content generation
    function requestContent(string memory _topic, string memory _format, uint256 _length, uint256 _complexity, uint256 _style) external;
    function generateContent(uint256 _requestId, string memory _contentURI, uint256 _qualityScore, uint256 _styleScore) external;
    function reviewContent(uint256 _contentId, uint256 _qualityScore, uint256 _styleScore) external;

    // Analytics functions
    function calculateContentQuality(uint256 _contentId) external view returns (uint256);

    // View functions
    function getContentRequest(uint256 _requestId) external view returns (uint256, address, string memory, string memory, uint256, uint256, uint256, bool);
    function getGeneratedContent(uint256 _contentId) external view returns (uint256, uint256, string memory, uint256, uint256, uint256, bool);
}
