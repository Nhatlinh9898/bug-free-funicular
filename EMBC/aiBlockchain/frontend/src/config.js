// Replace with your deployed contract address
// This should match the address from the deployment script
// You can find this in the build/deployed-contract.json file after deployment
export const CONTRACT_ADDRESS = '0x5FbDB2315678afecb367f032d93F642f64180aa3'; // Default Hardhat localhost address

// IPFS Gateway
// You can use any public IPFS gateway or your own
// Some options: 'https://ipfs.io/ipfs/', 'https://gateway.ipfs.io/ipfs/'
export const IPFS_GATEWAY = 'https://ipfs.io/ipfs/';

// Network configurations
export const NETWORKS = {
  31337: {
    name: 'Hardhat Local',
    rpcUrl: 'http://localhost:8545',
    explorerUrl: '',
    currency: 'ETH',
  },
  5: {
    name: 'Goerli Testnet',
    rpcUrl: 'https://goerli.infura.io/v3/YOUR_INFURA_PROJECT_ID',
    explorerUrl: 'https://goerli.etherscan.io',
    currency: 'ETH',
  },
  1: {
    name: 'Ethereum Mainnet',
    rpcUrl: 'https://mainnet.infura.io/v3/YOUR_INFURA_PROJECT_ID',
    explorerUrl: 'https://etherscan.io',
    currency: 'ETH',
  },
};

// Default network ID
export const DEFAULT_NETWORK_ID = 31337; // Default to Hardhat local

// Contract ABI (will be imported from the build artifacts)
// This will be generated when you compile the contract
export { default as MarketplaceABI } from './contracts/AIMarketplace.json';

// App settings
export const APP_CONFIG = {
  appName: 'AI Blockchain Marketplace',
  appDescription: 'A decentralized marketplace for AI models and datasets',
  maxFileSize: 50 * 1024 * 1024, // 50MB
  supportedFileTypes: ['.pt', '.h5', '.pkl', '.zip', '.tar.gz'],
  defaultGasLimit: 500000,
  defaultGasPrice: 20000000000, // 20 Gwei
};
