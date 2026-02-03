pragma solidity ^0.8.0;

import "@openzeppelin/contracts/access/Ownable.sol";
import "@openzeppelin/contracts/utils/Strings.sol";

contract IdentityVerification is Ownable {
    using Strings for uint256;

    // Struct to store user profile information
    struct UserProfile {
        bool isVerified;
        uint256 verificationTimestamp;
        bytes32 faceHash;
        bytes32 voiceHash;
        string metadataURI; // IPFS hash for additional user data
    }

    // Events
    event UserRegistered(address indexed user, uint256 timestamp);
    event UserVerified(address indexed user, uint256 timestamp);
    event FaceHashUpdated(address indexed user, bytes32 faceHash);
    event VoiceHashUpdated(address indexed user, bytes32 voiceHash);
    event MetadataUpdated(address indexed user, string metadataURI);

    // Mapping of user addresses to their profiles
    mapping(address => UserProfile) public userProfiles;

    // Mapping of face hashes to user addresses (for uniqueness)
    mapping(bytes32 => address) public faceHashes;

    // Mapping of voice hashes to user addresses (for uniqueness)
    mapping(bytes32 => address) public voiceHashes;

    // Modifier to check if user is registered
    modifier onlyRegistered() {
        require(userProfiles[msg.sender].verificationTimestamp > 0, "User not registered");
        _;
    }

    // Modifier to check if user is verified
    modifier onlyVerified() {
        require(userProfiles[msg.sender].isVerified, "User not verified");
        _;
    }

    // Register a new user
    function registerUser(
        bytes32 _faceHash,
        bytes32 _voiceHash,
        string memory _metadataURI
    ) external {
        require(userProfiles[msg.sender].verificationTimestamp == 0, "User already registered");
        require(_faceHash != bytes32(0), "Invalid face hash");
        require(_voiceHash != bytes32(0), "Invalid voice hash");
        require(faceHashes[_faceHash] == address(0), "Face hash already registered");
        require(voiceHashes[_voiceHash] == address(0), "Voice hash already registered");

        // Create user profile
        userProfiles[msg.sender] = UserProfile({
            isVerified: false,
            verificationTimestamp: block.timestamp,
            faceHash: _faceHash,
            voiceHash: _voiceHash,
            metadataURI: _metadataURI
        });

        // Update hash mappings
        faceHashes[_faceHash] = msg.sender;
        voiceHashes[_voiceHash] = msg.sender;

        emit UserRegistered(msg.sender, block.timestamp);
    }

    // Verify user's identity
    function verifyUser(
        bytes32 _faceHash,
        bytes32 _voiceHash
    ) external onlyRegistered {
        require(_faceHash != bytes32(0), "Invalid face hash");
        require(_voiceHash != bytes32(0), "Invalid voice hash");
        require(userProfiles[msg.sender].faceHash == _faceHash, "Face verification failed");
        require(userProfiles[msg.sender].voiceHash == _voiceHash, "Voice verification failed");

        // Update user verification status
        userProfiles[msg.sender].isVerified = true;
        emit UserVerified(msg.sender, block.timestamp);
    }

    // Update face hash (only by owner)
    function updateFaceHash(
        address user,
        bytes32 newFaceHash
    ) external onlyOwner {
        require(userProfiles[user].verificationTimestamp > 0, "User not registered");
        require(newFaceHash != bytes32(0), "Invalid face hash");
        require(faceHashes[newFaceHash] == address(0), "Face hash already registered");

        // Update mappings
        faceHashes[userProfiles[user].faceHash] = address(0);
        faceHashes[newFaceHash] = user;
        userProfiles[user].faceHash = newFaceHash;

        emit FaceHashUpdated(user, newFaceHash);
    }

    // Update voice hash (only by owner)
    function updateVoiceHash(
        address user,
        bytes32 newVoiceHash
    ) external onlyOwner {
        require(userProfiles[user].verificationTimestamp > 0, "User not registered");
        require(newVoiceHash != bytes32(0), "Invalid voice hash");
        require(voiceHashes[newVoiceHash] == address(0), "Voice hash already registered");

        // Update mappings
        voiceHashes[userProfiles[user].voiceHash] = address(0);
        voiceHashes[newVoiceHash] = user;
        userProfiles[user].voiceHash = newVoiceHash;

        emit VoiceHashUpdated(user, newVoiceHash);
    }

    // Update metadata URI (only by owner)
    function updateMetadataURI(
        address user,
        string memory newMetadataURI
    ) external onlyOwner {
        require(userProfiles[user].verificationTimestamp > 0, "User not registered");
        userProfiles[user].metadataURI = newMetadataURI;
        emit MetadataUpdated(user, newMetadataURI);
    }

    // Get user profile
    function getUserProfile(address user) external view returns (UserProfile memory) {
        return userProfiles[user];
    }

    // Check if user is verified
    function isVerified(address user) external view returns (bool) {
        return userProfiles[user].isVerified;
    }

    // Get verification timestamp
    function getVerificationTimestamp(address user) external view returns (uint256) {
        return userProfiles[user].verificationTimestamp;
    }

    // Get face hash
    function getFaceHash(address user) external view returns (bytes32) {
        return userProfiles[user].faceHash;
    }

    // Get voice hash
    function getVoiceHash(address user) external view returns (bytes32) {
        return userProfiles[user].voiceHash;
    }

    // Get metadata URI
    function getMetadataURI(address user) external view returns (string memory) {
        return userProfiles[user].metadataURI;
    }
}
