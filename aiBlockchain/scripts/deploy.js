const Web3 = require('web3');
const fs = require('fs');
const path = require('path');
const solc = require('solc');

// Connect to Ethereum node (Ganache, Infura, or local node)
const web3 = new Web3('http://localhost:8545');

// Read the contract source code
const contractPath = path.resolve(__dirname, '../contracts/AIMarketplace.sol');
const source = fs.readFileSync(contractPath, 'utf8');

// Compile the contract
const input = {
    language: 'Solidity',
    sources: {
        'AIMarketplace.sol': {
            content: source
        }
    },
    settings: {
        outputSelection: {
            '*': {
                '*': ['*']
            }
        }
    }
};

console.log('Compiling contract...');
const compiledContract = JSON.parse(solc.compile(JSON.stringify(input)));

// Get the compiled contract
const contract = compiledContract.contracts['AIMarketplace.sol'].AIMarketplace;

// Create build directory if it doesn't exist
const buildPath = path.resolve(__dirname, '../build');
if (!fs.existsSync(buildPath)) {
    fs.mkdirSync(buildPath);
}

// Save ABI and bytecode
fs.writeFileSync(
    path.resolve(buildPath, 'AIMarketplace.json'),
    JSON.stringify(contract.abi, null, 2)
);

fs.writeFileSync(
    path.resolve(buildPath, 'AIMarketplace.bin'),
    contract.evm.bytecode.object
);

// Deploy the contract
async function deployContract() {
    try {
        // Get accounts
        const accounts = await web3.eth.getAccounts();
        const deployer = accounts[0];
        
        console.log(`Deploying contract using account: ${deployer}`);
        
        // Get contract ABI and bytecode
        const abi = JSON.parse(fs.readFileSync(path.resolve(buildPath, 'AIMarketplace.json'), 'utf8'));
        const bytecode = fs.readFileSync(path.resolve(buildPath, 'AIMarketplace.bin'), 'utf8');
        
        // Create contract instance
        const contract = new web3.eth.Contract(abi);
        
        // Deploy contract
        console.log('Deploying contract...');
        const deployTx = contract.deploy({
            data: '0x' + bytecode
        });
        
        // Estimate gas
        const gasEstimate = await deployTx.estimateGas();
        console.log(`Estimated gas: ${gasEstimate}`);
        
        // Send deployment transaction
        const deployedContract = await deployTx.send({
            from: deployer,
            gas: gasEstimate + 100000, // Add some buffer
            gasPrice: '30000000000' // 30 Gwei
        });
        
        console.log('Contract deployed successfully!');
        console.log('Contract address:', deployedContract.options.address);
        
        // Save contract address
        const contractInfo = {
            address: deployedContract.options.address,
            abi: abi,
            network: 'development',
            deployedAt: new Date().toISOString()
        };
        
        fs.writeFileSync(
            path.resolve(buildPath, 'deployed-contract.json'),
            JSON.stringify(contractInfo, null, 2)
        );
        
        return deployedContract.options.address;
        
    } catch (error) {
        console.error('Error deploying contract:', error);
        process.exit(1);
    }
}

deployContract()
    .then(address => {
        console.log(`Deployment complete. Contract deployed at: ${address}`);
        process.exit(0);
    })
    .catch(error => {
        console.error('Deployment failed:', error);
        process.exit(1);
    });
