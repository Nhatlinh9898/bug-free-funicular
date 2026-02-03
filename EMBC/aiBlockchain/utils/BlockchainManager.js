const { ethers } = require("hardhat");
const fs = require("fs");
const path = require("path");

class BlockchainManager {
  constructor(network = "localhost") {
    this.network = network;
    this.provider = null;
    this.signer = null;
    this.contracts = {};
    this.contractABIs = {};
    this.contractAddresses = {};
  }

  /**
   * Khởi tạo kết nối với mạng blockchain
   */
  async initialize() {
    try {
      console.log(`🔄 Initializing BlockchainManager for ${this.network}...`);
      
      // Khởi tạo provider và signer
      this.provider = ethers.getDefaultProvider(this.network);
      this.signer = (await ethers.getSigners())[0];
      
      console.log(`✅ Connected to ${this.network} network`);
      console.log(`👤 Using account: ${await this.signer.getAddress()}`);
      
      // Tải địa chỉ contract đã triển khai
      await this.loadDeployedAddresses();
      
      return this;
    } catch (error) {
      console.error("❌ Failed to initialize BlockchainManager:", error);
      throw error;
    }
  }

  /**
   * Tải địa chỉ contract đã triển khai từ file
   */
  async loadDeployedAddresses() {
    const buildPath = path.resolve(__dirname, "../build/deployed-contracts.json");
    
    if (fs.existsSync(buildPath)) {
      const data = JSON.parse(fs.readFileSync(buildPath, "utf8"));
      this.contractAddresses = data;
      console.log("📋 Loaded deployed contract addresses:", this.contractAddresses);
    } else {
      console.warn("⚠️  No deployed contracts found. Please deploy contracts first.");
    }
  }

  /**
   * Lấy instance của contract đã triển khai
   * @param {string} contractName - Tên contract (ví dụ: "AIFungibleToken")
   * @returns {Promise<ethers.Contract>} - Instance của contract
   */
  async getContract(contractName) {
    try {
      // Nếu đã có instance trong bộ nhớ đệm, trả về ngay
      if (this.contracts[contractName]) {
        return this.contracts[contractName];
      }

      // Lấy địa chỉ contract
      const contractAddress = this.contractAddresses[contractName];
      if (!contractAddress) {
        throw new Error(`Contract ${contractName} address not found. Please deploy it first.`);
      }

      // Lấy ABI từ file biên dịch
      const artifactPath = path.resolve(
        __dirname,
        `../artifacts/contracts/${contractName}.sol/${contractName}.json`
      );
      
      if (!fs.existsSync(artifactPath)) {
        throw new Error(`Contract artifact not found at ${artifactPath}. Please compile contracts first.`);
      }

      const artifact = JSON.parse(fs.readFileSync(artifactPath, "utf8"));
      this.contractABIs[contractName] = artifact.abi;

      // Tạo instance contract
      const contract = new ethers.Contract(
        contractAddress,
        artifact.abi,
        this.signer
      );

      // Lưu vào bộ nhớ đệm
      this.contracts[contractName] = contract;
      
      console.log(`✅ Loaded contract: ${contractName} at ${contractAddress}`);
      
      return contract;
    } catch (error) {
      console.error(`❌ Failed to load contract ${contractName}:`, error);
      throw error;
    }
  }

  /**
   * Triển khai contract mới
   * @param {string} contractName - Tên contract cần triển khai
   * @param {Array} args - Mảng các tham số cho constructor
   * @returns {Promise<ethers.Contract>} - Instance của contract đã triển khai
   */
  async deployContract(contractName, args = []) {
    try {
      console.log(`🚀 Deploying ${contractName}...`);
      
      const ContractFactory = await ethers.getContractFactory(contractName);
      const contract = await ContractFactory.deploy(...args);
      await contract.deployed();
      
      console.log(`✅ ${contractName} deployed to:`, contract.address);
      
      // Lưu địa chỉ contract
      this.contractAddresses[contractName] = contract.address;
      this.contracts[contractName] = contract;
      
      // Lưu vào file
      await this.saveDeployedAddresses();
      
      return contract;
    } catch (error) {
      console.error(`❌ Failed to deploy ${contractName}:`, error);
      throw error;
    }
  }

  /**
   * Lưu địa chỉ các contract đã triển khai vào file
   */
  async saveDeployedAddresses() {
    try {
      const buildPath = path.resolve(__dirname, "../build");
      if (!fs.existsSync(buildPath)) {
        fs.mkdirSync(buildPath, { recursive: true });
      }
      
      const filePath = path.join(buildPath, "deployed-contracts.json");
      fs.writeFileSync(filePath, JSON.stringify(this.contractAddresses, null, 2));
      
      console.log("💾 Saved contract addresses to:", filePath);
    } catch (error) {
      console.error("❌ Failed to save deployed addresses:", error);
      throw error;
    }
  }

  /**
   * Lấy số dư token của một địa chỉ
   * @param {string} tokenAddress - Địa chỉ hợp đồng token
   * @param {string} account - Địa chỉ ví cần kiểm tra số dư
   * @returns {Promise<string>} - Số dư dưới dạng chuỗi
   */
  async getTokenBalance(tokenAddress, account) {
    try {
      const token = new ethers.Contract(
        tokenAddress,
        ["function balanceOf(address) view returns (uint256)"],
        this.provider
      );
      
      const balance = await token.balanceOf(account);
      return ethers.utils.formatEther(balance);
    } catch (error) {
      console.error("❌ Failed to get token balance:", error);
      throw error;
    }
  }

  /**
   * Chuyển token từ tài khoản hiện tại đến địa chỉ đích
   * @param {string} tokenAddress - Địa chỉ hợp đồng token
   * @param {string} to - Địa chỉ nhận
   * @param {string} amount - Số lượng token cần chuyển (dạng chuỗi, ví dụ: "1.5")
   * @returns {Promise<ethers.providers.TransactionResponse>} - Giao dịch đã gửi
   */
  async transferToken(tokenAddress, to, amount) {
    try {
      const token = new ethers.Contract(
        tokenAddress,
        [
          "function transfer(address,uint256) returns (bool)",
          "function decimals() view returns (uint8)"
        ],
        this.signer
      );
      
      const decimals = await token.decimals();
      const amountInWei = ethers.utils.parseUnits(amount, decimals);
      
      console.log(`💸 Transferring ${amount} tokens to ${to}...`);
      const tx = await token.transfer(to, amountInWei);
      await tx.wait();
      
      console.log(`✅ Transfer successful! Transaction hash: ${tx.hash}`);
      return tx;
    } catch (error) {
      console.error("❌ Token transfer failed:", error);
      throw error;
    }
  }
}

module.exports = BlockchainManager;
