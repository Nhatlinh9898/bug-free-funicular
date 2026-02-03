pragma solidity ^0.8.0;

contract IdentityVerification {
    // Structure to store user profile information
    struct UserProfile {
        string name;
        string[] faceHashes;  // Array of face hashes for multiple images
        bool verified;
        uint timestamp;
    }

    // Mapping of Ethereum addresses to user profiles
    mapping(address => UserProfile) public userProfiles;
    
    // Mapping of face hashes to addresses (for lookup)
    mapping(string => address) public faceHashes;
    
    // Events for tracking identity operations
    event UserRegistered(address indexed user, string name, uint timestamp);
    event UserVerified(address indexed user, bool verified, uint timestamp);
    event FaceAdded(address indexed user, string faceHash, uint timestamp);

    // Modifier to check if user is verified
    modifier onlyVerified() {
        require(userProfiles[msg.sender].verified, "User not verified");
        _;
    }

    // Register a new user
    function registerUser(string memory _name) public {
        require(bytes(_name).length > 0, "Name cannot be empty");
        require(userProfiles[msg.sender].timestamp == 0, "User already registered");

        userProfiles[msg.sender] = UserProfile({
            name: _name,
            faceHashes: new string[](0),
            verified: false,
            timestamp: block.timestamp
        });

        emit UserRegistered(msg.sender, _name, block.timestamp);
    }

    // Add a face hash for a user
    function addFaceHash(string memory _faceHash) public {
        require(bytes(_faceHash).length > 0, "Face hash cannot be empty");
        require(userProfiles[msg.sender].timestamp > 0, "User not registered");
        require(faceHashes[_faceHash] == address(0), "Face hash already exists");

        // Add face hash to user's profile
        userProfiles[msg.sender].faceHashes.push(_faceHash);
        
        // Map face hash to user's address
        faceHashes[_faceHash] = msg.sender;

        emit FaceAdded(msg.sender, _faceHash, block.timestamp);
    }

    // Verify a user's identity
    function verifyIdentity(string memory _faceHash) public returns (bool) {
        require(bytes(_faceHash).length > 0, "Face hash cannot be empty");
        
        // Get user address from face hash
        address user = faceHashes[_faceHash];
        
        // If user exists and has verified profile
        if (user != address(0) && userProfiles[user].verified) {
            userProfiles[user].timestamp = block.timestamp;
            emit UserVerified(user, true, block.timestamp);
            return true;
        }
        
        return false;
    }

    // Admin function to verify a user's profile
    function verifyUserProfile(address _user) public onlyOwner {
        require(_user != address(0), "Invalid address");
        require(userProfiles[_user].timestamp > 0, "User not registered");
        
        userProfiles[_user].verified = true;
        emit UserVerified(_user, true, block.timestamp);
    }

    // Get user profile information
    function getUserProfile(address _user) public view returns (string memory, bool, uint) {
        UserProfile storage profile = userProfiles[_user];
        return (profile.name, profile.verified, profile.timestamp);
    }

    // Get number of face hashes for a user
    function getFaceHashCount(address _user) public view returns (uint) {
        return userProfiles[_user].faceHashes.length;
    }

    // Get face hash at specific index
    function getFaceHash(address _user, uint _index) public view returns (string memory) {
        require(_index < userProfiles[_user].faceHashes.length, "Index out of bounds");
        return userProfiles[_user].faceHashes[_index];
    }
}
