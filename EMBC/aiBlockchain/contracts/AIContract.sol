// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "@openzeppelin/contracts/access/Ownable.sol";
import "@openzeppelin/contracts/security/ReentrancyGuard.sol";

contract AIContract is Ownable, ReentrancyGuard {
    struct AIService {
        string serviceId;
        address provider;
        string metadataURI;
        uint256 price;
        bool isActive;
    }

    struct Transaction {
        address user;
        string serviceId;
        uint256 amount;
        uint256 timestamp;
        bool isCompleted;
    }

    mapping(string => AIService) public services;
    mapping(bytes32 => Transaction) public transactions;
    
    event ServiceRegistered(string indexed serviceId, address indexed provider, string metadataURI, uint256 price);
    event ServiceUpdated(string indexed serviceId, uint256 newPrice, bool isActive);
    event TransactionInitiated(bytes32 indexed txId, address indexed user, string serviceId, uint256 amount);
    event TransactionCompleted(bytes32 indexed txId, bool success);

    function registerService(
        string memory serviceId,
        string memory metadataURI,
        uint256 price
    ) external {
        require(bytes(serviceId).length > 0, "Service ID cannot be empty");
        require(services[serviceId].provider == address(0), "Service already exists");
        
        services[serviceId] = AIService({
            serviceId: serviceId,
            provider: msg.sender,
            metadataURI: metadataURI,
            price: price,
            isActive: true
        });
        
        emit ServiceRegistered(serviceId, msg.sender, metadataURI, price);
    }

    function updateService(
        string memory serviceId,
        uint256 newPrice,
        bool isActive
    ) external {
        AIService storage service = services[serviceId];
        require(service.provider == msg.sender, "Only service provider can update");
        
        service.price = newPrice;
        service.isActive = isActive;
        
        emit ServiceUpdated(serviceId, newPrice, isActive);
    }

    function initiateTransaction(
        string memory serviceId
    ) external payable nonReentrant returns (bytes32) {
        AIService memory service = services[serviceId];
        require(service.isActive, "Service is not active");
        require(msg.value >= service.price, "Insufficient payment");
        
        bytes32 txId = keccak256(abi.encodePacked(block.timestamp, msg.sender, serviceId));
        
        transactions[txId] = Transaction({
            user: msg.sender,
            serviceId: serviceId,
            amount: msg.value,
            timestamp: block.timestamp,
            isCompleted: false
        });
        
        emit TransactionInitiated(txId, msg.sender, serviceId, msg.value);
        return txId;
    }

    function completeTransaction(
        bytes32 txId,
        bool success
    ) external onlyOwner {
        Transaction storage transaction = transactions[txId];
        require(!transaction.isCompleted, "Transaction already completed");
        
        transaction.isCompleted = true;
        
        if (!success) {
            // Refund the user if the transaction failed
            (bool sent, ) = transaction.user.call{value: transaction.amount}("");
            require(sent, "Failed to send refund");
        }
        
        emit TransactionCompleted(txId, success);
    }
    
    function withdrawFunds() external onlyOwner {
        uint256 balance = address(this).balance;
        require(balance > 0, "No funds to withdraw");
        
        (bool sent, ) = owner().call{value: balance}("");
        require(sent, "Failed to withdraw funds");
    }
}
