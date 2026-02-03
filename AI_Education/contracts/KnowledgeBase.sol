// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IKnowledgeBase.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract KnowledgeBase is IKnowledgeBase, Ownable {
    using SafeMath for uint256;

    // Structs
    struct Article {
        uint256 articleId;
        string title;
        string contentURI;
        uint256 topicId;
        uint256 views;
        uint256 likes;
        bool isActive;
    }

    struct Topic {
        uint256 topicId;
        string name;
        string description;
        uint256 articlesCount;
        bool isActive;
    }

    // State variables
    mapping(uint256 => Article) public articles;
    mapping(uint256 => Topic) public topics;
    mapping(address => mapping(uint256 => bool)) public likes;
    mapping(uint256 => uint256[]) public topicArticles;
    uint256 public articleCount;
    uint256 public topicCount;
    uint256 public maxArticleLength;

    // Events
    event ArticleCreated(uint256 indexed articleId, string title, uint256 topicId);
    event ArticleLiked(uint256 indexed articleId, address indexed user);
    event TopicCreated(uint256 indexed topicId, string name);

    // Constructor
    constructor(uint256 _maxArticleLength) {
        maxArticleLength = _maxArticleLength;
    }

    // Article management
    function createArticle(
        string memory _title,
        string memory _contentURI,
        uint256 _topicId
    ) external override onlyOwner {
        require(bytes(_title).length <= maxArticleLength, "Title too long");
        require(topics[_topicId].isActive, "Topic does not exist");
        
        articleCount++;
        articles[articleCount] = Article(
            articleCount,
            _title,
            _contentURI,
            _topicId,
            0,
            0,
            true
        );

        topicArticles[_topicId].push(articleCount);
        topics[_topicId].articlesCount = topics[_topicId].articlesCount.add(1);
        emit ArticleCreated(articleCount, _title, _topicId);
    }

    function likeArticle(uint256 _articleId) external override {
        require(articles[_articleId].isActive, "Article is not active");
        require(!likes[msg.sender][_articleId], "Already liked");
        
        likes[msg.sender][_articleId] = true;
        articles[_articleId].likes = articles[_articleId].likes.add(1);
        emit ArticleLiked(_articleId, msg.sender);
    }

    // Topic management
    function createTopic(
        string memory _name,
        string memory _description
    ) external override onlyOwner {
        require(bytes(_name).length <= maxArticleLength, "Name too long");
        
        topicCount++;
        topics[topicCount] = Topic(
            topicCount,
            _name,
            _description,
            0,
            true
        );

        emit TopicCreated(topicCount, _name);
    }

    // View functions
    function getArticle(uint256 _articleId) external view override returns (Article memory) {
        return articles[_articleId];
    }

    function getTopic(uint256 _topicId) external view override returns (Topic memory) {
        return topics[_topicId];
    }

    function getArticlesByTopic(uint256 _topicId) external view override returns (uint256[] memory) {
        return topicArticles[_topicId];
    }

    function getPopularArticles(uint256 _count) external view override returns (uint256[] memory) {
        uint256[] memory popular = new uint256[](_count);
        uint256 counter = 0;

        for (uint256 i = 1; i <= articleCount; i++) {
            if (articles[i].isActive && counter < _count) {
                popular[counter] = i;
                counter++;
            }
        }

        return popular;
    }

    // Owner functions
    function setMaxArticleLength(uint256 _length) external onlyOwner {
        maxArticleLength = _length;
    }

    function deactivateArticle(uint256 _articleId) external onlyOwner {
        require(articles[_articleId].isActive, "Article is already deactivated");
        articles[_articleId].isActive = false;
    }

    function deactivateTopic(uint256 _topicId) external onlyOwner {
        require(topics[_topicId].isActive, "Topic is already deactivated");
        topics[_topicId].isActive = false;
    }
}
