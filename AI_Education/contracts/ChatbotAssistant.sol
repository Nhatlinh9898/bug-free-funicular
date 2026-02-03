// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IChatbotAssistant.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract ChatbotAssistant is IChatbotAssistant, Ownable {
    using SafeMath for uint256;

    // Structs
    struct ChatThread {
        uint256 threadId;
        address user;
        uint256 courseId;
        uint256 lastMessageTime;
        bool isActive;
    }

    struct Message {
        uint256 messageId;
        uint256 threadId;
        string content;
        bool isFromUser;
        uint256 timestamp;
    }

    // State variables
    mapping(uint256 => ChatThread) public threads;
    mapping(uint256 => Message[]) public messages;
    mapping(uint256 => mapping(string => bool)) public knownTopics;
    uint256 public threadCount;
    uint256 public messageCount;
    uint256 public maxMessageLength;

    // Events
    event ThreadCreated(uint256 indexed threadId, address indexed user, uint256 courseId);
    event MessageSent(uint256 indexed threadId, uint256 indexed messageId, bool isFromUser);
    event TopicLearned(uint256 indexed threadId, string topic);

    // Constructor
    constructor(uint256 _maxMessageLength) {
        maxMessageLength = _maxMessageLength;
    }

    // Chat management
    function createChatThread(uint256 _courseId) external override {
        threadCount++;
        threads[threadCount] = ChatThread(
            threadCount,
            msg.sender,
            _courseId,
            block.timestamp,
            true
        );

        emit ThreadCreated(threadCount, msg.sender, _courseId);
    }

    function sendMessage(
        uint256 _threadId,
        string memory _content
    ) external override {
        require(threads[_threadId].isActive, "Thread is not active");
        require(bytes(_content).length <= maxMessageLength, "Message too long");
        
        messageCount++;
        messages[_threadId].push(Message(
            messageCount,
            _threadId,
            _content,
            true,
            block.timestamp
        ));

        threads[_threadId].lastMessageTime = block.timestamp;
        emit MessageSent(_threadId, messageCount, true);
    }

    // Topic management
    function learnTopic(
        uint256 _threadId,
        string memory _topic
    ) external override onlyOwner {
        require(threads[_threadId].isActive, "Thread is not active");
        require(!knownTopics[_threadId][_topic], "Topic already known");
        
        knownTopics[_threadId][_topic] = true;
        emit TopicLearned(_threadId, _topic);
    }

    // View functions
    function getChatThread(uint256 _threadId) external view override returns (ChatThread memory) {
        return threads[_threadId];
    }

    function getMessages(uint256 _threadId) external view override returns (Message[] memory) {
        return messages[_threadId];
    }

    function getKnownTopics(uint256 _threadId) external view override returns (string[] memory) {
        uint256 count = 0;
        for (uint256 i = 0; i < messages[_threadId].length; i++) {
            if (knownTopics[_threadId][messages[_threadId][i].content]) {
                count++;
            }
        }

        string[] memory topics = new string[](count);
        uint256 index = 0;
        for (uint256 i = 0; i < messages[_threadId].length; i++) {
            if (knownTopics[_threadId][messages[_threadId][i].content]) {
                topics[index] = messages[_threadId][i].content;
                index++;
            }
        }

        return topics;
    }

    // Owner functions
    function setMaxMessageLength(uint256 _length) external onlyOwner {
        maxMessageLength = _length;
    }

    function deactivateThread(uint256 _threadId) external onlyOwner {
        require(threads[_threadId].isActive, "Thread is already deactivated");
        threads[_threadId].isActive = false;
    }
}
