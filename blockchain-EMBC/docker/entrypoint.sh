#!/bin/sh
set -e

# Default data directory
DATADIR="/home/embc/.embc"

# Create data directory if it doesn't exist
if [ ! -d "$DATADIR" ]; then
    echo "Creating data directory at $DATADIR"
    mkdir -p "$DATADIR"
    chown -R embc:embc "$DATADIR"
fi

# Check if this is a fresh install
if [ ! -f "$DATADIR/chaindata/CURRENT" ]; then
    echo "Initializing EMBC MarketChain..."
    embc init /embc/genesis.json
    
    # If a password file is provided, create a new account
    if [ -f "/run/secrets/account_password" ]; then
        echo "Creating new account..."
        ADDRESS=$(embc account new --password /run/secrets/account_password | grep -o '0x.*')
        echo "New account created: $ADDRESS"
        echo "Address: $ADDRESS" > "$DATADIR/account.txt"n    fi
    
    # Set proper permissions
    chown -R embc:embc "$DATADIR"
    echo "Initialization completed!"
fi

# Execute the command
if [ "$1" = 'embc' ]; then
    shift
    exec gosu embc embc \
        --datadir "$DATADIR" \
        --syncmode "full" \
        --rpc --rpcaddr "0.0.0.0" --rpcport 8545 --rpcapi "db,eth,net,web3,personal" --rpccorsdomain "*" \
        --ws --wsaddr "0.0.0.0" --wsport 8546 --wsapi "db,eth,net,web3,personal" --wsorigins "*" \
        --mine --miner.threads 1 --miner.etherbase "0x0000000000000000000000000000000000000000" \
        "$@"
else
    exec "$@"
fi
