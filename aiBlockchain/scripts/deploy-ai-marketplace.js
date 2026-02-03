const hre = require("hardhat");

async function main() {
  console.log("Deploying AI Model Marketplace...");

  // Deploy the contract
  const AIModelMarketplace = await hre.ethers.getContractFactory("AIModelMarketplace");
  const marketplace = await AIModelMarketplace.deploy();
  
  await marketplace.deployed();
  
  console.log(`AIModelMarketplace deployed to: ${marketplace.address}`);
  
  return marketplace.address;
}

// We recommend this pattern to be able to use async/await everywhere
// and properly handle errors.
main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });
