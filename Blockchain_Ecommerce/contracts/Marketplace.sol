pragma solidity ^0.8.0;

contract Marketplace {
    struct Product {
        uint id;
        string name;
        string description;
        uint price;
        address payable seller;
        bool sold;
    }

    struct Purchase {
        uint productId;
        address buyer;
        uint timestamp;
    }

    mapping(uint => Product) public products;
    mapping(uint => Purchase) public purchases;
    uint public productCount;
    uint public purchaseCount;

    event ProductCreated(
        uint id,
        string name,
        uint price,
        address seller
    );

    event ProductSold(
        uint id,
        address seller,
        address buyer
    );

    // Create a new product
    function createProduct(string memory _name, string memory _description, uint _price) public {
        require(_price > 0, "Price must be greater than 0");
        
        productCount++;
        products[productCount] = Product(
            productCount,
            _name,
            _description,
            _price,
            payable(msg.sender),
            false
        );
        
        emit ProductCreated(productCount, _name, _price, msg.sender);
    }

    // Purchase a product
    function purchaseProduct(uint _productId) public payable {
        Product storage product = products[_productId];
        require(product.id > 0 && product.id <= productCount, "Product does not exist");
        require(msg.value >= product.price, "Insufficient payment");
        require(!product.sold, "Product already sold");
        
        product.sold = true;
        product.seller.transfer(product.price);
        
        purchaseCount++;
        purchases[purchaseCount] = Purchase(
            _productId,
            msg.sender,
            block.timestamp
        );
        
        emit ProductSold(_productId, product.seller, msg.sender);
        
        // Return any excess payment
        if (msg.value > product.price) {
            payable(msg.sender).transfer(msg.value - product.price);
        }
    }

    // Get all products
    function getAllProducts() public view returns (Product[] memory) {
        Product[] memory _products = new Product[](productCount);
        uint counter = 0;
        
        for (uint i = 1; i <= productCount; i++) {
            if (products[i].id > 0 && !products[i].sold) {
                _products[counter] = products[i];
                counter++;
            }
        }
        
        return _products;
    }

    // Get user's purchases
    function getUserPurchases(address _user) public view returns (Purchase[] memory) {
        Purchase[] memory _purchases = new Purchase[](purchaseCount);
        uint counter = 0;
        
        for (uint i = 1; i <= purchaseCount; i++) {
            if (purchases[i].buyer == _user) {
                _purchases[counter] = purchases[i];
                counter++;
            }
        }
        
        return _purchases;
    }
}
