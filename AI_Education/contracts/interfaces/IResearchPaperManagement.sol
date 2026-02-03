// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IResearchPaperManagement {
    // Paper management
    function submitPaper(string memory _title, string memory _abstract, string memory _contentURI, uint256[] memory _keywords) external;
    function reviewPaper(uint256 _paperId, uint256 _score, string memory _comments, bool _approved) external;
    function publishPaper(uint256 _paperId) external;

    // View functions
    function getPaper(uint256 _paperId) external view returns (uint256, string memory, string memory, string memory, uint256[] memory, uint256, uint256, bool);
    function getReviews(uint256 _paperId) external view returns (uint256[] memory, uint256[] memory, address[] memory, uint256[] memory, string[] memory, bool[] memory);
    function getAuthorPapers(address _author) external view returns (uint256[] memory);
}
