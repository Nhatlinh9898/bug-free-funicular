// EMBC MarketChain - Main Entry Point
package main

import (
	"flag"
	"fmt"
	"os"
	"path/filepath"

	"github.com/embc/marketchain/core"
	"github.com/sirupsen/logrus"
)

var (
	datadir      = flag.String("datadir", core.DefaultDataDir(), "Data directory for the databases and keystore")
	networkID    = flag.Uint64("networkid", 2024, "Network identifier (1=Mainnet, 3=Ropsten, 4=Rinkeby, 5=Goerli, 2024=EMBC)")
	rpcEnabled   = flag.Bool("rpc", true, "Enable the HTTP-RPC server")
	rpcAddr      = flag.String("rpcaddr", "0.0.0.0", "HTTP-RPC server listening interface")
	rpcPort      = flag.Int("rpcport", 8545, "HTTP-RPC server listening port")
	wsEnabled    = flag.Bool("ws", true, "Enable the WS-RPC server")
	wsAddr       = flag.String("wsaddr", "0.0.0.0", "WS-RPC server listening interface")
	wsPort       = flag.Int("wsport", 8546, "WS-RPC server listening port")
	mineEnabled  = flag.Bool("mine", false, "Enable mining")
	etherbase    = flag.String("etherbase", "", "Public address for block mining rewards")
	verbosity    = flag.Int("verbosity", int(logrus.InfoLevel), "Logging verbosity (0=silent, 1=error, 2=warn, 3=info, 4=debug, 5=trace)")
)

func main() {
	// Parse command line flags
	flag.Parse()

	// Set up logging
	logrus.SetOutput(os.Stdout)
	logrus.SetLevel(logrus.Level(*verbosity))
	logrus.SetFormatter(&logrus.TextFormatter{
		FullTimestamp:   true,
		TimestampFormat: "2006-01-02 15:04:05",
	})

	// Create default config
	config := core.DefaultConfig()

	// Apply command line flags
	config.DataDir = *datadir
	config.NetworkID = *networkID
	config.RPCEnabled = *rpcEnabled
	config.RPCAddr = *rpcAddr
	config.RPCPort = *rpcPort
	config.WSEnabled = *wsEnabled
	config.WSAddr = *wsAddr
	config.WSPort = *wsPort
	config.MiningEnabled = *mineEnabled
	if *etherbase != "" {
		config.MinerEtherbase = *etherbase
	}

	// Create and start the node
	node, err := core.NewNode(config)
	if err != nil {
		logrus.Fatalf("Failed to create node: %v", err)
	}

	logrus.Info("Starting EMBC MarketChain node...")
	if err := node.Start(); err != nil {
		node.Stop()
		logrus.Fatalf("Failed to start node: %v", err)
	}
	defer node.Stop()

	// Wait for termination signal
	logrus.Info("EMBC MarketChain node started successfully")
	logrus.Info("Data directory: ", *datadir)
	logrus.Info("RPC  endpoint: ", fmt.Sprintf("http://%s:%d", *rpcAddr, *rpcPort))
	logrus.Info("WS   endpoint: ", fmt.Sprintf("ws://%s:%d", *wsAddr, *wsPort))

	// Keep the node running
	select {}
}
