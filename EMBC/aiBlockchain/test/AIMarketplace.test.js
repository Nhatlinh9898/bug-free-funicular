const { expect } = require('chai');
const { ethers } = require('hardhat');

describe('AIMarketplace', function () {
  let marketplace;
  let owner, seller, buyer;
  const productPrice = ethers.utils.parseEther('1.0');
  const subscriptionPrice = ethers.utils.parseEther('0.1');

  beforeEach(async function () {
    // Get signers
    [owner, seller, buyer] = await ethers.getSigners();

    // Deploy the contract
    const AIMarketplace = await ethers.getContractFactory('AIMarketplace');
    marketplace = await AIMarketplace.deploy();
    await marketplace.deployed();
  });

  describe('Product Management', function () {
    it('should allow creating a new AI model product', async function () {
      await expect(
        marketplace.connect(seller).createProduct(
          'Image Classifier',
          'CNN for image classification',
          productPrice,
          'QmXoypizjW3WknFiJnKLwHCnL72vedxjQkDDP1mXWo6uco', // IPFS hash
          'QmYwAPJzv5CZsnA625s3Xf2nemtYgPpHdWEz79ojWnPbdG', // Dataset hash
          95, // Accuracy
          3600 // Training time in seconds
        )
      ).to.emit(marketplace, 'ProductCreated');

      const products = await marketplace.getAllProducts();
      expect(products.length).to.equal(1);
      expect(products[0].name).to.equal('Image Classifier');
      expect(products[0].seller).to.equal(seller.address);
    });
  });

  describe('Purchasing', function () {
    let productId;

    beforeEach(async function () {
      // Create a product first
      await marketplace.connect(seller).createProduct(
        'Image Classifier',
        'CNN for image classification',
        productPrice,
        'QmXoypizjW3WknFiJnKLwHCnL72vedxjQkDDP1mXWo6uco',
        'QmYwAPJzv5CZsnA625s3Xf2nemtYgPpHdWEz79ojWnPbdG',
        95,
        3600
      );
      
      productId = 1; // First product gets ID 1
    });

    it('should allow purchasing a product', async function () {
      const initialSellerBalance = await seller.getBalance();
      
      await expect(
        marketplace.connect(buyer).purchaseProduct(
          productId,
          false, // Not a subscription
          0, // No subscription months
          { value: productPrice }
        )
      ).to.emit(marketplace, 'ProductSold');

      // Check product is marked as sold
      const product = await marketplace.products(productId);
      expect(product.sold).to.be.true;

      // Check seller received payment
      const newSellerBalance = await seller.getBalance();
      expect(newSellerBalance).to.be.gt(initialSellerBalance);
    });

    it('should allow subscription purchase', async function () {
      const subscriptionMonths = 3;
      const totalPrice = subscriptionPrice.mul(subscriptionMonths);
      
      await expect(
        marketplace.connect(buyer).purchaseProduct(
          productId,
          true, // Is subscription
          subscriptionMonths,
          { value: totalPrice }
        )
      ).to.emit(marketplace, 'ProductSold');

      // Check purchase record
      const purchases = await marketplace.getPurchasesByBuyer(buyer.address);
      expect(purchases.length).to.equal(1);
      expect(purchases[0].isSubscribed).to.be.true;
      expect(purchases[0].subscriptionEnd).to.be.gt(0);
    });
  });

  describe('Ratings and Reviews', function () {
    let productId;
    let purchaseId;

    beforeEach(async function () {
      // Create and purchase a product
      await marketplace.connect(seller).createProduct(
        'Image Classifier',
        'CNN for image classification',
        productPrice,
        'QmXoypizjW3WknFiJnKLwHCnL72vedxjQkDDP1mXWo6uco',
        'QmYwAPJzv5CZsnA625s3Xf2nemtYgPpHdWEz79ojWnPbdG',
        95,
        3600
      );
      
      productId = 1;
      
      // Purchase the product
      await marketplace.connect(buyer).purchaseProduct(
        productId,
        false,
        0,
        { value: productPrice }
      );
      
      purchaseId = 1;
    });

    it('should allow rating a purchased product', async function () {
      const rating = 5;
      const review = 'Great model, works perfectly!';
      
      await expect(
        marketplace.connect(buyer).rateProduct(
          purchaseId,
          rating,
          review
        )
      ).to.emit(marketplace, 'RatingAdded');

      // Check rating was added
      const ratings = await marketplace.getProductRatings(productId);
      expect(ratings.length).to.equal(1);
      expect(ratings[0].rating).to.equal(rating);
      expect(ratings[0].review).to.equal(review);
      
      // Check average rating
      const avgRating = await marketplace.getAverageRating(productId);
      expect(avgRating).to.equal(rating);
    });

    it('should prevent double rating', async function () {
      await marketplace.connect(buyer).rateProduct(
        purchaseId,
        5,
        'Great model!'
      );
      
      await expect(
        marketplace.connect(buyer).rateProduct(
          purchaseId,
          4,
          'Actually, it\'s just okay.'
        )
      ).to.be.revertedWith('You have already rated this product');
    });
  });

  describe('Edge Cases', function () {
    it('should prevent purchasing non-existent products', async function () {
      await expect(
        marketplace.connect(buyer).purchaseProduct(
          999, // Non-existent product ID
          false,
          0,
          { value: productPrice }
        )
      ).to.be.revertedWith('Product does not exist');
    });

    it('should prevent purchasing with insufficient funds', async function () {
      // Create a product
      await marketplace.connect(seller).createProduct(
        'Expensive Model',
        'Very expensive AI model',
        productPrice,
        'QmXoypizjW3WknFiJnKLwHCnL72vedxjQkDDP1mXWo6uco',
        'QmYwAPJzv5CZsnA625s3Xf2nemtYgPpHdWEz79ojWnPbdG',
        99,
        7200
      );
      
      await expect(
        marketplace.connect(buyer).purchaseProduct(
          1,
          false,
          0,
          { value: ethers.utils.parseEther('0.5') } // Less than product price
        )
      ).to.be.revertedWith('Insufficient payment');
    });
  });
});
