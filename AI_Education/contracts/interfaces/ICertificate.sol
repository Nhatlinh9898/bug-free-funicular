// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface ICertificate {
    // Certificate management
    function issueCertificate(
        address _recipient,
        uint256 _courseId,
        uint256 _score,
        string memory _metadataURI
    ) external;

    function revokeCertificate(uint256 _certificateId) external;

    // View functions
    function getCertificate(uint256 _certificateId) external view returns (uint256, uint256, uint256, string memory, bool);
    function getCertificateOwner(uint256 _certificateId) external view returns (address);
    function getCertificatesByOwner(address _owner) external view returns (uint256[] memory);
}
