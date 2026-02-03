const Web3 = require('web3');
const fs = require('fs');

// Connect to Ethereum node
const web3 = new Web3('http://localhost:8545');

// Load contract ABI and bytecode
const abi = JSON.parse(fs.readFileSync('build/Marketplace.abi', 'utf8'));
const bytecode = fs.readFileSync('build/Marketplace.bin', 'utf8');

async function deployContract() {
    // Get accounts
    const accounts = await web3.eth.getAccounts();
    const deployer = accounts[0];
    
    console.log(`Deploying contract using account: ${deployer}`);

    // Create contract instance
    const contract = new web3.eth.Contract(abi);

    // Deploy contract
    const deployTx = contract.deploy({
        data: '0x' + bytecode
    });

    try {
        // Send deployment transaction
        const receipt = await deployTx.send({
            from: deployer,
            gas: 4700000
        });

        console.log('Contract deployed successfully!');
        console.log('Contract address:', receipt.contractAddress);
        
        // Save contract address
        fs.writeFileSync('build/contract-address.txt', receipt.contractAddress);
        
    } catch (error) {
        console.error('Error deploying contract:', error);
    }
}

deployContract();
