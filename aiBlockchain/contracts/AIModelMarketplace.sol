// SPDX-License-Identifier: MIT
pragma solidity ^0.8.17;

import "@openzeppelin/contracts/access/Ownable.sol";
import "@openzeppelin/contracts/security/ReentrancyGuard.sol";

contract AIModelMarketplace is Ownable, ReentrancyGuard {
    struct AIModel {
        uint256 id;
        string name;
        string description;
        string modelHash; // IPFS hash for the model
        uint256 price;
        address payable owner;
        bool isAvailable;
    }

    uint256 public modelCount = 0;
    mapping(uint256 => AIModel) public models;
    mapping(address => uint256[]) public userModels;

    event ModelListed(
        uint256 id,
        string name,
        uint256 price,
        address owner
    );
    
    event ModelPurchased(
        uint256 id,
        address buyer,
        uint256 price
    );

    function listModel(
        string memory _name,
        string memory _description,
        string memory _modelHash,
        uint256 _price
    ) external {
        require(bytes(_name).length > 0, "Name cannot be empty");
        require(bytes(_modelHash).length > 0, "Model hash cannot be empty");
        require(_price > 0, "Price must be greater than 0");

        modelCount++;
        models[modelCount] = AIModel(
            modelCount,
            _name,
            _description,
            _modelHash,
            _price,
            payable(msg.sender),
            true
        );
        
        userModels[msg.sender].push(modelCount);
        
        emit ModelListed(modelCount, _name, _price, msg.sender);
    }

    function purchaseModel(uint256 _id) external payable nonReentrant {
        require(_id > 0 && _id <= modelCount, "Invalid model ID");
        AIModel storage model = models[_id];
        
        require(model.isAvailable, "Model not available");
        require(msg.value >= model.price, "Insufficient payment");
        require(msg.sender != model.owner, "Cannot purchase your own model");

        // Transfer payment to the model owner (minus platform fee if any)
        (bool success, ) = model.owner.call{value: msg.value}("");
        require(success, "Transfer failed");

        // Transfer ownership
        model.owner = payable(msg.sender);
        model.isAvailable = false;
        
        emit ModelPurchased(_id, msg.sender, msg.value);
    }

    function getModels() external view returns (AIModel[] memory) {
        AIModel[] memory availableModels = new AIModel[](modelCount);
        uint256 counter = 0;
        
        for (uint256 i = 1; i <= modelCount; i++) {
            if (models[i].isAvailable) {
                availableModels[counter] = models[i];
                counter++;
            }
        }
        
        // Resize array to remove empty slots
        AIModel[] memory result = new AIModel[](counter);
        for (uint256 i = 0; i < counter; i++) {
            result[i] = availableModels[i];
        }
        
        return result;
    }

    function getUserModels(address _user) external view returns (AIModel[] memory) {
        uint256[] storage userModelIds = userModels[_user];
        AIModel[] memory result = new AIModel[](userModelIds.length);
        
        for (uint256 i = 0; i < userModelIds.length; i++) {
            result[i] = models[userModelIds[i]];
        }
        
        return result;
    }
}
