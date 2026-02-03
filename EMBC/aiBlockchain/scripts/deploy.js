const hre = require("hardhat");
const fs = require("fs");
const path = require("path");

async function main() {
  console.log("🚀 Starting deployment process...");
  
  // Deploy AIFungibleToken
  console.log("\n🔨 Deploying AIFungibleToken...");
  const AIFungibleToken = await hre.ethers.getContractFactory("AIFungibleToken");
  const aiFungibleToken = await AIFungibleToken.deploy("AI Service Token", "AIST");
  await aiFungibleToken.deployed();
  console.log(`✅ AIFungibleToken deployed to: ${aiFungibleToken.address}`);

  // Deploy AIAttachment
  console.log("\n🔨 Deploying AIAttachment...");
  const AIAttachment = await hre.ethers.getContractFactory("AIAttachment");
  const aiAttachment = await AIAttachment.deploy();
  await aiAttachment.deployed();
  console.log(`✅ AIAttachment deployed to: ${aiAttachment.address}`);

  // Deploy AIContract
  console.log("\n🔨 Deploying AIContract...");
  const AIContract = await hre.ethers.getContractFactory("AIContract");
  const aiContract = await AIContract.deploy();
  await aiContract.deployed();
  console.log(`✅ AIContract deployed to: ${aiContract.address}`);

  // Deploy AIOracle
  console.log("\n🔨 Deploying AIOracle...");
  const AIOracle = await hre.ethers.getContractFactory("AIOracle");
  const aiOracle = await AIOracle.deploy();
  await aiOracle.deployed();
  console.log(`✅ AIOracle deployed to: ${aiOracle.address}`);

  // Deploy AIMarketplace
  console.log("\n🔨 Deploying AIMarketplace...");
  const AIMarketplace = await hre.ethers.getContractFactory("AIMarketplace");
  const aiMarketplace = await AIMarketplace.deploy();
  await aiMarketplace.deployed();
  console.log(`✅ AIMarketplace deployed to: ${aiMarketplace.address}`);

  // Save contract addresses to a JSON file
  const contracts = {
    AIFungibleToken: aiFungibleToken.address,
    AIAttachment: aiAttachment.address,
    AIContract: aiContract.address,
    AIOracle: aiOracle.address,
    AIMarketplace: aiMarketplace.address,
  };

  const buildPath = path.resolve(__dirname, '../build');
  if (!fs.existsSync(buildPath)) {
    fs.mkdirSync(buildPath, { recursive: true });
  }

  fs.writeFileSync(
    path.resolve(buildPath, 'deployed-contracts.json'),
    JSON.stringify(contracts, null, 2)
  );

  console.log("\n✨ Deployment completed successfully!");
  console.log(`\n📋 Contract Addresses:\n  ${JSON.stringify(contracts, null, 2)}`);

  return contracts;
}

// We recommend this pattern to be able to use async/await everywhere
// and properly handle errors.
main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });
