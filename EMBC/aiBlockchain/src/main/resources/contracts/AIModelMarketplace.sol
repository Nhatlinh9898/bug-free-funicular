// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "@openzeppelin/contracts/access/Ownable.sol";
import "./ModelContract.sol";

/**
 * @title AIModelMarketplace
 * @dev A marketplace for AI models where users can deploy and discover AI models
 */
contract AIModelMarketplace is Ownable {
    // Model information
    struct Model {
        address contractAddress;
        string name;
        string modelHash;
        string metadataHash;
        uint256 price;
        address owner;
        bool isAvailable;
        bool exists;
    }
    
    // Mapping from model ID to Model
    mapping(uint256 => Model) public models;
    
    // Mapping from model contract address to model ID
    mapping(address => uint256) public modelIds;
    
    // Counter for model IDs
    uint256 public modelCounter;
    
    // Events
    event ModelDeployed(
        uint256 indexed modelId,
        address indexed contractAddress,
        string name,
        string modelHash,
        string metadataHash,
        uint256 price,
        address owner
    );
    
    event ModelPurchased(
        uint256 indexed modelId,
        address indexed buyer,
        uint256 amount
    );
    
    /**
     * @dev Deploys a new ModelContract
     * @param name Name of the AI model
     * @param modelHash IPFS hash of the model file
     * @param metadataHash IPFS hash of the model's metadata
     * @param price Initial price in wei
     * @return The address of the deployed contract
     */
    function deployModelContract(
        string memory name,
        string memory modelHash,
        string memory metadataHash,
        uint256 price
    ) external returns (address) {
        require(bytes(name).length > 0, "Name cannot be empty");
        require(bytes(modelHash).length > 0, "Model hash cannot be empty");
        
        // Deploy new ModelContract
        ModelContract modelContract = new ModelContract(
            name,
            modelHash,
            metadataHash,
            price,
            msg.sender
        );
        
        // Get the contract address
        address contractAddress = address(modelContract);
        
        // Increment model counter
        modelCounter++;
        
        // Store model information
        models[modelCounter] = Model({
            contractAddress: contractAddress,
            name: name,
            modelHash: modelHash,
            metadataHash: metadataHash,
            price: price,
            owner: msg.sender,
            isAvailable: true,
            exists: true
        });
        
        // Map contract address to model ID
        modelIds[contractAddress] = modelCounter;
        
        // Emit event
        emit ModelDeployed(
            modelCounter,
            contractAddress,
            name,
            modelHash,
            metadataHash,
            price,
            msg.sender
        );
        
        return contractAddress;
    }
    
    /**
     * @dev Purchases a model
     * @param modelId ID of the model to purchase
     */
    function purchaseModel(uint256 modelId) external payable {
        require(models[modelId].exists, "Model does not exist");
        require(models[modelId].isAvailable, "Model is not available");
        require(msg.value >= models[modelId].price, "Insufficient payment");
        require(msg.sender != models[modelId].owner, "Cannot purchase your own model");
        
        // Get the model contract
        ModelContract modelContract = ModelContract(models[modelId].contractAddress);
        
        // Purchase the model
        (bool success, ) = address(modelContract).call{value: msg.value}(
            abi.encodeWithSignature("purchase()")
        );
        require(success, "Purchase failed");
        
        // Emit event
        emit ModelPurchased(modelId, msg.sender, msg.value);
    }
    
    /**
     * @dev Updates the price of a model
     * @param modelId ID of the model
     * @param newPrice New price in wei
     */
    function updateModelPrice(uint256 modelId, uint256 newPrice) external {
        require(models[modelId].exists, "Model does not exist");
        require(models[modelId].owner == msg.sender, "Not the model owner");
        require(newPrice > 0, "Price must be greater than zero");
        
        // Update the price
        models[modelId].price = newPrice;
        
        // Update the price in the model contract
        ModelContract modelContract = ModelContract(models[modelId].contractAddress);
        modelContract.setPrice(newPrice);
    }
    
    /**
     * @dev Sets the availability of a model
     * @param modelId ID of the model
     * @param available Whether the model is available for purchase
     */
    function setModelAvailability(uint256 modelId, bool available) external {
        require(models[modelId].exists, "Model does not exist");
        require(models[modelId].owner == msg.sender, "Not the model owner");
        
        // Update availability
        models[modelId].isAvailable = available;
        
        // Update availability in the model contract
        ModelContract modelContract = ModelContract(models[modelId].contractAddress);
        modelContract.setAvailability(available);
    }
    
    /**
     * @dev Withdraws funds from a model contract
     * @param modelId ID of the model
     */
    function withdrawModelFunds(uint256 modelId) external {
        require(models[modelId].exists, "Model does not exist");
        require(models[modelId].owner == msg.sender, "Not the model owner");
        
        // Withdraw funds from the model contract
        ModelContract modelContract = ModelContract(models[modelId].contractAddress);
        modelContract.withdraw();
    }
    
    /**
     * @dev Gets the total number of models
     * @return The total number of models
     */
    function getModelCount() external view returns (uint256) {
        return modelCounter;
    }
    
    /**
     * @dev Gets model information by ID
     * @param modelId ID of the model
     * @return Model information
     */
    function getModel(uint256 modelId) external view returns (
        address contractAddress,
        string memory name,
        string memory modelHash,
        string memory metadataHash,
        uint256 price,
        address owner,
        bool isAvailable
    ) {
        require(models[modelId].exists, "Model does not exist");
        
        Model storage model = models[modelId];
        return (
            model.contractAddress,
            model.name,
            model.modelHash,
            model.metadataHash,
            model.price,
            model.owner,
            model.isAvailable
        );
    }
    
    /**
     * @dev Gets the model ID for a given contract address
     * @param contractAddress Address of the model contract
     * @return The model ID
     */
    function getModelId(address contractAddress) external view returns (uint256) {
        uint256 modelId = modelIds[contractAddress];
        require(modelId != 0, "No model found for contract address");
        return modelId;
    }
    
    // Fallback function to receive Ether
    receive() external payable {}
    
    // Fallback function to receive Ether
    fallback() external payable {}
}
