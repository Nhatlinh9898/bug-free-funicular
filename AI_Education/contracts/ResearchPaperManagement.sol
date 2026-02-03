// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IResearchPaperManagement.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract ResearchPaperManagement is IResearchPaperManagement, Ownable {
    using SafeMath for uint256;

    // Structs
    struct ResearchPaper {
        uint256 paperId;
        string title;
        string abstract;
        string contentURI;
        uint256[] keywords;
        uint256 citations;
        uint256 views;
        bool isPublished;
    }

    struct Review {
        uint256 reviewId;
        uint256 paperId;
        address reviewer;
        uint256 score;
        string comments;
        bool isApproved;
    }

    // State variables
    mapping(uint256 => ResearchPaper) public papers;
    mapping(uint256 => Review[]) public reviews;
    mapping(address => uint256[]) public authorPapers;
    uint256 public paperCount;
    uint256 public reviewCount;
    uint256 public minScore;
    uint256 public maxKeywords;

    // Events
    event PaperSubmitted(uint256 indexed paperId, string title);
    event PaperReviewed(uint256 indexed paperId, uint256 indexed reviewId);
    event PaperPublished(uint256 indexed paperId);

    // Constructor
    constructor(uint256 _minScore, uint256 _maxKeywords) {
        minScore = _minScore;
        maxKeywords = _maxKeywords;
    }

    // Paper management
    function submitPaper(
        string memory _title,
        string memory _abstract,
        string memory _contentURI,
        uint256[] memory _keywords
    ) external override {
        require(_keywords.length <= maxKeywords, "Too many keywords");
        
        paperCount++;
        papers[paperCount] = ResearchPaper(
            paperCount,
            _title,
            _abstract,
            _contentURI,
            _keywords,
            0,
            0,
            false
        );

        authorPapers[msg.sender].push(paperCount);
        emit PaperSubmitted(paperCount, _title);
    }

    function reviewPaper(
        uint256 _paperId,
        uint256 _score,
        string memory _comments,
        bool _approved
    ) external override onlyOwner {
        require(papers[_paperId].isPublished == false, "Paper already published");
        require(_score >= minScore, "Score too low");
        
        reviewCount++;
        reviews[_paperId].push(Review(
            reviewCount,
            _paperId,
            msg.sender,
            _score,
            _comments,
            _approved
        ));

        emit PaperReviewed(_paperId, reviewCount);
    }

    function publishPaper(uint256 _paperId) external override onlyOwner {
        require(papers[_paperId].isPublished == false, "Paper already published");
        require(reviews[_paperId].length > 0, "Paper not reviewed");
        
        papers[_paperId].isPublished = true;
        emit PaperPublished(_paperId);
    }

    // View functions
    function getPaper(uint256 _paperId) external view override returns (ResearchPaper memory) {
        return papers[_paperId];
    }

    function getReviews(uint256 _paperId) external view override returns (Review[] memory) {
        return reviews[_paperId];
    }

    function getAuthorPapers(address _author) external view override returns (uint256[] memory) {
        return authorPapers[_author];
    }

    // Owner functions
    function setMinScore(uint256 _score) external onlyOwner {
        minScore = _score;
    }

    function setMaxKeywords(uint256 _count) external onlyOwner {
        maxKeywords = _count;
    }
}
