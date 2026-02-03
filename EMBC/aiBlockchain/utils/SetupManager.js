const { execSync } = require('child_process');
const fs = require('fs');
const path = require('path');
const readline = require('readline');

class SetupManager {
  constructor() {
    this.requiredSoftware = {
      node: { command: 'node --version', minVersion: '16.0.0' },
      npm: { command: 'npm --version', minVersion: '7.0.0' },
      git: { command: 'git --version' },
      hardhat: { command: 'npx hardhat --version' }
    };
    
    this.projectRoot = path.resolve(__dirname, '../');
    this.envPath = path.join(this.projectRoot, '.env');
    this.envExamplePath = path.join(this.projectRoot, '.env.example');
  }

  /**
   * Chạy lệnh terminal và trả về kết quả
   * @param {string} command - Lệnh cần thực thi
   * @returns {string} - Kết quả đầu ra
   */
  runCommand(command) {
    try {
      return execSync(command, { stdio: 'pipe' }).toString().trim();
    } catch (error) {
      return null;
    }
  }

  /**
   * Kiểm tra phiên bản phần mềm
   * @param {string} currentVersion - Phiên bản hiện tại
   * @param {string} minVersion - Phiên bản tối thiểu yêu cầu
   * @returns {boolean}
   */
  checkVersion(currentVersion, minVersion) {
    if (!minVersion) return true;
    
    const current = currentVersion.replace(/^v/, '').split('.').map(Number);
    const min = minVersion.split('.').map(Number);
    
    for (let i = 0; i < Math.max(current.length, min.length); i++) {
      const currentPart = current[i] || 0;
      const minPart = min[i] || 0;
      
      if (currentPart > minPart) return true;
      if (currentPart < minPart) return false;
    }
    
    return true;
  }

  /**
   * Kiểm tra các yêu cầu hệ thống
   */
  checkRequirements() {
    console.log('🔍 Checking system requirements...');
    let allPassed = true;

    for (const [name, info] of Object.entries(this.requiredSoftware)) {
      try {
        const output = this.runCommand(info.command);
        
        if (output === null) {
          console.log(`❌ ${name}: Not installed`);
          allPassed = false;
          continue;
        }
        
        const version = output.match(/\d+(\.\d+)+/)?.[0] || 'unknown';
        const isCompatible = this.checkVersion(version, info.minVersion);
        
        console.log(
          `${isCompatible ? '✅' : '⚠️ '} ${name}: ${version}` +
          (info.minVersion ? ` (min: ${info.minVersion})` : '')
        );
        
        if (!isCompatible) {
          allPassed = false;
        }
      } catch (error) {
        console.error(`❌ Error checking ${name}:`, error.message);
        allPassed = false;
      }
    }

    return allPassed;
  }

  /**
   * Cài đặt các dependencies cần thiết
   */
  installDependencies() {
    console.log('📦 Installing dependencies...');
    
    try {
      // Cài đặt dependencies chính
      this.runCommand('npm install --save \
        @openzeppelin/contracts@^4.9.3 \
        @chainlink/contracts@^0.6.1 \
        @nomicfoundation/hardhat-toolbox@^3.0.0 \
        dotenv@^16.3.1 \
        ethers@^5.7.2');
      
      // Cài đặt devDependencies
      this.runCommand('npm install --save-dev \
        @nomiclabs/hardhat-ethers@^2.2.3 \
        @nomiclabs/hardhat-etherscan@^3.1.7 \
        @nomicfoundation/hardhat-network-helpers@^1.0.8 \
        @nomicfoundation/hardhat-chai-matchers@^2.0.3 \
        @typechain/ethers-v5@^11.1.2 \
        @typechain/hardhat@^7.0.0 \
        hardhat@^2.16.1 \
        hardhat-gas-reporter@^1.0.9 \
        solidity-coverage@^0.8.5 \
        typescript@^5.2.2 \
        ts-node@^10.9.1');
      
      console.log('✅ Dependencies installed successfully!');
      return true;
    } catch (error) {
      console.error('❌ Failed to install dependencies:', error);
      return false;
    }
  }

  /**
   * Tạo file .env từ .env.example nếu chưa tồn tại
   */
  setupEnvironment() {
    console.log('⚙️  Setting up environment...');
    
    try {
      if (!fs.existsSync(this.envPath) && fs.existsSync(this.envExamplePath)) {
        fs.copyFileSync(this.envExamplePath, this.envPath);
        console.log('✅ Created .env file from .env.example');
      } else if (fs.existsSync(this.envPath)) {
        console.log('ℹ️  .env file already exists');
      } else {
        console.warn('⚠️  .env.example not found, creating empty .env file');
        fs.writeFileSync(this.envPath, '# Environment variables\n');
      }
      
      return true;
    } catch (error) {
      console.error('❌ Failed to setup environment:', error);
      return false;
    }
  }

