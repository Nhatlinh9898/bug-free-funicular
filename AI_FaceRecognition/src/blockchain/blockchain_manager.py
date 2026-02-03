from web3 import Web3
from web3.middleware import geth_poa_middleware
import json
import os
from typing import Dict, Any, Optional
from src.utils.common import Utils

class BlockchainManager:
    def __init__(self, node_url: str, contract_address: str, private_key: str):
        """Initialize blockchain manager
        
        Args:
            node_url (str): URL of the Ethereum node
            contract_address (str): Address of the IdentityVerification contract
            private_key (str): Private key for signing transactions
        """
        self.w3 = Web3(Web3.HTTPProvider(node_url))
        self.contract_address = contract_address
        self.private_key = private_key
        self.account = self.w3.eth.account.from_key(private_key)
        self.logger = logging.getLogger(__name__)
        
        # Load contract ABI
        self.contract = self._load_contract()
        
        # Add POA middleware for testnets
        self.w3.middleware_onion.inject(geth_poa_middleware, layer=0)

    def _load_contract(self) -> Any:
        """Load contract instance
        
        Returns:
            Any: Contract instance
        """
        try:
            # Load contract ABI
            with open("contracts/IdentityVerification.json", "r") as f:
                contract_data = json.load(f)
                abi = contract_data["abi"]
                
            # Create contract instance
            return self.w3.eth.contract(
                address=self.w3.to_checksum_address(self.contract_address),
                abi=abi
            )
            
        except Exception as e:
            self.logger.error(f"Error loading contract: {str(e)}")
            raise

    def _sign_and_send_transaction(self, transaction: Dict[str, Any]) -> str:
        """Sign and send transaction
        
        Args:
            transaction (Dict[str, Any]): Transaction dictionary
            
        Returns:
            str: Transaction hash
        """
        try:
            # Sign transaction
            signed_txn = self.w3.eth.account.sign_transaction(
                transaction,
                self.private_key
            )
            
            # Send transaction
            tx_hash = self.w3.eth.send_raw_transaction(signed_txn.rawTransaction)
            
            # Wait for transaction to be mined
            receipt = self.w3.eth.wait_for_transaction_receipt(tx_hash)
            
            if receipt.status == 1:
                return tx_hash.hex()
            else:
                raise Exception(f"Transaction failed: {receipt.transactionHash.hex()}")
                
        except Exception as e:
            self.logger.error(f"Error sending transaction: {str(e)}")
            raise

    def register_user(self, user_id: str) -> Dict[str, Any]:
        """Register a new user on blockchain
        
        Args:
            user_id (str): User identifier
            
        Returns:
            Dict[str, Any]: Transaction result
        """
        try:
            # Build transaction
            nonce = self.w3.eth.get_transaction_count(self.account.address)
            
            transaction = self.contract.functions.registerUser(user_id).build_transaction({
                'from': self.account.address,
                'nonce': nonce,
                'gas': 2000000,
                'gasPrice': self.w3.eth.gas_price
            })
            
            # Send transaction
            tx_hash = self._sign_and_send_transaction(transaction)
            
            return {
                "success": True,
                "transaction_hash": tx_hash,
                "user_id": user_id
            }
            
        except Exception as e:
            self.logger.error(f"Error registering user: {str(e)}")
            return {
                "success": False,
                "error": str(e)
            }

    def verify_user(self, user_id: str) -> Dict[str, Any]:
        """Verify user on blockchain
        
        Args:
            user_id (str): User identifier
            
        Returns:
            Dict[str, Any]: Verification result
        """
        try:
            # Get user profile
            profile = self.contract.functions.getUserProfile(user_id).call()
            
            # Check verification status
            verified = self.contract.functions.isVerified(user_id).call()
            
            return {
                "success": True,
                "verified": verified,
                "profile": {
                    "user_id": user_id,
                    "verification_timestamp": profile[0],
                    "last_update": profile[1],
                    "is_suspended": profile[2]
                }
            }
            
        except Exception as e:
            self.logger.error(f"Error verifying user: {str(e)}")
            return {
                "success": False,
                "error": str(e)
            }

    def update_user_profile(self, user_id: str, face_hash: bytes, voice_hash: bytes) -> Dict[str, Any]:
        """Update user profile on blockchain
        
        Args:
            user_id (str): User identifier
            face_hash (bytes): Face hash
            voice_hash (bytes): Voice hash
            
        Returns:
            Dict[str, Any]: Transaction result
        """
        try:
            # Build transaction
            nonce = self.w3.eth.get_transaction_count(self.account.address)
            
            transaction = self.contract.functions.updateUserProfile(
                user_id,
                face_hash,
                voice_hash
            ).build_transaction({
                'from': self.account.address,
                'nonce': nonce,
                'gas': 2000000,
                'gasPrice': self.w3.eth.gas_price
            })
            
            # Send transaction
            tx_hash = self._sign_and_send_transaction(transaction)
            
            return {
                "success": True,
                "transaction_hash": tx_hash,
                "user_id": user_id
            }
            
        except Exception as e:
            self.logger.error(f"Error updating profile: {str(e)}")
            return {
                "success": False,
                "error": str(e)
            }

    def suspend_user(self, user_id: str) -> Dict[str, Any]:
        """Suspend a user
        
        Args:
            user_id (str): User identifier
            
        Returns:
            Dict[str, Any]: Transaction result
        """
        try:
            # Build transaction
            nonce = self.w3.eth.get_transaction_count(self.account.address)
            
            transaction = self.contract.functions.suspendUser(user_id).build_transaction({
                'from': self.account.address,
                'nonce': nonce,
                'gas': 2000000,
                'gasPrice': self.w3.eth.gas_price
            })
            
            # Send transaction
            tx_hash = self._sign_and_send_transaction(transaction)
            
            return {
                "success": True,
                "transaction_hash": tx_hash,
                "user_id": user_id
            }
            
        except Exception as e:
            self.logger.error(f"Error suspending user: {str(e)}")
            return {
                "success": False,
                "error": str(e)
            }

    def unsuspend_user(self, user_id: str) -> Dict[str, Any]:
        """Unsuspend a user
        
        Args:
            user_id (str): User identifier
            
        Returns:
            Dict[str, Any]: Transaction result
        """
        try:
            # Build transaction
            nonce = self.w3.eth.get_transaction_count(self.account.address)
            
            transaction = self.contract.functions.unsuspendUser(user_id).build_transaction({
                'from': self.account.address,
                'nonce': nonce,
                'gas': 2000000,
                'gasPrice': self.w3.eth.gas_price
            })
            
            # Send transaction
            tx_hash = self._sign_and_send_transaction(transaction)
            
            return {
                "success": True,
                "transaction_hash": tx_hash,
                "user_id": user_id
            }
            
        except Exception as e:
            self.logger.error(f"Error unsuspending user: {str(e)}")
            return {
                "success": False,
                "error": str(e)
            }

    def get_user_profile(self, user_id: str) -> Dict[str, Any]:
        """Get user profile from blockchain
        
        Args:
            user_id (str): User identifier
            
        Returns:
            Dict[str, Any]: User profile
        """
        try:
            # Get profile
            profile = self.contract.functions.getUserProfile(user_id).call()
            
            return {
                "success": True,
                "profile": {
                    "user_id": user_id,
                    "verification_timestamp": profile[0],
                    "last_update": profile[1],
                    "is_suspended": profile[2],
                    "face_hash": profile[3],
                    "voice_hash": profile[4]
                }
            }
            
        except Exception as e:
            self.logger.error(f"Error getting profile: {str(e)}")
            return {
                "success": False,
                "error": str(e)
            }

    def get_all_users(self) -> Dict[str, Any]:
        """Get all registered users
        
        Returns:
            Dict[str, Any]: List of user profiles
        """
        try:
            # Get all users
            users = []
            for i in range(self.contract.functions.totalUsers().call()):
                user_id = self.contract.functions.users(i).call()
                profile = self.contract.functions.getUserProfile(user_id).call()
                users.append({
                    "user_id": user_id,
                    "verification_timestamp": profile[0],
                    "last_update": profile[1],
                    "is_suspended": profile[2],
                    "face_hash": profile[3],
                    "voice_hash": profile[4]
                })
            
            return {
                "success": True,
                "users": users
            }
            
        except Exception as e:
            self.logger.error(f"Error getting all users: {str(e)}")
            return {
                "success": False,
                "error": str(e)
            }
