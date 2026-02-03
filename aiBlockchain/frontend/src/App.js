import React, { useState, useEffect } from 'react';
import { useWeb3React } from '@web3-react/core';
import { ethers } from 'ethers';
import MarketplaceABI from './contracts/AIMarketplace.json';
import Navbar from './components/Navbar';
import ProductList from './components/ProductList';
import CreateProduct from './components/CreateProduct';
import MyProducts from './components/MyProducts';
import MyPurchases from './components/MyPurchases';
import { CONTRACT_ADDRESS } from './config';
import './App.css';

function App() {
  const { active, account, library, activate, deactivate } = useWeb3React();
  const [contract, setContract] = useState(null);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('browse');
  const [balance, setBalance] = useState('0');

  // Initialize contract
  useEffect(() => {
    if (active && library) {
      const signer = library.getSigner();
      const marketplace = new ethers.Contract(
        CONTRACT_ADDRESS,
        MarketplaceABI,
        signer
      );
      setContract(marketplace);
      fetchBalance();
    }
  }, [active, library]);

  // Fetch products when contract is initialized
  useEffect(() => {
    if (contract) {
      fetchProducts();
    }
  }, [contract]);

  const fetchBalance = async () => {
    if (account && library) {
      const balance = await library.getBalance(account);
      setBalance(ethers.utils.formatEther(balance));
    }
  };

  const fetchProducts = async () => {
    try {
      setLoading(true);
      const productCount = await contract.productCount();
      const products = [];

      for (let i = 1; i <= productCount; i++) {
        const product = await contract.products(i);
        if (product.id.toString() !== '0' && !product.sold) {
          products.push({
            id: product.id.toString(),
            name: product.name,
            description: product.description,
            price: ethers.utils.formatEther(product.price),
            seller: product.seller,
            aiModelHash: product.aiModelHash,
            datasetHash: product.datasetHash,
            accuracy: product.accuracy.toString(),
            trainingTime: product.trainingTime.toString(),
          });
        }
      }

      setProducts(products);
    } catch (error) {
      console.error('Error fetching products:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateProduct = async (productData) => {
    try {
      const { name, description, price, aiModelHash, datasetHash, accuracy, trainingTime } = productData;
      const tx = await contract.createProduct(
        name,
        description,
        ethers.utils.parseEther(price),
        aiModelHash,
        datasetHash,
        accuracy,
        trainingTime
      );
      await tx.wait();
      await fetchProducts();
      return true;
    } catch (error) {
      console.error('Error creating product:', error);
      return false;
    }
  };

  const handlePurchase = async (productId, price, isSubscription, months = 1) => {
    try {
      const tx = await contract.purchaseProduct(
        productId,
        isSubscription,
        isSubscription ? months : 0,
        { value: ethers.utils.parseEther((price * (isSubscription ? months : 1)).toString()) }
      );
      await tx.wait();
      await fetchProducts();
      return true;
    } catch (error) {
      console.error('Error purchasing product:', error);
      return false;
    }
  };

  const renderTabContent = () => {
    switch (activeTab) {
      case 'browse':
        return <ProductList products={products} loading={loading} onPurchase={handlePurchase} />;
      case 'create':
        return <CreateProduct onCreate={handleCreateProduct} />;
      case 'my-products':
        return <MyProducts contract={contract} account={account} />;
      case 'my-purchases':
        return <MyPurchases contract={contract} account={account} />;
      default:
        return <ProductList products={products} loading={loading} onPurchase={handlePurchase} />;
    }
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <Navbar 
        active={active} 
        account={account} 
        balance={balance}
        onConnect={() => activate('injected')}
        onDisconnect={deactivate}
        activeTab={activeTab}
        onTabChange={setActiveTab}
      />
      
      <main className="container mx-auto px-4 py-8">
        {renderTabContent()}
      </main>
      
      <footer className="bg-white shadow-inner py-6 mt-12">
        <div className="container mx-auto px-4 text-center text-gray-600">
          <p>© {new Date().getFullYear()} AI Blockchain Marketplace. All rights reserved.</p>
          <p className="text-sm mt-2">Built with ❤️ using Ethereum & IPFS</p>
        </div>
      </footer>
    </div>
  );
}

export default App;
