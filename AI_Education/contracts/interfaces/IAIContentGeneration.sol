// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IAIContentGeneration {
    // Content generation
    function requestContent(string memory _topic, string memory _format, uint256 _length, uint256 _complexity) external;
    function generateContent(uint256 _requestId, string memory _contentURI, uint256 _qualityScore) external;
    function reviewContent(uint256 _contentId, uint256 _score) external;

    // View functions
    function getContentRequest(uint256 _requestId) external view returns (uint256, address, string memory, string memory, uint256, uint256, bool);
    function getGeneratedContent(uint256 _contentId) external view returns (uint256, uint256, string memory, uint256, uint256, bool);
    function getContentByTopic(uint256 _requestId) external view returns (uint256[] memory);
}
