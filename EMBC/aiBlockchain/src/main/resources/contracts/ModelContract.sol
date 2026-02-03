// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "@openzeppelin/contracts/access/Ownable.sol";
import "@openzeppelin/contracts/security/ReentrancyGuard.sol";

/**
 * @title ModelContract
 * @dev This contract represents an AI model on the blockchain.
 * It handles ownership, pricing, and purchasing of AI models.
 */
contract ModelContract is Ownable, ReentrancyGuard {
    // Model information
    string public name;
    string public modelHash;
    string public metadataHash;
    uint256 public price;
    bool public isAvailable;
    
    // Events
    event ModelPurchased(address indexed buyer, uint256 amount);
    event PriceUpdated(uint256 newPrice);
    event AvailabilityChanged(bool isAvailable);
    
    /**
     * @dev Constructor that initializes the model contract
     * @param _name Name of the AI model
     * @param _modelHash IPFS hash of the model file
     * @param _metadataHash IPFS hash of the model's metadata
     * @param _price Initial price in wei
     * @param _owner Address of the model owner
     */
    constructor(
        string memory _name,
        string memory _modelHash,
        string memory _metadataHash,
        uint256 _price,
        address _owner
    ) {
        require(bytes(_name).length > 0, "Name cannot be empty");
        require(bytes(_modelHash).length > 0, "Model hash cannot be empty");
        require(_owner != address(0), "Invalid owner address");
        
        name = _name;
        modelHash = _modelHash;
        metadataHash = _metadataHash;
        price = _price;
        isAvailable = true;
        
        // Transfer ownership to the specified owner
        _transferOwnership(_owner);
    }
    
    /**
     * @dev Allows users to purchase the model
     */
    function purchase() external payable nonReentrant {
        require(isAvailable, "Model is not available for purchase");
        require(msg.value >= price, "Insufficient payment");
        require(msg.sender != owner(), "Owner cannot purchase their own model");
        
        // Emit purchase event
        emit ModelPurchased(msg.sender, msg.value);
    }
    
    /**
     * @dev Updates the price of the model
     * @param newPrice New price in wei
     */
    function setPrice(uint256 newPrice) external onlyOwner {
        require(newPrice > 0, "Price must be greater than zero");
        price = newPrice;
        emit PriceUpdated(newPrice);
    }
    
    /**
     * @dev Sets the availability of the model
     * @param available Whether the model is available for purchase
     */
    function setAvailability(bool available) external onlyOwner {
        isAvailable = available;
        emit AvailabilityChanged(available);
    }
    
    /**
     * @dev Withdraws the contract's balance to the owner's address
     */
    function withdraw() external onlyOwner nonReentrant {
        uint256 balance = address(this).balance;
        require(balance > 0, "No balance to withdraw");
        
        (bool success, ) = payable(owner()).call{value: balance}("");
        require(success, "Withdrawal failed");
    }
    
    /**
     * @dev Returns the contract's current balance
     * @return The balance in wei
     */
    function getBalance() external view returns (uint256) {
        return address(this).balance;
    }
    
    /**
     * @dev Returns the model's information
     * @return The name, model hash, metadata hash, price, and availability
     */
    function getModelInfo() external view returns (
        string memory,
        string memory,
        string memory,
        uint256,
        bool
    ) {
        return (name, modelHash, metadataHash, price, isAvailable);
    }
    
    // Fallback function to receive Ether
    receive() external payable {}
    
    // Fallback function to receive Ether
    fallback() external payable {}
}
