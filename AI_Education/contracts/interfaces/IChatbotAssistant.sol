// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IChatbotAssistant {
    // Chat management
    function createChatThread(uint256 _courseId) external;
    function sendMessage(uint256 _threadId, string memory _content) external;

    // Topic management
    function learnTopic(uint256 _threadId, string memory _topic) external;

    // View functions
    function getChatThread(uint256 _threadId) external view returns (uint256, address, uint256, uint256, bool);
    function getMessages(uint256 _threadId) external view returns (uint256[] memory, uint256[] memory, string[] memory, bool[] memory, uint256[] memory);
    function getKnownTopics(uint256 _threadId) external view returns (string[] memory);
}
