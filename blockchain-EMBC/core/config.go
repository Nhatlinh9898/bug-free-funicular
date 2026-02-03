package core

import (
	"fmt"
	"os"
	"path/filepath"

	"github.com/ethereum/go-ethereum/eth"
	"github.com/ethereum/go-ethereum/node"
	"github.com/ethereum/go-ethereum/params"
)

// Config chứa cấu hình cho EMBC MarketChain
type Config struct {
	// Node config
	DataDir        string
	NetworkID      uint64
	MaxPeers       int
	NoDiscovery    bool
	
	// RPC/WS config
	RPCEnabled     bool
	RPCAddr        string
	RPCPort        int
	RPCCORSDomains []string
	RPCVHosts      []string
	
	WSEnabled      bool
	WSAddr         string
	WSPort         int
	WSOrigins      []string
	
	// Mining config
	MiningEnabled  bool
	MinerThreads   int
	MinerEtherbase string
	
	// Logging
	LogLevel       string
}

// DefaultConfig trả về cấu hình mặc định cho EMBC MarketChain
func DefaultConfig() *Config {
	return &Config{
		DataDir:        DefaultDataDir(),
		NetworkID:      2024, // EMBC Chain ID
		MaxPeers:       50,
		NoDiscovery:    false,
		RPCEnabled:     true,
		RPCAddr:        "0.0.0.0",
		RPCPort:        8545,
		RPCCORSDomains: []string{"*"},
		RPCVHosts:      []string{"*"},
		WSEnabled:      true,
		WSAddr:         "0.0.0.0",
		WSPort:         8546,
		WSOrigins:      []string{"*"},
		MiningEnabled:  false,
		MinerThreads:   1,
		MinerEtherbase: "0x0000000000000000000000000000000000000000",
		LogLevel:       "info",
	}
}

// DefaultDataDir trả về thư mục dữ liệu mặc định cho EMBC MarketChain
func DefaultDataDir() string {
	// Windows: %APPDATA%\EMBC
	if home := os.Getenv("APPDATA"); home != "" {
		return filepath.Join(home, "EMBC")
	}
	return filepath.Join(os.Getenv("HOME"), ".embc")
}

// NodeConfig chuyển đổi Config sang cấu hình node
func (c *Config) NodeConfig() *node.Config {
	return &node.Config{
		DataDir: c.DataDir,
		P2P: p2p.Config{
			MaxPeers:    c.MaxPeers,
			NoDiscovery: c.NoDiscovery,
			ListenAddr:  fmt.Sprintf(":%d", 30303), // Default P2P port
		},
		HTTPHost:     c.RPCAddr,
		HTTPPort:     c.RPCPort,
		HTTPCors:     c.RPCCORSDomains,
		HTTPVirtualHosts: c.RPCVHosts,
		WSHost:       c.WSAddr,
		WSPort:       c.WSPort,
		WSOrigins:    c.WSOrigins,
	}
}

// EthConfig chuyển đổi Config sang cấu hình Ethereum
func (c *Config) EthConfig() *eth.Config {
	return &eth.Config{
		NetworkId: c.NetworkID,
		Miner: miner.Config{
			Etherbase: common.HexToAddress(c.MinerEtherbase),
			Threads:   c.MinerThreads,
		},
	}
}
