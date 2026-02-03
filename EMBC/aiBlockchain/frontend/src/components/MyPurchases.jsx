import React, { useState, useEffect } from 'react';
import { ethers } from 'ethers';
import { IPFS_GATEWAY } from '../config';

const MyPurchases = ({ contract, account }) => {
  const [purchases, setPurchases] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [isRating, setIsRating] = useState({});
  const [activeRatings, setActiveRatings] = useState({});
  const [ratings, setRatings] = useState({});
  const [reviews, setReviews] = useState({});

  useEffect(() => {
    if (contract && account) {
      fetchMyPurchases();
    }
  }, [contract, account]);

  const fetchMyPurchases = async () => {
    try {
      setLoading(true);
      setError('');
      
      // Get all purchases and filter by buyer
      const purchaseCount = await contract.purchaseCount();
      const myPurchases = [];
      
      for (let i = 1; i <= purchaseCount; i++) {
        try {
          const purchase = await contract.purchases(i);
          if (purchase.buyer.toLowerCase() === account.toLowerCase()) {
            const product = await contract.products(purchase.productId);
            
            // Get ratings for this product
            const ratingCount = await contract.getProductRatings(purchase.productId);
            let userRating = null;
            let userReview = '';
            
            // Check if user has already rated this product
            for (let j = 0; j < ratingCount.length; j++) {
              if (ratingCount[j].rater.toLowerCase() === account.toLowerCase()) {
                userRating = ratingCount[j].rating;
                userReview = ratingCount[j].review;
                break;
              }
            }
            
            // Calculate average rating
            let avgRating = 0;
            if (ratingCount.length > 0) {
              const total = ratingCount.reduce((sum, r) => sum + parseInt(r.rating), 0);
              avgRating = (total / ratingCount.length).toFixed(1);
            }
            
            myPurchases.push({
              id: i.toString(),
              productId: purchase.productId.toString(),
              timestamp: purchase.timestamp.toString(),
              isSubscribed: purchase.isSubscribed,
              subscriptionEnd: purchase.subscriptionEnd.toString(),
              name: product.name,
              description: product.description,
              price: ethers.utils.formatEther(product.price),
              seller: product.seller,
              aiModelHash: product.aiModelHash,
              datasetHash: product.datasetHash,
              accuracy: product.accuracy.toString(),
              trainingTime: product.trainingTime.toString(),
              userRating,
              userReview,
              avgRating,
              ratingCount: ratingCount.length
            });
          }
        } catch (err) {
          console.error(`Error fetching purchase ${i}:`, err);
        }
      }
      
      setPurchases(myPurchases);
    } catch (err) {
      console.error('Error fetching purchases:', err);
      setError('Failed to load your purchases. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleRateProduct = async (purchaseId, productId, rating, review) => {
    if (!contract || !account) return;
    
    try {
      setIsRating(prev => ({ ...prev, [purchaseId]: true }));
      
      // In a real implementation, you would call the rateProduct function on your contract
      // For now, we'll just simulate a transaction
      // Example: 
      // const tx = await contract.rateProduct(purchaseId, rating, review);
      // await tx.wait();
      
      // Simulate transaction
      await new Promise(resolve => setTimeout(resolve, 2000));
      
      // Update local state
      setPurchases(prev => 
        prev.map(p => 
          p.id === purchaseId 
            ? { 
                ...p, 
                userRating: rating,
                userReview: review,
                avgRating: ((parseFloat(p.avgRating) * p.ratingCount + rating) / (p.ratingCount + 1)).toFixed(1),
                ratingCount: p.ratingCount + 1
              } 
            : p
        )
      );
      
      // Close rating modal
      setActiveRatings(prev => ({ ...prev, [purchaseId]: false }));
    } catch (err) {
      console.error('Error rating product:', err);
    } finally {
      setIsRating(prev => ({ ...prev, [purchaseId]: false }));
    }
  };

  const formatDate = (timestamp) => {
    if (!timestamp) return 'N/A';
    const date = new Date(parseInt(timestamp) * 1000);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
  };

  const formatTimeRemaining = (endTimestamp) => {
    if (!endTimestamp || endTimestamp === '0') return 'N/A';
    
    const now = Math.floor(Date.now() / 1000);
    const end = parseInt(endTimestamp);
    
    if (end < now) return 'Expired';
    
    const diff = end - now;
    const days = Math.floor(diff / (60 * 60 * 24));
    const hours = Math.floor((diff % (60 * 60 * 24)) / (60 * 60));
    const minutes = Math.floor((diff % (60 * 60)) / 60);
    
    if (days > 0) return `${days}d ${hours}h remaining`;
    if (hours > 0) return `${hours}h ${minutes}m remaining`;
    return `${minutes}m remaining`;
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

  if (purchases.length === 0) {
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
            d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z"
          />
        </svg>
        <h3 className="mt-2 text-sm font-medium text-gray-900">No purchases yet</h3>
        <p className="mt-1 text-sm text-gray-500">Your purchased AI models will appear here.</p>
        <div className="mt-6">
          <a
            href="/"
            className="inline-flex items-center px-4 py-2 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
          >
            <svg className="-ml-1 mr-2 h-5 w-5" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
              <path fillRule="evenodd" d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z" clipRule="evenodd" />
            </svg>
            Browse AI Models
          </a>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      <div className="bg-white shadow overflow-hidden sm:rounded-lg">
        <div className="px-4 py-5 sm:px-6">
          <h3 className="text-lg leading-6 font-medium text-gray-900">My AI Models</h3>
          <p className="mt-1 max-w-2xl text-sm text-gray-500">Your purchased AI models and subscriptions</p>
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
                    Purchase Date
                  </th>
                  <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Status
                  </th>
                  <th scope="col" className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Your Rating
                  </th>
                  <th scope="col" className="relative px-6 py-3">
                    <span className="sr-only">Actions</span>
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {purchases.map((purchase) => (
                  <tr key={purchase.id}>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center">
                        <div className="flex-shrink-0 h-10 w-10 flex items-center justify-center rounded-md bg-indigo-100 text-indigo-600">
                          <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
                          </svg>
                        </div>
                        <div className="ml-4">
                          <div className="text-sm font-medium text-gray-900">{purchase.name}</div>
                          <div className="text-sm text-gray-500">Accuracy: {purchase.accuracy}%</div>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm text-gray-900">{formatDate(purchase.timestamp)}</div>
                      {purchase.isSubscribed && (
                        <div className="text-xs text-gray-500">
                          {formatTimeRemaining(purchase.subscriptionEnd)}
                        </div>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                        purchase.isSubscribed 
                          ? (purchase.subscriptionEnd && parseInt(purchase.subscriptionEnd) < Math.floor(Date.now() / 1000) 
                              ? 'bg-red-100 text-red-800' 
                              : 'bg-green-100 text-green-800')
                          : 'bg-blue-100 text-blue-800'
                      }`}>
                        {purchase.isSubscribed 
                          ? (purchase.subscriptionEnd && parseInt(purchase.subscriptionEnd) < Math.floor(Date.now() / 1000) 
                              ? 'Subscription Expired' 
                              : 'Active Subscription')
                          : 'One-time Purchase'}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      {purchase.userRating ? (
                        <div className="flex items-center">
                          {[1, 2, 3, 4, 5].map((star) => (
                            <svg
                              key={star}
                              className={`h-5 w-5 ${star <= purchase.userRating ? 'text-yellow-400' : 'text-gray-300'}`}
                              fill="currentColor"
                              viewBox="0 0 20 20"
                            >
                              <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
                            </svg>
                          ))}
                        </div>
                      ) : (
                        <button
                          onClick={() => setActiveRatings(prev => ({ ...prev, [purchase.id]: true }))}
                          className="text-sm text-indigo-600 hover:text-indigo-900"
                        >
                          Rate this model
                        </button>
                      )}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <a
                        href={`${IPFS_GATEWAY}${purchase.aiModelHash}`}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="text-indigo-600 hover:text-indigo-900 mr-3"
                      >
                        Download
                      </a>
                      {purchase.datasetHash && (
                        <a
                          href={`${IPFS_GATEWAY}${purchase.datasetHash}`}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="text-indigo-600 hover:text-indigo-900"
                        >
                          Dataset
                        </a>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Rating Modal */}
      {Object.entries(activeRatings)
        .filter(([_, isActive]) => isActive)
        .map(([purchaseId]) => {
          const purchase = purchases.find(p => p.id === purchaseId);
          if (!purchase) return null;
          
          const currentRating = ratings[purchaseId] || 0;
          const currentReview = reviews[purchaseId] || '';
          
          return (
            <div key={purchaseId} className="fixed z-10 inset-0 overflow-y-auto">
              <div className="flex items-center justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
                <div className="fixed inset-0 transition-opacity" aria-hidden="true">
                  <div className="absolute inset-0 bg-gray-500 opacity-75"></div>
                </div>

                <span className="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>
                
                <div className="inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
                  <div>
                    <div className="mx-auto flex items-center justify-center h-12 w-12 rounded-full bg-green-100">
                      <svg className="h-6 w-6 text-green-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z" />
                      </svg>
                    </div>
                    <div className="mt-3 text-center sm:mt-5">
                      <h3 className="text-lg leading-6 font-medium text-gray-900">
                        Rate {purchase.name}
                      </h3>
                      <div className="mt-2">
                        <div className="flex justify-center my-4">
                          {[1, 2, 3, 4, 5].map((star) => (
                            <button
                              key={star}
                              type="button"
                              onClick={() => setRatings(prev => ({ ...prev, [purchaseId]: star }))}
                              className="text-3xl focus:outline-none"
                            >
                              {star <= currentRating ? '★' : '☆'}
                            </button>
                          ))}
                        </div>
                        <div className="mt-4">
                          <label htmlFor="review" className="block text-sm font-medium text-gray-700 text-left mb-1">
                            Write a review (optional)
                          </label>
                          <textarea
                            id="review"
                            name="review"
                            rows={3}
                            value={currentReview}
                            onChange={(e) => setReviews(prev => ({ ...prev, [purchaseId]: e.target.value }))}
                            className="shadow-sm focus:ring-indigo-500 focus:border-indigo-500 block w-full sm:text-sm border border-gray-300 rounded-md"
                            placeholder="Share your experience with this AI model..."
                          />
                        </div>
                      </div>
                    </div>
                  </div>
                  <div className="mt-5 sm:mt-6 sm:grid sm:grid-cols-2 sm:gap-3 sm:grid-flow-row-dense">
                    <button
                      type="button"
                      onClick={() => handleRateProduct(purchaseId, purchase.productId, currentRating, currentReview)}
                      disabled={currentRating === 0 || isRating[purchaseId]}
                      className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-indigo-600 text-base font-medium text-white hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:col-start-2 sm:text-sm disabled:opacity-50 disabled:cursor-not-allowed"
                    >
                      {isRating[purchaseId] ? 'Submitting...' : 'Submit Rating'}
                    </button>
                    <button
                      type="button"
                      onClick={() => setActiveRatings(prev => ({ ...prev, [purchaseId]: false }))}
                      className="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:mt-0 sm:col-start-1 sm:text-sm"
                    >
                      Cancel
                    </button>
                  </div>
                </div>
              </div>
            </div>
          );
        })}
    </div>
  );
};

export default MyPurchases;