  /**
   * Biên dịch các hợp đồng thông minh
   */
  compileContracts() {
    console.log('🔨 Compiling smart contracts...');
    
    try {
      this.runCommand('npx hardhat compile');
      console.log('✅ Contracts compiled successfully!');
      return true;
    } catch (error) {
      console.error('❌ Failed to compile contracts:', error);
      return false;
    }
  }

  /**
   * Chạy test
   */
  runTests() {
    console.log('🧪 Running tests...');
    
    try {
      this.runCommand('npx hardhat test');
      console.log('✅ All tests passed!');
      return true;
    } catch (error) {
      console.error('❌ Tests failed:', error);
      return false;
    }
  }

  /**
   * Chạy mạng local Hardhat
   */
  startLocalNetwork() {
    console.log('🚀 Starting local Hardhat network...');
    console.log('   Network will be available at http://localhost:8545');
    console.log('   Press Ctrl+C to stop');
    
    try {
      // Sử dụng spawn để chạy lệnh không đồng bộ
      const { spawn } = require('child_process');
      const hardhatNode = spawn('npx', ['hardhat', 'node'], { stdio: 'inherit' });
      
      // Xử lý sự kiện dừng
      process.on('SIGINT', () => {
        console.log('\n🛑 Stopping Hardhat network...');
        hardhatNode.kill();
        process.exit(0);
      });
      
      return true;
    } catch (error) {
      console.error('❌ Failed to start local network:', error);
      return false;
    }
  }

  /**
   * Triển khai hợp đồng lên mạng
   * @param {string} network - Tên mạng (mặc định: 'localhost')
   */
  deployContracts(network = 'localhost') {
    console.log(`🚀 Deploying contracts to ${network}...`);
    
    try {
      this.runCommand(`npx hardhat run scripts/deploy.js --network ${network}`);
      console.log('✅ Contracts deployed successfully!');
      return true;
    } catch (error) {
      console.error('❌ Deployment failed:', error);
      return false;
    }
  }

  /**
   * Chạy toàn bộ quy trình cài đặt
   */
  async setup() {
    console.log('🚀 Starting setup process...\n');
    
    // Kiểm tra yêu cầu hệ thống
    console.log('=== System Requirements Check ===');
    const requirementsMet = this.checkRequirements();
    
    if (!requirementsMet) {
      console.log('\n⚠️  Some requirements are not met. Please install the missing software.');
      return false;
    }
    
    // Cài đặt dependencies
    console.log('\n=== Installing Dependencies ===');
    if (!this.installDependencies()) {
      return false;
    }
    
    // Thiết lập môi trường
    console.log('\n=== Environment Setup ===');
    if (!this.setupEnvironment()) {
      return false;
    }
    
    // Biên dịch hợp đồng
    console.log('\n=== Compiling Contracts ===');
    if (!this.compileContracts()) {
      return false;
    }
    
    // Chạy test
    console.log('\n=== Running Tests ===');
    if (!this.runTests()) {
      return false;
    }
    
    console.log('\n✨ Setup completed successfully!');
    console.log('\nNext steps:');
    console.log('1. Update your .env file with the required environment variables');
    console.log('2. Run `npx hardhat node` to start a local blockchain');
    console.log('3. In a new terminal, run `npx hardhat run scripts/deploy.js --network localhost` to deploy contracts');
    console.log('4. Start building your DApp!');
    
    return true;
  }
}

// Xuất class để sử dụng trong các file khác
module.exports = SetupManager;

// Nếu file được chạy trực tiếp
if (require.main === module) {
  const setup = new SetupManager();
  
  // Xử lý các tham số dòng lệnh
  const args = process.argv.slice(2);
  const command = args[0];
  
  switch (command) {
    case 'check':
      setup.checkRequirements();
      break;
    case 'install':
      setup.installDependencies();
      break;
    case 'env':
      setup.setupEnvironment();
      break;
    case 'compile':
      setup.compileContracts();
      break;
    case 'test':
      setup.runTests();
      break;
    case 'node':
      setup.startLocalNetwork();
      break;
    case 'deploy':
      setup.deployContracts(args[1] || 'localhost');
      break;
    case 'setup':
    default:
      setup.setup();
  }
}
