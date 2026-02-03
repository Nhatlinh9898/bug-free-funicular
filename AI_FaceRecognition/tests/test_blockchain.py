import pytest
from src.blockchain.blockchain_manager import BlockchainManager
from src.utils.common import Utils
import os
import json
from web3 import Web3

# Mock blockchain data
MOCK_NODE_URL = "http://localhost:8545"
MOCK_CONTRACT_ADDRESS = "0x1234567890123456789012345678901234567890"
MOCK_PRIVATE_KEY = "0x1234567890123456789012345678901234567890123456789012345678901234"
MOCK_USER_ID = "test_user_123"
MOCK_FACE_HASH = b"\x01\x02\x03\x04"
MOCK_VOICE_HASH = b"\x05\x06\x07\x08"

@pytest.fixture
def blockchain_manager():
    """Create blockchain manager instance"""
    return BlockchainManager(
        node_url=MOCK_NODE_URL,
        contract_address=MOCK_CONTRACT_ADDRESS,
        private_key=MOCK_PRIVATE_KEY
    )

def test_register_user(blockchain_manager):
    """Test user registration"""
    result = blockchain_manager.register_user(MOCK_USER_ID)
    assert result["success"] is True
    assert "transaction_hash" in result
    assert result["user_id"] == MOCK_USER_ID

def test_verify_user(blockchain_manager):
    """Test user verification"""
    # Register user first
    blockchain_manager.register_user(MOCK_USER_ID)
    
    # Verify user
    result = blockchain_manager.verify_user(MOCK_USER_ID)
    assert result["success"] is True
    assert "verified" in result
    assert "profile" in result

def test_update_user_profile(blockchain_manager):
    """Test updating user profile"""
    # Register user first
    blockchain_manager.register_user(MOCK_USER_ID)
    
    # Update profile
    result = blockchain_manager.update_user_profile(
        user_id=MOCK_USER_ID,
        face_hash=MOCK_FACE_HASH,
        voice_hash=MOCK_VOICE_HASH
    )
    assert result["success"] is True
    assert "transaction_hash" in result
    assert result["user_id"] == MOCK_USER_ID

def test_suspend_user(blockchain_manager):
    """Test suspending a user"""
    # Register user first
    blockchain_manager.register_user(MOCK_USER_ID)
    
    # Suspend user
    result = blockchain_manager.suspend_user(MOCK_USER_ID)
    assert result["success"] is True
    assert "transaction_hash" in result
    assert result["user_id"] == MOCK_USER_ID

def test_unsuspend_user(blockchain_manager):
    """Test unsuspending a user"""
    # Register and suspend user first
    blockchain_manager.register_user(MOCK_USER_ID)
    blockchain_manager.suspend_user(MOCK_USER_ID)
    
    # Unsuspend user
    result = blockchain_manager.unsuspend_user(MOCK_USER_ID)
    assert result["success"] is True
    assert "transaction_hash" in result
    assert result["user_id"] == MOCK_USER_ID

def test_get_user_profile(blockchain_manager):
    """Test getting user profile"""
    # Register user first
    blockchain_manager.register_user(MOCK_USER_ID)
    
    # Get profile
    result = blockchain_manager.get_user_profile(MOCK_USER_ID)
    assert result["success"] is True
    assert "profile" in result
    assert result["profile"]["user_id"] == MOCK_USER_ID

def test_get_all_users(blockchain_manager):
    """Test getting all users"""
    # Register multiple users
    users = ["user1", "user2", "user3"]
    for user_id in users:
        blockchain_manager.register_user(user_id)
    
    # Get all users
    result = blockchain_manager.get_all_users()
    assert result["success"] is True
    assert "users" in result
    assert len(result["users"]) >= len(users)

def test_error_handling(blockchain_manager):
    """Test error handling"""
    # Test invalid user ID
    result = blockchain_manager.verify_user("invalid_user")
    assert result["success"] is False
    assert "error" in result
    
    # Test invalid transaction
    with pytest.raises(Exception):
        blockchain_manager.register_user(None)

def test_transaction_signing(blockchain_manager):
    """Test transaction signing"""
    # Test with mock transaction
    try:
        # Build transaction
        nonce = blockchain_manager.w3.eth.get_transaction_count(blockchain_manager.account.address)
        
        # Create mock transaction
        transaction = {
            'from': blockchain_manager.account.address,
            'nonce': nonce,
            'gas': 2000000,
            'gasPrice': blockchain_manager.w3.eth.gas_price
        }
        
        # Sign transaction
        signed_txn = blockchain_manager.w3.eth.account.sign_transaction(
            transaction,
            blockchain_manager.private_key
        )
        
        assert signed_txn is not None
        assert isinstance(signed_txn.rawTransaction, bytes)
        
    except Exception as e:
        pytest.fail(f"Transaction signing failed: {str(e)}")

def test_event_handling(blockchain_manager):
    """Test event handling"""
    # Register user and verify events
    try:
        # Register user
        blockchain_manager.register_user(MOCK_USER_ID)
        
        # Get events
        events = blockchain_manager.contract.events.UserRegistered.get_logs()
        assert len(events) > 0
        
        # Verify event data
        event = events[-1]
        assert event["args"]["user"] == MOCK_USER_ID
        
    except Exception as e:
        pytest.fail(f"Event handling failed: {str(e)}")

def test_gas_estimation(blockchain_manager):
    """Test gas estimation"""
    try:
        # Estimate gas for registration
        gas_estimate = blockchain_manager.contract.functions.registerUser(MOCK_USER_ID).estimate_gas()
        assert isinstance(gas_estimate, int)
        assert gas_estimate > 0
        
    except Exception as e:
        pytest.fail(f"Gas estimation failed: {str(e)}")

def test_contract_abi(blockchain_manager):
    """Test contract ABI loading"""
    try:
        # Load ABI
        with open("contracts/IdentityVerification.json", "r") as f:
            contract_data = json.load(f)
            abi = contract_data["abi"]
            
        assert isinstance(abi, list)
        assert len(abi) > 0
        
    except Exception as e:
        pytest.fail(f"ABI loading failed: {str(e)}")

def test_network_connection(blockchain_manager):
    """Test network connection"""
    try:
        # Check connection
        connected = blockchain_manager.w3.isConnected()
        assert connected is True
        
        # Check node info
        node_info = blockchain_manager.w3.clientVersion
        assert isinstance(node_info, str)
        
    except Exception as e:
        pytest.fail(f"Network connection failed: {str(e)}")
