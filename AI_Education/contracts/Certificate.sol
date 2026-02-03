// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/ICertificate.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";
import "@openzeppelin/contracts/token/ERC721/ERC721.sol";

contract Certificate is ICertificate, Ownable {
    using SafeMath for uint256;

    // Structs
    struct CertificateData {
        uint256 courseId;
        uint256 completionTime;
        uint256 score;
        string metadataURI;
        bool isValid;
    }

    // State variables
    ERC721 public certificateToken;
    mapping(uint256 => CertificateData) public certificates;
    uint256 public certificateCount;
    uint256 public minScoreForCertification;

    // Events
    event CertificateIssued(address indexed recipient, uint256 indexed certificateId, uint256 courseId);
    event CertificateRevoked(uint256 indexed certificateId);

    // Constructor
    constructor(uint256 _minScoreForCertification) {
        minScoreForCertification = _minScoreForCertification;
        certificateToken = new ERC721("Education Certificate", "EDU");
    }

    // Certificate management
    function issueCertificate(
        address _recipient,
        uint256 _courseId,
        uint256 _score,
        string memory _metadataURI
    ) external override onlyOwner {
        require(_score >= minScoreForCertification, "Score below minimum requirement");
        require(_recipient != address(0), "Invalid recipient address");

        certificateCount++;
        uint256 certificateId = certificateCount;

        certificates[certificateId] = CertificateData(
            _courseId,
            block.timestamp,
            _score,
            _metadataURI,
            true
        );

        certificateToken.mint(_recipient, certificateId);
        emit CertificateIssued(_recipient, certificateId, _courseId);
    }

    function revokeCertificate(uint256 _certificateId) external override onlyOwner {
        require(certificates[_certificateId].isValid, "Certificate is already revoked");
        
        certificates[_certificateId].isValid = false;
        emit CertificateRevoked(_certificateId);
    }

    // View functions
    function getCertificate(uint256 _certificateId) external view override returns (CertificateData memory) {
        return certificates[_certificateId];
    }

    function getCertificateOwner(uint256 _certificateId) external view override returns (address) {
        return certificateToken.ownerOf(_certificateId);
    }

    function getCertificatesByOwner(address _owner) external view override returns (uint256[] memory) {
        uint256[] memory ownedCertificates = new uint256[](certificateToken.balanceOf(_owner));
        uint256 counter = 0;

        for (uint256 i = 1; i <= certificateCount; i++) {
            if (certificateToken.ownerOf(i) == _owner) {
                ownedCertificates[counter] = i;
                counter++;
            }
        }

        return ownedCertificates;
    }

    // Owner functions
    function setMinScoreForCertification(uint256 _score) external onlyOwner {
        minScoreForCertification = _score;
    }

    // ERC721 Token functions
    function mint(address _to, uint256 _tokenId) private {
        certificateToken._mint(_to, _tokenId);
    }

    function burn(uint256 _tokenId) external onlyOwner {
        certificateToken._burn(_tokenId);
    }
}
