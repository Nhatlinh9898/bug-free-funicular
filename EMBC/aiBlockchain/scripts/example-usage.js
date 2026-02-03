const BlockchainManager = require('../utils/BlockchainManager');
const path = require('path');
require('dotenv').config({ path: path.resolve(__dirname, '../.env') });

async function main() {
  try {
    // Khởi tạo BlockchainManager với mạng localhost
    const network = process.env.NETWORK || 'localhost';
    const blockchain = new BlockchainManager(network);
    
    console.log('🚀 Starting example usage...');
    
    // Khởi tạo kết nối
    await blockchain.initialize();
    
    // Lấy địa chỉ tài khoản hiện tại
    const signerAddress = await blockchain.signer.getAddress();
    console.log(`👤 Current account: ${signerAddress}`);
    
    // Triển khai hợp đồng AIFungibleToken nếu chưa có
    let tokenAddress = blockchain.contractAddresses['AIFungibleToken'];
    if (!tokenAddress) {
      console.log('ℹ️  AIFungibleToken not found, deploying...');
      const token = await blockchain.deployContract('AIFungibleToken', ['AI Service Token', 'AIST']);
      tokenAddress = token.address;
    }
    
    // Lấy instance của AIFungibleToken
    const token = await blockchain.getContract('AIFungibleToken');
    
    // Kiểm tra số dư token
    const balance = await token.balanceOf(signerAddress);
    console.log(`💰 Token balance: ${ethers.utils.formatEther(balance)} AIST`);
    
    // Triển khai AIAttachment nếu chưa có
    if (!blockchain.contractAddresses['AIAttachment']) {
      console.log('ℹ️  AIAttachment not found, deploying...');
      await blockchain.deployContract('AIAttachment');
    }
    
    // Lấy instance của AIAttachment
    const attachment = await blockchain.getContract('AIAttachment');
    
    // Tải lên một tệp đính kèm mẫu
    console.log('📎 Uploading sample attachment...');
    const tx = await attachment.uploadAttachment(
      'Sample Document',
      'QmXoypizjW3WknFiJnKLwHCnL72vedxjQkDDP1mXWo6uco',
      'text/plain',
      1024,
      'ipfs://QmXoypizjW3WknFiJnKLwHCnL72vedxjQkDDP1mXWo6uco'
    );
    
    const receipt = await tx.wait();
    console.log(`✅ Attachment uploaded! Transaction hash: ${receipt.transactionHash}`);
    
    // Lấy thông tin tệp đính kèm vừa tải lên
    const attachmentId = 1; // ID của tệp đính kèm vừa tạo
    const attachmentInfo = await attachment.getAttachment(attachmentId);
    console.log('📄 Attachment info:', {
      name: attachmentInfo.name,
      fileHash: attachmentInfo.fileHash,
      fileType: attachmentInfo.fileType,
      fileSize: attachmentInfo.fileSize.toString(),
      uploader: attachmentInfo.uploader,
      uploadTime: new Date(attachmentInfo.uploadTime * 1000).toISOString()
    });
    
    console.log('\n✨ Example completed successfully!');
    
  } catch (error) {
    console.error('❌ Error in example:', error);
    process.exit(1);
  }
}

// Chạy ví dụ
main()
  .then(() => process.exit(0))
  .catch((error) => {
    console.error(error);
    process.exit(1);
  });
