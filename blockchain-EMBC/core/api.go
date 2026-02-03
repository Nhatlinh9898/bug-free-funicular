package core

import (
	"context"
	"math/big"

	"github.com/ethereum/go-ethereum/common"
	"github.com/ethereum/go-ethereum/rpc"
)

// EMBCAPI cung cấp các API tùy chỉnh cho EMBC MarketChain
type EMBCAPI struct {
	node *EMBCNode
}

// NewEMBCAPI tạo một instance mới của EMBCAPI
func NewEMBCAPI(node *EMBCNode) *EMBCAPI {
	return &EMBCAPI{node: node}
}

// NodeInfo trả về thông tin về node
func (api *EMBCAPI) NodeInfo() map[string]interface{} {
	return map[string]interface{}{
		"name":       "EMBC MarketChain",
		"networkId":  api.node.config.NetworkID,
		"protocol":   "embc",
		"api":        "1.0",
		"etherbase":  api.node.Etherbase(),
		"mining":     api.node.config.MiningEnabled,
		"syncStatus": "syncing", // TODO: Implement sync status
	}
}

// Version trả về phiên bản của EMBC MarketChain
func (api *EMBCAPI) Version() string {
	return "1.0.0"
}

// CreateAccount tạo một tài khoản mới
func (api *EMBCAPI) CreateAccount(password string) (common.Address, error) {
	// TODO: Implement account creation
	return common.Address{}, nil
}

// GetBalance trả về số dư của một địa chỉ
func (api *EMBCAPI) GetBalance(ctx context.Context, address common.Address) (*big.Int, error) {
	// TODO: Implement balance check
	return big.NewInt(0), nil
}

// APIs trả về danh sách các API tùy chỉnh
func (n *EMBCNode) APIs() []rpc.API {
	return []rpc.API{
		{
			Namespace: "embc",
			Version:   "1.0",
			Service:   NewEMBCAPI(n),
			Public:    true,
		},
	}
}
