package core

import (
	"context"
	"fmt"
	"os"
	"os/signal"
	"path/filepath"
	"syscall"

	"github.com/ethereum/go-ethereum/accounts/keystore"
	"github.com/ethereum/go-ethereum/eth"
	"github.com/ethereum/go-ethereum/ethclient"
	"github.com/ethereum/go-ethereum/log"
	"github.com/ethereum/go-ethereum/node"
)

// EMBCNode đại diện cho một node EMBC MarketChain
type EMBCNode struct {
	config *Config
	node   *node.Node
	eth    *eth.Ethereum
}

// NewNode tạo một node EMBC MarketChain mới
func NewNode(config *Config) (*EMBCNode, error) {
	// Tạo thư mục dữ liệu nếu chưa tồn tại
	if err := os.MkdirAll(config.DataDir, 0700); err != nil {
		return nil, fmt.Errorf("failed to create data directory: %v", err)
	}

	// Tạo cấu hình node
	nodeConfig := config.NodeConfig()
	nodeConfig.Name = "embc"
	nodeConfig.Version = params.VersionWithCommit(gitCommit, gitDate)
	nodeConfig.IPCPath = "embc.ipc"

	// Tạo node
	node, err := node.New(nodeConfig)
	if err != nil {
		return nil, fmt.Errorf("failed to create node: %v", err)
	}

	// Tạo cấu hình Ethereum
	ethConfig := config.EthConfig()

	// Đăng ký dịch vụ Ethereum
	ethBackend, err := eth.New(node, ethConfig)
	if err != nil {
		return nil, fmt.Errorf("failed to register Ethereum service: %v", err)
	}

	// Tạo keystore nếu chưa tồn tại
	keydir := filepath.Join(node.DataDir(), "keystore")
	if _, err := os.Stat(keydir); os.IsNotExist(err) {
		ks := keystore.NewKeyStore(keydir, keystore.StandardScryptN, keystore.StandardScryptP)
		log.Info("Created new keystore", "path", keydir)
		_ = ks // Tránh cảnh báo biến không sử dụng
	}

	return &EMBCNode{
		config: config,
		node:   node,
		eth:    ethBackend,
	}, nil
}

// Start khởi động node
func (n *EMBCNode) Start() error {
	// Bắt đầu node
	if err := n.node.Start(); err != nil {
		return fmt.Errorf("failed to start node: %v", err)
	}

	// Đăng ký API
	n.registerAPIs()

	log.Info("EMBC MarketChain node started")
	return nil
}

// Stop dừng node
func (n *EMBCNode) Stop() {
	if n.node != nil {
		n.node.Stop()
	}
}

// Wait đợi tín hiệu dừng
func (n *EMBCNode) Wait() {
	sigc := make(chan os.Signal, 1)
	signal.Notify(sigc, syscall.SIGINT, syscall.SIGTERM)
	defer signal.Stop(sigc)

	// Đợi tín hiệu dừng
	<-sigc
	log.Info("Received termination signal, shutting down...")
	n.Stop()
}

// RPCClient trả về một RPC client kết nối đến node
func (n *EMBCNode) RPCClient() (*ethclient.Client, error) {
	return ethclient.Dial(n.node.IPCEndpoint())
}

// registerAPIs đăng ký các API tùy chỉnh
func (n *EMBCNode) registerAPIs() {
	// Thêm các API tùy chỉnh ở đây
	// Ví dụ:
	// n.node.RegisterAPIs([]rpc.API{
	//     {
	//         Namespace: "embc",
	//         Version:   "1.0",
	//         Service:   NewEMBCAPI(n),
	//         Public:    true,
	//     },
	// })
}

// Run chạy node và đợi tín hiệu dừng
func (n *EMBCNode) Run() error {
	if err := n.Start(); err != nil {
		return err
	}
	n.Wait()
	return nil
}

// Etherbase trả về địa chỉ etherbase hiện tại
func (n *EMBCNode) Etherbase() string {
	return n.config.MinerEtherbase
}

// SetEtherbase đặt địa chỉ etherbase cho miner
func (n *EMBCNode) SetEtherbase(addr string) {
	n.config.MinerEtherbase = addr
}
