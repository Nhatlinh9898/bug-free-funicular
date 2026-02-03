// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/AIContentGenerationV4.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract AIContentGenerationV4 is AIContentGenerationV4, Ownable {
    using SafeMath for uint256;

    // Structs
    struct ContentRequest {
        uint256 requestId;
        address requester;
        string topic;
        string format;
        uint256 length;
        uint256 complexity;
        uint256 style;
        uint256 purpose;
        uint256 mode;
        bool isCompleted;
    }

    struct GeneratedContent {
        uint256 contentId;
        uint256 requestId;
        string contentURI;
        uint256 qualityScore;
        uint256 generationTime;
        uint256 styleScore;
        uint256 purposeScore;
        uint256 modeScore;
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
    uint256 public maxStyleScore;
    uint256 public maxPurposeScore;
    uint256 public maxModeScore;

    // Events
    event ContentRequested(uint256 indexed requestId, string topic);
    event ContentGenerated(uint256 indexed contentId, uint256 indexed requestId);
    event ContentReviewed(uint256 indexed contentId, uint256 qualityScore, uint256 styleScore, uint256 purposeScore, uint256 modeScore);

    // Constructor
    constructor(
        uint256 _minQualityScore,
        uint256 _maxGenerationTime,
        uint256 _maxStyleScore,
        uint256 _maxPurposeScore,
        uint256 _maxModeScore
    ) {
        minQualityScore = _minQualityScore;
        maxGenerationTime = _maxGenerationTime;
        maxStyleScore = _maxStyleScore;
        maxPurposeScore = _maxPurposeScore;
        maxModeScore = _maxModeScore;
    }

    // Content generation
    function requestContent(
        string memory _topic,
        string memory _format,
        uint256 _length,
        uint256 _complexity,
        uint256 _style,
        uint256 _purpose,
        uint256 _mode
    ) external override {
        require(_style <= maxStyleScore, "Style score too high");
        require(_purpose <= maxPurposeScore, "Purpose score too high");
        require(_mode <= maxModeScore, "Mode score too high");
        
        requestCount++;
        requests[requestCount] = ContentRequest(
            requestCount,
            msg.sender,
            _topic,
            _format,
            _length,
            _complexity,
            _style,
            _purpose,
            _mode,
            false
        );

        emit ContentRequested(requestCount, _topic);
    }

    function generateContent(
        uint256 _requestId,
        string memory _contentURI,
        uint256 _qualityScore,
        uint256 _styleScore,
        uint256 _purposeScore,
        uint256 _modeScore
    ) external override onlyOwner {
        require(requests[_requestId].isCompleted == false, "Request already completed");
        require(_qualityScore >= minQualityScore, "Quality score too low");
        require(_styleScore <= maxStyleScore, "Style score too high");
        require(_purposeScore <= maxPurposeScore, "Purpose score too high");
        require(_modeScore <= maxModeScore, "Mode score too high");
        
        contentCount++;
        generatedContent[contentCount] = GeneratedContent(
            contentCount,
            _requestId,
            _contentURI,
            _qualityScore,
            block.timestamp,
            _styleScore,
            _purposeScore,
            _modeScore,
            false
        );

        topicContent[requests[_requestId].requestId].push(contentCount);
        requests[_requestId].isCompleted = true;

        emit ContentGenerated(contentCount, _requestId);
    }

    function reviewContent(
        uint256 _contentId,
        uint256 _qualityScore,
        uint256 _styleScore,
        uint256 _purposeScore,
        uint256 _modeScore
    ) external override onlyOwner {
        require(generatedContent[_contentId].isReviewed == false, "Content already reviewed");
        require(_qualityScore >= minQualityScore, "Quality score too low");
        require(_styleScore <= maxStyleScore, "Style score too high");
        require(_purposeScore <= maxPurposeScore, "Purpose score too high");
        require(_modeScore <= maxModeScore, "Mode score too high");
        
        generatedContent[_contentId].qualityScore = _qualityScore;
        generatedContent[_contentId].styleScore = _styleScore;
        generatedContent[_contentId].purposeScore = _purposeScore;
        generatedContent[_contentId].modeScore = _modeScore;
        generatedContent[_contentId].isReviewed = true;
        emit ContentReviewed(_contentId, _qualityScore, _styleScore, _purposeScore, _modeScore);
    }

    // Analytics functions
    function calculateContentQuality(
        uint256 _contentId
    ) external view override returns (uint256) {
        GeneratedContent memory content = generatedContent[_contentId];
        return content.qualityScore.add(content.styleScore).add(content.purposeScore).add(content.modeScore).div(4);
    }

    // View functions
    function getContentRequest(uint256 _requestId) external view override returns (ContentRequest memory) {
        return requests[_requestId];
    }

    function getGeneratedContent(uint256 _contentId) external view override returns (GeneratedContent memory) {
        return generatedContent[_contentId];
    }

    // Owner functions
    function setMinQualityScore(uint256 _score) external onlyOwner {
        minQualityScore = _score;
    }

    function setMaxGenerationTime(uint256 _time) external onlyOwner {
        maxGenerationTime = _time;
    }

    function setMaxStyleScore(uint256 _score) external onlyOwner {
        maxStyleScore = _score;
    }

    function setMaxPurposeScore(uint256 _score) external onlyOwner {
        maxPurposeScore = _score;
    }

    function setMaxModeScore(uint256 _score) external onlyOwner {
        maxModeScore = _score;
    }
}
