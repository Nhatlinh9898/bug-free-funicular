// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "@openzeppelin/contracts/access/Ownable.sol";
import "@openzeppelin/contracts/utils/Counters.sol";

contract AIAttachment is Ownable {
    using Counters for Counters.Counter;
    
    struct Attachment {
        uint256 id;
        string name;
        string fileHash;
        string fileType;
        uint256 fileSize;
        address uploader;
        uint256 uploadTime;
        string metadataURI;
    }
    
    mapping(uint256 => Attachment) private _attachments;
    mapping(string => bool) private _hashes;
    Counters.Counter private _attachmentIds;
    
    event AttachmentUploaded(
        uint256 indexed id,
        string name,
        string fileHash,
        address indexed uploader,
        uint256 uploadTime
    );
    
    function uploadAttachment(
        string memory name,
        string memory fileHash,
        string memory fileType,
        uint256 fileSize,
        string memory metadataURI
    ) external returns (uint256) {
        require(bytes(fileHash).length > 0, "File hash cannot be empty");
        require(!_hashes[fileHash], "File with this hash already exists");
        
        _attachmentIds.increment();
        uint256 newAttachmentId = _attachmentIds.current();
        
        _attachments[newAttachmentId] = Attachment({
            id: newAttachmentId,
            name: name,
            fileHash: fileHash,
            fileType: fileType,
            fileSize: fileSize,
            uploader: msg.sender,
            uploadTime: block.timestamp,
            metadataURI: metadataURI
        });
        
        _hashes[fileHash] = true;
        
        emit AttachmentUploaded(
            newAttachmentId,
            name,
            fileHash,
            msg.sender,
            block.timestamp
        );
        
        return newAttachmentId;
    }
    
    function getAttachment(uint256 id) external view returns (
        string memory name,
        string memory fileHash,
        string memory fileType,
        uint256 fileSize,
        address uploader,
        uint256 uploadTime,
        string memory metadataURI
    ) {
        Attachment memory attachment = _attachments[id];
        require(attachment.uploader != address(0), "Attachment does not exist");
        
        return (
            attachment.name,
            attachment.fileHash,
            attachment.fileType,
            attachment.fileSize,
            attachment.uploader,
            attachment.uploadTime,
            attachment.metadataURI
        );
    }
    
    function getAttachmentCount() external view returns (uint256) {
        return _attachmentIds.current();
    }
}
