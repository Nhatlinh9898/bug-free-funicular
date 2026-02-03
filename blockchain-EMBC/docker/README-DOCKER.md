# EMBC MarketChain Docker Guide

This guide explains how to run EMBC MarketChain using Docker.

## Prerequisites

- Docker 20.10.0 or higher
- Docker Compose 2.0.0 or higher
- Git (for cloning the repository)

## Quick Start

1. Clone the repository:
   ```bash
   git clone https://github.com/your-org/embc-marketchain.git
   cd embc-marketchain
   ```

2. Build the Docker image:
   ```bash
   docker-compose build
   ```

3. Start the EMBC MarketChain node:
   ```bash
   docker-compose up -d
   ```

4. Check the logs:
   ```bash
   docker-compose logs -f
   ```

## Configuration

### Environment Variables

You can configure the node using environment variables in the `.env` file:

```env
# Node Configuration
NODE_NAME="EMBC Node"
NETWORK_ID=2024

# RPC Configuration
RPC_ENABLED=true
RPC_HOST="0.0.0.0"
RPC_PORT=8545

# WebSocket Configuration
WS_ENABLED=true
WS_HOST="0.0.0.0"
WS_PORT=8546
```

### Data Persistence

All blockchain data is stored in the `./data` directory by default. This directory is mounted as a volume in the container.

### Custom Genesis Block

To use a custom genesis block, replace the `genesis.json` file in the root directory and rebuild the container.

## Advanced Usage

### Run a Single Node

```bash
docker run -d --name embc-node \
  -p 8545:8545 -p 8546:8546 -p 30303:30303 -p 30303:30303/udp \
  -v $(pwd)/data:/home/embc/.embc \
  embc-marketchain:latest
```

### Run with Custom Configuration

1. Create a `config.toml` file:
   ```toml
   [Node]
   DataDir = "/home/embc/.embc"
   
   [Eth]
   NetworkId = 2024
   SyncMode = "full"
   
   [Eth.Miner]
   Enabled = true
   Threads = 1
   Etherbase = "0x0000000000000000000000000000000000000000"
   
   [Node.P2P]
   MaxPeers = 50
   ```

2. Run the container with the custom config:
   ```bash
   docker run -d --name embc-node \
     -v $(pwd)/config.toml:/home/embc/config.toml \
     -v $(pwd)/data:/home/embc/.embc \
     embc-marketchain:latest
   ```

## Troubleshooting

### View Logs

```bash
docker-compose logs -f
```

### Access the Console

```bash
docker exec -it embc-node embc attach /home/embc/.embc/embc.ipc
```

### Reset the Blockchain

To completely reset the blockchain data:

1. Stop the container:
   ```bash
   docker-compose down
   ```

2. Remove the data directory:
   ```bash
   sudo rm -rf data/
   ```

3. Start the container again:
   ```bash
   docker-compose up -d
   ```

## Security Considerations

- Never expose RPC ports to the public internet without proper authentication.
- Use a firewall to restrict access to the P2P port (30303).
- Regularly backup the `data` directory.
- Use strong passwords for accounts and keep them secure.

## License

EMBC MarketChain is licensed under the [LGPL-3.0 License](LICENSE).
