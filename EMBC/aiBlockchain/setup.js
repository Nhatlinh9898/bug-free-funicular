#!/usr/bin/env node

const SetupManager = require('./utils/SetupManager');
const path = require('path');

// Hiển thị banner
console.log(`
██████╗ ██████╗  █████╗ ██╗  ██╗██╗  ██╗ ██████╗ ██╗     ██╗
██╔══██╗██╔══██╗██╔══██╗╚██╗██╔╝██║  ██║██╔═══██╗██║     ██║
██████╔╝██████╔╝███████║ ╚███╔╝ ███████║██║   ██║██║     ██║
██╔═══╝ ██╔══██╗██╔══██║ ██╔██╗ ██╔══██║██║   ██║██║     ██║
██║     ██║  ██║██║  ██║██╔╝ ██╗██║  ██║╚██████╔╝███████╗███████╗
╚═╝     ╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝ ╚══════╝╚══════╝
`);
console.log('🚀 AI Blockchain Project Setup Utility\n');

// Tạo instance của SetupManager
const setup = new SetupManager();

// Xử lý các tham số dòng lệnh
const args = process.argv.slice(2);
const command = args[0] || 'help';

// Hiển thị hướng dẫn sử dụng
function showHelp() {
  console.log('Usage:');
  console.log('  node setup.js <command> [options]\n');
  console.log('Commands:');
  console.log('  check       Check system requirements');
  console.log('  install     Install all dependencies');
  console.log('  env         Setup environment variables');
  console.log('  compile     Compile smart contracts');
  console.log('  test        Run tests');
  console.log('  node        Start local Hardhat network');
  console.log('  deploy [network]  Deploy contracts to network (default: localhost)');
  console.log('  setup       Run full setup (default)');
  console.log('  help        Show this help message');
  console.log('\nExamples:');
  console.log('  node setup.js check');
  console.log('  node setup.js install');
  console.log('  node setup.js node');
  console.log('  node setup.js deploy sepolia');
  process.exit(0);
}

// Xử lý lệnh
async function runCommand() {
  try {
    switch (command) {
      case 'check':
        setup.checkRequirements();
        break;
      case 'install':
        await setup.installDependencies();
        break;
      case 'env':
        await setup.setupEnvironment();
        break;
      case 'compile':
        await setup.compileContracts();
        break;
      case 'test':
        await setup.runTests();
        break;
      case 'node':
        await setup.startLocalNetwork();
        break;
      case 'deploy':
        await setup.deployContracts(args[1] || 'localhost');
        break;
      case 'help':
        showHelp();
        break;
      case 'setup':
      default:
        await setup.setup();
    }
  } catch (error) {
    console.error('❌ Error:', error.message);
    process.exit(1);
  }
}

// Chạy lệnh
runCommand();
