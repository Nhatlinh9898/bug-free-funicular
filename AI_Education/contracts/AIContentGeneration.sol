// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IAIContentGeneration.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract AIContentGeneration is IAIContentGeneration, Ownable {
    using SafeMath for uint256;

    // Structs
    struct ContentRequest {
        uint256 requestId;
        address requester;
        string topic;
        string format;
        uint256 length;
        uint256 complexity;
        bool isCompleted;
    }

    struct GeneratedContent {
        uint256 contentId;
        uint256 requestId;
        string contentURI;
        uint256 qualityScore;
        uint256 generationTime;
        bool isReviewed;
    }

    // State variables
    mapping(uint256 => ContentRequest) public requests;
    mapping(uint256 => GeneratedContent) public generatedContent;
    mapping(uint256 => uint256[]) public topicContent;
    uint256 public requestCount;
    uint256 public contentCount;
    uint256 public minQualityScore;
    uint256 public maxGenerationTime;

    // Events
    event ContentRequested(uint256 indexed requestId, string topic);
    event ContentGenerated(uint256 indexed contentId, uint256 indexed requestId);
    event ContentReviewed(uint256 indexed contentId, uint256 score);

    // Constructor
    constructor(uint256 _minQualityScore, uint256 _maxGenerationTime) {
        minQualityScore = _minQualityScore;
        maxGenerationTime = _maxGenerationTime;
    }

    // Content generation
    function requestContent(
        string memory _topic,
        string memory _format,
        uint256 _length,
        uint256 _complexity
    ) external override {
        requestCount++;
        requests[requestCount] = ContentRequest(
            requestCount,
            msg.sender,
            _topic,
            _format,
            _length,
            _complexity,
            false
        );

        emit ContentRequested(requestCount, _topic);
    }

    function generateContent(
        uint256 _requestId,
        string memory _contentURI,
        uint256 _qualityScore
    ) external override onlyOwner {
        require(requests[_requestId].isCompleted == false, "Request already completed");
        require(_qualityScore >= minQualityScore, "Quality score too low");
        
        contentCount++;
        generatedContent[contentCount] = GeneratedContent(
            contentCount,
            _requestId,
            _contentURI,
            _qualityScore,
            block.timestamp,
            false
        );

        topicContent[requests[_requestId].requestId].push(contentCount);
        requests[_requestId].isCompleted = true;

        emit ContentGenerated(contentCount, _requestId);
    }

    function reviewContent(
        uint256 _contentId,
        uint256 _score
    ) external override onlyOwner {
        require(generatedContent[_contentId].isReviewed == false, "Content already reviewed");
        require(_score >= minQualityScore, "Score too low");
        
        generatedContent[_contentId].qualityScore = _score;
        generatedContent[_contentId].isReviewed = true;
        emit ContentReviewed(_contentId, _score);
    }

    // View functions
    function getContentRequest(uint256 _requestId) external view override returns (ContentRequest memory) {
        return requests[_requestId];
    }

    function getGeneratedContent(uint256 _contentId) external view override returns (GeneratedContent memory) {
        return generatedContent[_contentId];
    }

    function getContentByTopic(uint256 _requestId) external view override returns (uint256[] memory) {
        return topicContent[_requestId];
    }

    // Owner functions
    function setMinQualityScore(uint256 _score) external onlyOwner {
        minQualityScore = _score;
    }

    function setMaxGenerationTime(uint256 _time) external onlyOwner {
        maxGenerationTime = _time;
    }
}
