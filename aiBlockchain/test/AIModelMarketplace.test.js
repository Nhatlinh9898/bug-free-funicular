const { expect } = require("chai");
const { ethers } = require("hardhat");

describe("AIModelMarketplace", function () {
  let marketplace;
  let owner, addr1, addr2;
  const modelName = "Test AI Model";
  const modelDescription = "A test AI model for demonstration";
  const modelHash = "QmXoypizjW3WknFiJnKLwHCnL72vedxjQkDDP1mXWo6uco";
  const modelPrice = ethers.utils.parseEther("0.1");

  beforeEach(async function () {
    [owner, addr1, addr2] = await ethers.getSigners();
    
    const AIModelMarketplace = await ethers.getContractFactory("AIModelMarketplace");
    marketplace = await AIModelMarketplace.deploy();
    await marketplace.deployed();
  });

  describe("Listing Models", function () {
    it("Should allow users to list AI models", async function () {
      await marketplace.connect(addr1).listModel(
        modelName,
        modelDescription,
        modelHash,
        modelPrice
      );

      const model = await marketplace.models(1);
      expect(model.name).to.equal(modelName);
      expect(model.price).to.equal(modelPrice);
      expect(model.owner).to.equal(addr1.address);
      expect(model.isAvailable).to.be.true;
    });

    it("Should emit ModelListed event when a model is listed", async function () {
      await expect(
        marketplace.connect(addr1).listModel(
          modelName,
          modelDescription,
          modelHash,
          modelPrice
        )
      ).to.emit(marketplace, 'ModelListed')
        .withArgs(1, modelName, modelPrice, addr1.address);
    });
  });

  describe("Purchasing Models", function () {
    beforeEach(async function () {
      // List a model first
      await marketplace.connect(addr1).listModel(
        modelName,
        modelDescription,
        modelHash,
        modelPrice
      );
    });

    it("Should allow users to purchase available models", async function () {
      const initialBalance = await addr1.getBalance();
      
      // Purchase the model
      await expect(
        marketplace.connect(addr2).purchaseModel(1, { value: modelPrice })
      ).to.emit(marketplace, 'ModelPurchased')
        .withArgs(1, addr2.address, modelPrice);

      // Check model ownership transfer
      const model = await marketplace.models(1);
      expect(model.owner).to.equal(addr2.address);
      expect(model.isAvailable).to.be.false;

      // Check payment transfer (approximate due to gas costs)
      const finalBalance = await addr1.getBalance();
      expect(finalBalance).to.be.closeTo(
        initialBalance.add(modelPrice),
        ethers.utils.parseEther("0.001") // Allow for some gas cost variance
      );
    });

    it("Should prevent purchasing own models", async function () {
      await expect(
        marketplace.connect(addr1).purchaseModel(1, { value: modelPrice })
      ).to.be.revertedWith("Cannot purchase your own model");
    });

    it("Should prevent insufficient payment", async function () {
      const insufficientPrice = ethers.utils.parseEther("0.05");
      await expect(
        marketplace.connect(addr2).purchaseModel(1, { value: insufficientPrice })
      ).to.be.revertedWith("Insufficient payment");
    });
  });

  describe("Querying Models", function () {
    it("Should return all available models", async function () {
      // List multiple models
      await marketplace.connect(addr1).listModel(
        "Model 1",
        "First model",
        modelHash,
        modelPrice
      );
      await marketplace.connect(addr2).listModel(
        "Model 2",
        "Second model",
        modelHash,
        modelPrice.mul(2)
      );

      const models = await marketplace.getModels();
      expect(models.length).to.equal(2);
      expect(models[0].name).to.equal("Model 1");
      expect(models[1].name).to.equal("Model 2");
    });

    it("Should return models owned by a specific user", async function () {
      // List models from different users
      await marketplace.connect(addr1).listModel(
        "Model 1",
        "First model",
        modelHash,
        modelPrice
      );
      await marketplace.connect(addr2).listModel(
        "Model 2",
        "Second model",
        modelHash,
        modelPrice
      );

      const userModels = await marketplace.getUserModels(addr1.address);
      expect(userModels.length).to.equal(1);
      expect(userModels[0].name).to.equal("Model 1");
    });
  });
});
