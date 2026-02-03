import React, { useState } from 'react';
import { useDropzone } from 'react-dropzone';
import { IPFS_GATEWAY } from '../config';

const CreateProduct = ({ onCreate }) => {
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    price: '',
    aiModelHash: '',
    datasetHash: '',
    accuracy: '',
    trainingTime: '',
  });
  const [isUploading, setIsUploading] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(0);
  const [uploadError, setUploadError] = useState('');
  const [activeTab, setActiveTab] = useState('model');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const onDrop = async (acceptedFiles, field) => {
    if (acceptedFiles.length === 0) return;
    
    const file = acceptedFiles[0];
    const formData = new FormData();
    formData.append('file', file);
    
    setIsUploading(true);
    setUploadProgress(0);
    setUploadError('');
    
    try {
      // This is a mock implementation. In a real app, you would upload to IPFS via a service like Pinata, Infura, or your own IPFS node
      // Example with Pinata:
      // const response = await pinFileToIPFS(file, {
      //   onUploadProgress: (progressEvent) => {
      //     const progress = Math.round((progressEvent.loaded * 100) / progressEvent.total);
      //     setUploadProgress(progress);
      //   }
      // });
      
      // Simulate upload progress
      const progressInterval = setInterval(() => {
        setUploadProgress(prev => {
          const newProgress = prev + 10;
          if (newProgress >= 90) clearInterval(progressInterval);
          return newProgress;
        });
      }, 200);
      
      // Simulate API call
      await new Promise(resolve => setTimeout(resolve, 2000));
      clearInterval(progressInterval);
      
      // Mock IPFS hash - in a real app, this would come from the IPFS service
      const mockHash = `QmXoypizjW3WknFiJnKLwHCnL72vedxjQkDDP1mXWo6${Math.random().toString(36).substring(2, 10)}`;
      
      setFormData(prev => ({
        ...prev,
        [field === 'model' ? 'aiModelHash' : 'datasetHash']: mockHash
      }));
      
      setUploadProgress(100);
    } catch (error) {
      console.error('Upload error:', error);
      setUploadError(`Failed to upload ${field}. Please try again.`);
    } finally {
      setIsUploading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!formData.name || !formData.description || !formData.price || !formData.aiModelHash) {
      setUploadError('Please fill in all required fields');
      return;
    }
    
    try {
      setIsSubmitting(true);
      const success = await onCreate({
        ...formData,
        price: parseFloat(formData.price),
        accuracy: parseInt(formData.accuracy) || 0,
        trainingTime: parseInt(formData.trainingTime) || 0,
      });
      
      if (success) {
        // Reset form on success
        setFormData({
          name: '',
          description: '',
          price: '',
          aiModelHash: '',
          datasetHash: '',
          accuracy: '',
          trainingTime: '',
        });
        setUploadProgress(0);
      }
    } catch (error) {
      console.error('Error creating product:', error);
      setUploadError('Failed to create product. Please try again.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const { getRootProps: getModelRootProps, getInputProps: getModelInputProps } = useDropzone({
    onDrop: (files) => onDrop(files, 'model'),
    accept: {
      'application/octet-stream': ['.pt', '.h5', '.pkl', '.zip', '.tar.gz'],
    },
    maxFiles: 1,
    disabled: isUploading || !!formData.aiModelHash,
  });

  const { getRootProps: getDatasetRootProps, getInputProps: getDatasetInputProps } = useDropzone({
    onDrop: (files) => onDrop(files, 'dataset'),
    accept: {
      'application/octet-stream': ['.csv', '.json', '.zip', '.tar.gz'],
    },
    maxFiles: 1,
    disabled: isUploading || !!formData.datasetHash,
  });

  return (
    <div className="bg-white shadow overflow-hidden sm:rounded-lg">
      <div className="px-4 py-5 sm:px-6">
        <h3 className="text-lg leading-6 font-medium text-gray-900">List a New AI Model</h3>
        <p className="mt-1 max-w-2xl text-sm text-gray-500">
          Share your AI model with the community and start earning
        </p>
      </div>
      
      <div className="border-t border-gray-200">
        <form onSubmit={handleSubmit}>
          <div className="bg-white px-4 py-5 sm:p-6">
            {uploadError && (
              <div className="mb-4 bg-red-50 border-l-4 border-red-400 p-4">
                <div className="flex">
                  <div className="flex-shrink-0">
                    <svg className="h-5 w-5 text-red-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                      <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
                    </svg>
                  </div>
                  <div className="ml-3">
                    <p className="text-sm text-red-700">{uploadError}</p>
                  </div>
                </div>
              </div>
            )}
            
            <div className="grid grid-cols-6 gap-6">
              <div className="col-span-6 sm:col-span-3">
                <label htmlFor="name" className="block text-sm font-medium text-gray-700">
                  Model Name <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  name="name"
                  id="name"
                  value={formData.name}
                  onChange={handleChange}
                  className="mt-1 focus:ring-indigo-500 focus:border-indigo-500 block w-full shadow-sm sm:text-sm border-gray-300 rounded-md"
                  required
                />
              </div>
              
              <div className="col-span-6 sm:col-span-3">
                <label htmlFor="price" className="block text-sm font-medium text-gray-700">
                  Price (ETH) <span className="text-red-500">*</span>
                </label>
                <div className="mt-1 relative rounded-md shadow-sm">
                  <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <span className="text-gray-500 sm:text-sm">Ξ</span>
                  </div>
                  <input
                    type="number"
                    name="price"
                    id="price"
                    step="0.0001"
                    min="0"
                    value={formData.price}
                    onChange={handleChange}
                    className="focus:ring-indigo-500 focus:border-indigo-500 block w-full pl-7 pr-12 sm:text-sm border-gray-300 rounded-md"
                    placeholder="0.00"
                    required
                  />
                </div>
              </div>
              
              <div className="col-span-6">
                <label htmlFor="description" className="block text-sm font-medium text-gray-700">
                  Description <span className="text-red-500">*</span>
                </label>
                <div className="mt-1">
                  <textarea
                    id="description"
                    name="description"
                    rows={3}
                    value={formData.description}
                    onChange={handleChange}
                    className="shadow-sm focus:ring-indigo-500 focus:border-indigo-500 block w-full sm:text-sm border border-gray-300 rounded-md"
                    placeholder="Describe your AI model, its capabilities, and any relevant details..."
                    required
                  />
                </div>
              </div>
              
              <div className="col-span-6 sm:col-span-3">
                <label htmlFor="accuracy" className="block text-sm font-medium text-gray-700">
                  Model Accuracy (%)
                </label>
                <input
                  type="number"
                  name="accuracy"
                  id="accuracy"
                  min="0"
                  max="100"
                  value={formData.accuracy}
                  onChange={handleChange}
                  className="mt-1 focus:ring-indigo-500 focus:border-indigo-500 block w-full shadow-sm sm:text-sm border-gray-300 rounded-md"
                />
              </div>
              
              <div className="col-span-6 sm:col-span-3">
                <label htmlFor="trainingTime" className="block text-sm font-medium text-gray-700">
                  Training Time (minutes)
                </label>
                <input
                  type="number"
                  name="trainingTime"
                  id="trainingTime"
                  min="0"
                  value={formData.trainingTime}
                  onChange={handleChange}
                  className="mt-1 focus:ring-indigo-500 focus:border-indigo-500 block w-full shadow-sm sm:text-sm border-gray-300 rounded-md"
                />
              </div>
              
              <div className="col-span-6">
                <div className="border-b border-gray-200">
                  <nav className="-mb-px flex space-x-8">
                    <button
                      type="button"
                      onClick={() => setActiveTab('model')}
                      className={`${activeTab === 'model' ? 'border-indigo-500 text-indigo-600' : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'} whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm`}
                    >
                      AI Model
                    </button>
                    <button
                      type="button"
                      onClick={() => setActiveTab('dataset')}
                      className={`${activeTab === 'dataset' ? 'border-indigo-500 text-indigo-600' : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'} whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm`}
                    >
                      Training Dataset (Optional)
                    </button>
                  </nav>
                </div>
                
                {activeTab === 'model' ? (
                  <div className="mt-4">
                    <div className="mt-1 flex justify-center px-6 pt-5 pb-6 border-2 border-gray-300 border-dashed rounded-md">
                      <div className="space-y-1 text-center" {...getModelRootProps()}>
                        {formData.aiModelHash ? (
                          <div className="text-sm text-green-600">
                            <p>Model uploaded successfully!</p>
                            <a
                              href={`${IPFS_GATEWAY}${formData.aiModelHash}`}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="font-medium text-indigo-600 hover:text-indigo-500"
                            >
                              View on IPFS
                            </a>
                          </div>
                        ) : isUploading ? (
                          <div className="w-full">
                            <div className="w-full bg-gray-200 rounded-full h-2.5">
                              <div 
                                className="bg-indigo-600 h-2.5 rounded-full" 
                                style={{ width: `${uploadProgress}%` }}
                              ></div>
                            </div>
                            <p className="mt-2 text-sm text-gray-600">Uploading... {uploadProgress}%</p>
                          </div>
                        ) : (
                          <div className="space-y-1 text-center">
                            <svg
                              className="mx-auto h-12 w-12 text-gray-400"
                              stroke="currentColor"
                              fill="none"
                              viewBox="0 0 48 48"
                              aria-hidden="true"
                            >
                              <path
                                d="M28 8H12a4 4 0 00-4 4v20m32-12v8m0 0v12a4 4 0 01-4 4H12a4 4 0 01-4-4v-4m32-4l-3.172-3.172a4 4 0 00-5.656 0L28 28M8 32l9.172-9.172a4 4 0 015.656 0L28 28m0 0l4 4m4-24h8m-4-4v8m-12 4h.02"
                                strokeWidth={2}
                                strokeLinecap="round"
                                strokeLinejoin="round"
                              />
                            </svg>
                            <div className="flex text-sm text-gray-600">
                              <label
                                htmlFor="model-upload"
                                className="relative cursor-pointer bg-white rounded-md font-medium text-indigo-600 hover:text-indigo-500 focus-within:outline-none focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-indigo-500"
                              >
                                <span>Upload a file</span>
                                <input
                                  id="model-upload"
                                  name="model-upload"
                                  type="file"
                                  className="sr-only"
                                  {...getModelInputProps()}
                                />
                              </label>
                              <p className="pl-1">or drag and drop</p>
                            </div>
                            <p className="text-xs text-gray-500">
                              AI model files up to 100MB (.pt, .h5, .pkl, .zip, .tar.gz)
                            </p>
                          </div>
                        )}
                      </div>
                    </div>
                    {!formData.aiModelHash && (
                      <p className="mt-2 text-sm text-red-600">
                        AI model is required
                      </p>
                    )}
                  </div>
                ) : (
                  <div className="mt-4">
                    <div className="mt-1 flex justify-center px-6 pt-5 pb-6 border-2 border-gray-300 border-dashed rounded-md">
                      <div className="space-y-1 text-center" {...getDatasetRootProps()}>
                        {formData.datasetHash ? (
                          <div className="text-sm text-green-600">
                            <p>Dataset uploaded successfully!</p>
                            <a
                              href={`${IPFS_GATEWAY}${formData.datasetHash}`}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="font-medium text-indigo-600 hover:text-indigo-500"
                            >
                              View on IPFS
                            </a>
                          </div>
                        ) : isUploading ? (
                          <div className="w-full">
                            <div className="w-full bg-gray-200 rounded-full h-2.5">
                              <div 
                                className="bg-indigo-600 h-2.5 rounded-full" 
                                style={{ width: `${uploadProgress}%` }}
                              ></div>
                            </div>
                            <p className="mt-2 text-sm text-gray-600">Uploading... {uploadProgress}%</p>
                          </div>
                        ) : (
                          <div className="space-y-1 text-center">
                            <svg
                              className="mx-auto h-12 w-12 text-gray-400"
                              stroke="currentColor"
                              fill="none"
                              viewBox="0 0 48 48"
                              aria-hidden="true"
                            >
                              <path
                                d="M28 8H12a4 4 0 00-4 4v20m32-12v8m0 0v12a4 4 0 01-4 4H12a4 4 0 01-4-4v-4m32-4l-3.172-3.172a4 4 0 00-5.656 0L28 28M8 32l9.172-9.172a4 4 0 015.656 0L28 28m0 0l4 4m4-24h8m-4-4v8m-12 4h.02"
                                strokeWidth={2}
                                strokeLinecap="round"
                                strokeLinejoin="round"
                              />
                            </svg>
                            <div className="flex text-sm text-gray-600">
                              <label
                                htmlFor="dataset-upload"
                                className="relative cursor-pointer bg-white rounded-md font-medium text-indigo-600 hover:text-indigo-500 focus-within:outline-none focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-indigo-500"
                              >
                                <span>Upload a file</span>
                                <input
                                  id="dataset-upload"
                                  name="dataset-upload"
                                  type="file"
                                  className="sr-only"
                                  {...getDatasetInputProps()}
                                />
                              </label>
                              <p className="pl-1">or drag and drop</p>
                            </div>
                            <p className="text-xs text-gray-500">
                              Dataset files up to 100MB (.csv, .json, .zip, .tar.gz)
                            </p>
                          </div>
                        )}
                      </div>
                    </div>
                  </div>
                )}
              </div>
            </div>
          </div>
          
          <div className="px-4 py-3 bg-gray-50 text-right sm:px-6">
            <button
              type="submit"
              disabled={isSubmitting || !formData.aiModelHash}
              className="inline-flex justify-center py-2 px-4 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isSubmitting ? 'Creating...' : 'Create Listing'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateProduct;
