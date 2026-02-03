import React, { useState, useEffect } from 'react';
import { ethers } from 'ethers';
import { IPFS_GATEWAY } from '../config';

const MyProducts = ({ contract, account }) => {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [isWithdrawing, setIsWithdrawing] = useState({});
  const [withdrawAmount, setWithdrawAmount] = useState('');
  const [showWithdrawModal, setShowWithdrawModal] = useState(false);
  const [earnings, setEarnings] = useState(0);

  useEffect(() => {
    if (contract && account) {
      fetchMyProducts();
      fetchEarnings();
    }
  }, [contract, account]);

  const fetchMyProducts = async () => {
    try {
      setLoading(true);
      setError('');
      
      // Get all products and filter by seller
      const productCount = await contract.productCount();
      const myProducts = [];
      
      for (let i = 1; i <= productCount; i++) {
        try {
          const product = await contract.products(i);
          if (product.seller.toLowerCase() === account.toLowerCase()) {
            // Get purchase count for this product
            const purchaseCount = await contract.purchaseCount();
            let sales = 0;
            
            for (let j = 1; j <= purchaseCount; j++) {
              const purchase = await contract.purchases(j);
              if (purchase.productId.toString() === product.id.toString()) {
                sales++;
              }
            }
            
            myProducts.push({
              id: product.id.toString(),
              name: product.name,
              description: product.description,
              price: ethers.utils.formatEther(product.price),
              seller: product.seller,
              sold: product.sold,
              aiModelHash: product.aiModelHash,
              datasetHash: product.datasetHash,
              accuracy: product.accuracy.toString(),
              trainingTime: product.trainingTime.toString(),
              sales: sales,
              totalEarnings: (parseFloat(ethers.utils.formatEther(product.price)) * sales).toFixed(4)
            });
          }
        } catch (err) {
          console.error(`Error fetching product ${i}:`, err);
        }
      }
      
      setProducts(myProducts);
    } catch (err) {
      console.error('Error fetching products:', err);
      setError('Failed to load your products. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const fetchEarnings = async () => {
    try {
      if (!contract || !account) return;
      
      const balance = await contract.provider.getBalance(account);
      setEarnings(parseFloat(ethers.utils.formatEther(balance)).toFixed(4));
    } catch (err) {
      console.error('Error fetching earnings:', err);
    }
  };

  const handleWithdraw = async () => {
    if (!contract || !account) return;
    
    try {
      setIsWithdrawing(prev => ({ ...prev, [account]: true }));
      
      // In a real implementation, you would call a withdraw function on your contract
      // For now, we'll just simulate a transaction
      await new Promise(resolve => setTimeout(resolve, 2000));
      
      // Refresh earnings after withdrawal
      await fetchEarnings();
      setShowWithdrawModal(false);
      setWithdrawAmount('');
    } catch (err) {
      console.error('Error withdrawing funds:', err);
    } finally {
      setIsWithdrawing(prev => ({ ...prev, [account]: false }));
    }
  };

  const handleDisableProduct = async (productId) => {
    if (!contract) return;
    
    try {
      setIsWithdrawing(prev => ({ ...prev, [productId]: true }));
      
      // In a real implementation, you would call a function to disable the product
      // For example: const tx = await contract.disableProduct(productId);
      // await tx.wait();
      
      // Simulate transaction
      await new Promise(resolve => setTimeout(resolve, 2000));
      
      // Refresh product list
      await fetchMyProducts();
    } catch (err) {
      console.error('Error disabling product:', err);
    } finally {
      setIsWithdrawing(prev => ({ ...prev, [productId]: false }));
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-red-50 border-l-4 border-red-400 p-4">
        <div className="flex">
          <div className="flex-shrink-0">
            <svg className="h-5 w-5 text-red-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
              <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
            </svg>
          </div>
          <div className="ml-3">
            <p className="text-sm text-red-700">{error}</p>
          </div>
        </div>
      </div>
    );
  }

  if (products.length === 0) {
    return (
      <div className="text-center py-12">
        <svg
          className="mx-auto h-12 w-12 text-gray-400"
          fill="none"
          viewBox="0 0 24 24"
          stroke="currentColor"
        >
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeWidth={1}
            d="M4 7v10c0 1.1.9 2 2 2h12a2 2 0 002-2V7a2 2 0 00-2-2H6a2 2 0 00-2 2z"
          />
        </svg>
        <h3 className="mt-2 text-sm font-medium text-gray-900">No models listed</h3>
        <p className="mt-1 text-sm text-gray-500">You haven't listed any AI models yet.</p>
        <div className="mt-6">
          <a
            href="/create"
            className="inline-flex items-center px-4 py-2 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
          >
            <svg className="-ml-1 mr-2 h-5 w-5" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
              <path fillRule="evenodd" d="M10 5a1 1 0 011 1v3h3a1 1 0 110 2h-3v3a1 1 0 11-2 0v-3H6a1 1 0 110-2h3V6a1 1 0 011-1z" clipRule="evenodd" />
            </svg>
            New Model
          </a>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      {/* Earnings Summary */}
      <div className="bg-white shadow overflow-hidden sm:rounded-lg">
        <div className="px-4 py-5 sm:px-6 flex justify-between items-center">
          <div>
            <h3 className="text-lg leading-6 font-medium text-gray-900">Earnings Summary</h3>
            <p className="mt-1 max-w-2xl text-sm text-gray-500">Your total earnings and available balance</p>
          </div>
          <div className="flex items-center space-x-4">
            <div className="text-right">
              <p className="text-sm font-medium text-gray-500">Available Balance</p>
              <p className="text-2xl font-bold text-gray-900">{earnings} ETH</p>
            </div>
            <button
              onClick={() => setShowWithdrawModal(true)}
              className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
            >
              Withdraw
            </button>
          </div>
        </div>
      </div>

      {/* Products List */}
      <div className="bg-white shadow overflow-hidden sm:rounded-lg">
        <div className="px-4 py-5 sm:px-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900">My AI Models</h3>
          <p className="mt-1 max-w-2xl text-sm text-gray-500">Manage your listed AI models and view their performance</p>
        </div>
        
        <div className="border-t border-gray-200">
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Model
                  </th>
                  <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Price
                  </th>
                  <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Sales
                  </th>
                  <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Earnings
                  </th>
                  <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Status
                  </th>
                  <th scope="col" className="relative px-6 py-3">
                    <span className="sr-only">Actions</span>
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {products.map((product) => (
                  <tr key={product.id}>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center">
                        <div className="flex-shrink-0 h-10 w-10 flex items-center justify-center rounded-md bg-indigo-100 text-indigo-600">
                          <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
                          </svg>
                        </div>
                        <div className="ml-4">
                          <div className="text-sm font-medium text-gray-900">{product.name}</div>
                          <div className="text-sm text-gray-500">Accuracy: {product.accuracy}%</div>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm text-gray-900">{product.price} ETH</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm text-gray-900">{product.sales}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm text-gray-900">{product.totalEarnings} ETH</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${product.sold ? 'bg-red-100 text-red-800' : 'bg-green-100 text-green-800'}`}>
                        {product.sold ? 'Disabled' : 'Active'}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <button
                        onClick={() => handleDisableProduct(product.id)}
                        disabled={product.sold || isWithdrawing[product.id]}
                        className={`mr-2 text-${product.sold ? 'gray' : 'indigo'}-600 hover:text-${product.sold ? 'gray' : 'indigo'}-900`}
                      >
                        {isWithdrawing[product.id] ? 'Processing...' : (product.sold ? 'Disabled' : 'Disable')}
                      </button>
                      <a
                        href={`${IPFS_GATEWAY}${product.aiModelHash}`}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="text-indigo-600 hover:text-indigo-900"
                      >
                        View
                      </a>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Withdraw Modal */}
      {showWithdrawModal && (
        <div className="fixed z-10 inset-0 overflow-y-auto">
          <div className="flex items-center justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
            <div className="fixed inset-0 transition-opacity" aria-hidden="true">
              <div className="absolute inset-0 bg-gray-500 opacity-75"></div>
            </div>

            <span className="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>
            
            <div className="inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
              <div>
                <div className="mx-auto flex items-center justify-center h-12 w-12 rounded-full bg-green-100">
                  <svg className="h-6 w-6 text-green-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                </div>
                <div className="mt-3 text-center sm:mt-5">
                  <h3 className="text-lg leading-6 font-medium text-gray-900">
                    Withdraw Earnings
                  </h3>
                  <div className="mt-2">
                    <p className="text-sm text-gray-500">
                      Enter the amount you want to withdraw to your wallet.
                    </p>
                    <div className="mt-4">
                      <label htmlFor="withdraw-amount" className="block text-sm font-medium text-gray-700 text-left mb-1">
                        Amount (ETH)
                      </label>
                      <input
                        type="number"
                        name="withdraw-amount"
                        id="withdraw-amount"
                        step="0.0001"
                        min="0"
                        max={earnings}
                        value={withdrawAmount}
                        onChange={(e) => setWithdrawAmount(e.target.value)}
                        className="shadow-sm focus:ring-indigo-500 focus:border-indigo-500 block w-full sm:text-sm border-gray-300 rounded-md"
                        placeholder="0.00"
                      />
                      <p className="mt-1 text-xs text-gray-500 text-right">
                        Available: {earnings} ETH
                      </p>
                    </div>
                  </div>
                </div>
              </div>
              <div className="mt-5 sm:mt-6 sm:grid sm:grid-cols-2 sm:gap-3 sm:grid-flow-row-dense">
                <button
                  type="button"
                  onClick={handleWithdraw}
                  disabled={!withdrawAmount || parseFloat(withdrawAmount) <= 0 || parseFloat(withdrawAmount) > parseFloat(earnings) || isWithdrawing[account]}
                  className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-indigo-600 text-base font-medium text-white hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:col-start-2 sm:text-sm disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {isWithdrawing[account] ? 'Processing...' : 'Withdraw'}
                </button>
                <button
                  type="button"
                  onClick={() => setShowWithdrawModal(false)}
                  className="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:mt-0 sm:col-start-1 sm:text-sm"
                >
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default MyProducts;
