// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract AIMarketplace {
    struct Product {
        uint id;
        string name;
        string description;
        uint price;
        address payable seller;
        bool sold;
        string aiModelHash; // IPFS hash of the AI model
        string datasetHash; // IPFS hash of the training dataset
        uint accuracy; // Model accuracy percentage (0-100)
        uint trainingTime; // Training time in seconds
    }

    struct Purchase {
        uint productId;
        address buyer;
        uint timestamp;
        bool isSubscribed; // For subscription-based AI services
        uint subscriptionEnd; // Timestamp when subscription ends
    }

    struct AIRating {
        address rater;
        uint8 rating; // 1-5 stars
        string review;
        uint timestamp;
    }


    mapping(uint => Product) public products;
    mapping(uint => Purchase) public purchases;
    mapping(uint => AIRating[]) public productRatings;
    mapping(address => uint[]) public sellerProducts;
    mapping(address => uint[]) public buyerPurchases;
    
    uint public productCount;
    uint public purchaseCount;

    event ProductCreated(
        uint indexed id,
        string name,
        uint price,
        address indexed seller,
        string aiModelHash,
        string datasetHash,
        uint accuracy,
        uint trainingTime
    );

    event ProductSold(
        uint indexed id,
        address indexed seller,
        address indexed buyer,
        uint price,
        bool isSubscribed,
        uint subscriptionEnd
    );

    event RatingAdded(
        uint indexed productId,
        address indexed rater,
        uint8 rating,
        string review
    );

    // Create a new AI model product
    function createProduct(
        string memory _name,
        string memory _description,
        uint _price,
        string memory _aiModelHash,
        string memory _datasetHash,
        uint _accuracy,
        uint _trainingTime
    ) public {
        require(_price > 0, "Price must be greater than 0");
        require(bytes(_aiModelHash).length > 0, "AI model hash is required");
        require(_accuracy <= 100, "Accuracy must be between 0 and 100");
        
        productCount++;
        products[productCount] = Product(
            productCount,
            _name,
            _description,
            _price,
            payable(msg.sender),
            false,
            _aiModelHash,
            _datasetHash,
            _accuracy,
            _trainingTime
        );
        
        sellerProducts[msg.sender].push(productCount);
        
        emit ProductCreated(
            productCount,
            _name,
            _price,
            msg.sender,
            _aiModelHash,
            _datasetHash,
            _accuracy,
            _trainingTime
        );
    }


    // Purchase an AI model (one-time or subscription)
    function purchaseProduct(
        uint _productId,
        bool _subscribe,
        uint _subscriptionMonths
    ) public payable {
        Product storage product = products[_productId];
        require(product.id > 0 && product.id <= productCount, "Product does not exist");
        require(!product.sold || _subscribe, "Product already sold");
        
        uint totalPrice = product.price;
        uint subscriptionEnd = 0;
        
        if (_subscribe) {
            require(_subscriptionMonths > 0, "Subscription months must be greater than 0");
            totalPrice = product.price * _subscriptionMonths;
            subscriptionEnd = block.timestamp + (_subscriptionMonths * 30 days);
        } else {
            product.sold = true;
        }
        
        require(msg.value >= totalPrice, "Insufficient payment");
        
        // Transfer payment to seller
        product.seller.transfer(totalPrice);
        
        purchaseCount++;
        purchases[purchaseCount] = Purchase(
            _productId,
            msg.sender,
            block.timestamp,
            _subscribe,
            subscriptionEnd
        );
        
        buyerPurchases[msg.sender].push(purchaseCount);
        
        emit ProductSold(
            _productId,
            product.seller,
            msg.sender,
            totalPrice,
            _subscribe,
            subscriptionEnd
        );
        
        // Return any excess payment
        if (msg.value > totalPrice) {
            payable(msg.sender).transfer(msg.value - totalPrice);
        }
    }

    // Add a rating and review for an AI model
    function rateProduct(
        uint _purchaseId,
        uint8 _rating,
        string memory _review
    ) public {
        require(_rating >= 1 && _rating <= 5, "Rating must be between 1 and 5");
        Purchase storage purchase = purchases[_purchaseId];
        require(purchase.buyer == msg.sender, "Only the buyer can rate this product");
        require(purchase.timestamp > 0, "Purchase does not exist");
        
        // Check if subscription is still active (if applicable)
        if (purchase.isSubscribed) {
            require(block.timestamp <= purchase.subscriptionEnd, "Subscription has expired");
        }
        
        // Check if user has already rated this product
        bool alreadyRated = false;
        for (uint i = 0; i < productRatings[purchase.productId].length; i++) {
            if (productRatings[purchase.productId][i].rater == msg.sender) {
                alreadyRated = true;
                break;
            }
        }
        
        require(!alreadyRated, "You have already rated this product");
        
        productRatings[purchase.productId].push(AIRating({
            rater: msg.sender,
            rating: _rating,
            review: _review,
            timestamp: block.timestamp
        }));
        
        emit RatingAdded(purchase.productId, msg.sender, _rating, _review);
    }

    // Get all available AI models
    function getAllProducts() public view returns (Product[] memory) {
        uint availableCount = 0;
        
        // First, count available products
        for (uint i = 1; i <= productCount; i++) {
            if (products[i].id > 0 && (!products[i].sold || products[i].price > 0)) {
                availableCount++;
            }
        }
        
        // Then, create and populate the array
        Product[] memory _products = new Product[](availableCount);
        uint counter = 0;
        
        for (uint i = 1; i <= productCount; i++) {
            if (products[i].id > 0 && (!products[i].sold || products[i].price > 0)) {
                _products[counter] = products[i];
                counter++;
            }
        }
        
        return _products;
    }

    // Get products by seller
    function getProductsBySeller(address _seller) public view returns (Product[] memory) {
        uint[] storage productIds = sellerProducts[_seller];
        Product[] memory _products = new Product[](productIds.length);
        
        for (uint i = 0; i < productIds.length; i++) {
            _products[i] = products[productIds[i]];
        }
        
        return _products;
    }

    // Get purchases by buyer
    function getPurchasesByBuyer(address _buyer) public view returns (Purchase[] memory) {
        uint[] storage purchaseIds = buyerPurchases[_buyer];
        Purchase[] memory _purchases = new Purchase[](purchaseIds.length);
        
        for (uint i = 0; i < purchaseIds.length; i++) {
            _purchases[i] = purchases[purchaseIds[i]];
        }
        
        return _purchases;
    }

    // Get ratings for a product
    function getProductRatings(uint _productId) public view returns (AIRating[] memory) {
        return productRatings[_productId];
    }

    // Calculate average rating for a product
    function getAverageRating(uint _productId) public view returns (uint) {
        AIRating[] memory ratings = productRatings[_productId];
        if (ratings.length == 0) return 0;
        
        uint total = 0;
        for (uint i = 0; i < ratings.length; i++) {
            total += ratings[i].rating;
        }
        
        return total / ratings.length;
    }
}
