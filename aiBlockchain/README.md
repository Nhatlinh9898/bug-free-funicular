# AI Blockchain Marketplace

A decentralized marketplace for buying, selling, and rating AI models and datasets on the Ethereum blockchain.

## Features

- List AI models for sale with model hashes and metadata
- Purchase AI models with one-time or subscription-based pricing
- Rate and review AI models
- Track model accuracy and training data
- Decentralized and transparent transactions

## Prerequisites

- Node.js (v14 or later)
- npm or yarn
- Ganache (local blockchain for development)
- MetaMask (browser extension)

## Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd ai-blockchain-marketplace
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start a local blockchain (Ganache) or configure a testnet/mainnet provider.

## Configuration

Create a `.env` file in the root directory with the following variables:

```
PRIVATE_KEY=your_private_key
INFURA_PROJECT_ID=your_infura_project_id
NETWORK=ropsten # or mainnet, rinkeby, etc.
```

## Deployment

1. Compile the smart contracts:
   ```bash
   npm run compile
   ```

2. Deploy to the network:
   ```bash
   npm run deploy
   ```

## Testing

Run the test suite:

```bash
npm test
```

## Smart Contract Details

### AIMarketplace.sol

The main smart contract that handles:
- Product listing and management
- Purchase and subscription logic
- Rating and review system
- Payment distribution

## Directory Structure

```
ai-blockchain-marketplace/
├── contracts/               # Smart contracts
│   └── AIMarketplace.sol    # Main marketplace contract
├── scripts/                 # Deployment and utility scripts
│   ├── compile.js           # Compilation script
│   └── deploy.js            # Deployment script
├── test/                    # Test files
├── build/                   # Compiled contracts and ABIs
├── .env.example             # Environment variables example
├── package.json             # Project dependencies
└── README.md                # This file
```

## License

MIT

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request
