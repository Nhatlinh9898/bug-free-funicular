// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IKnowledgeBase {
    // Article management
    function createArticle(string memory _title, string memory _contentURI, uint256 _topicId) external;
    function likeArticle(uint256 _articleId) external;

    // Topic management
    function createTopic(string memory _name, string memory _description) external;

    // View functions
    function getArticle(uint256 _articleId) external view returns (uint256, string memory, string memory, uint256, uint256, uint256, bool);
    function getTopic(uint256 _topicId) external view returns (uint256, string memory, string memory, uint256, bool);
    function getArticlesByTopic(uint256 _topicId) external view returns (uint256[] memory);
    function getPopularArticles(uint256 _count) external view returns (uint256[] memory);
}
