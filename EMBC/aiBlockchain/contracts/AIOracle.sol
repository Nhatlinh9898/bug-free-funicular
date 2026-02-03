// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "@chainlink/contracts/src/v0.8/ChainlinkClient.sol";
import "@chainlink/contracts/src/v0.8/ConfirmedOwner.sol";

contract AIOracle is ChainlinkClient, ConfirmedOwner {
    using Chainlink for Chainlink.Request;
    
    uint256 private constant ORACLE_PAYMENT = (1 * LINK_DIVISIBILITY) / 10; // 0.1 LINK
    
    mapping(bytes32 => address) public requestIdToSender;
    mapping(bytes32 => string) public requestIdToPrompt;
    
    event AIRequest(
        bytes32 indexed requestId,
        address indexed requester,
        string prompt
    );
    
    event AIResponse(
        bytes32 indexed requestId,
        address indexed requester,
        string response
    );
    
    constructor() ConfirmedOwner(msg.sender) {
        setChainlinkToken(0x779877A7B0D9E8603169DdbD7836e478b4624789); // LINK token address on Sepolia
    }
    
    function requestAIResponse(
        address oracle,
        string memory jobId,
        string memory prompt
    ) external returns (bytes32 requestId) {
        Chainlink.Request memory req = buildChainlinkRequest(
            stringToBytes32(jobId),
            address(this),
            this.fulfill.selector
        );
        
        req.add("prompt", prompt);
        
        requestId = sendChainlinkRequestTo(oracle, req, ORACLE_PAYMENT);
        requestIdToSender[requestId] = msg.sender;
        requestIdToPrompt[requestId] = prompt;
        
        emit AIRequest(requestId, msg.sender, prompt);
        
        return requestId;
    }
    
    function fulfill(
        bytes32 _requestId,
        string memory _response
    ) public recordChainlinkFulfillment(_requestId) {
        address requester = requestIdToSender[_requestId];
        string memory prompt = requestIdToPrompt[_requestId];
        
        emit AIResponse(_requestId, requester, _response);
        
        // Clean up
        delete requestIdToSender[_requestId];
        delete requestIdToPrompt[_requestId];
    }
    
    function withdrawLink() external onlyOwner {
        LinkTokenInterface link = LinkTokenInterface(chainlinkTokenAddress());
        require(link.transfer(msg.sender, link.balanceOf(address(this))), "Unable to transfer");
    }
    
    function stringToBytes32(string memory source) private pure returns (bytes32 result) {
        bytes memory tempEmptyStringTest = bytes(source);
        if (tempEmptyStringTest.length == 0) {
            return 0x0;
        }
        
        assembly {
            result := mload(add(source, 32))
        }
    }
}
