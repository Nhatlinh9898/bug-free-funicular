export const uploadFile = async (file, endpoint) => {
  const formData = new FormData();
  formData.append('file', file);

  try {
    const response = await fetch(endpoint, {
      method: 'POST',
      body: formData,
    });

    if (!response.ok) {
      throw new Error('Upload failed');
    }

    return await response.json();
  } catch (error) {
    throw new Error(`Upload failed: ${error.message}`);
  }
};

export const validateFile = (file, { maxSize = 1024 * 1024 * 5, allowedTypes = [] }) => {
  if (allowedTypes.length > 0 && !allowedTypes.includes(file.type)) {
    throw new Error(`File type ${file.type} is not allowed`);
  }

  if (file.size > maxSize) {
    throw new Error(`File size exceeds maximum of ${maxSize / (1024 * 1024)} MB`);
  }

  return true;
};

export const getFileType = (file) => {
  const type = file.type.split('/')[0];
  return type === 'application' ? 'document' : type;
};

export const getFileName = (file) => {
  return file.name.split('.')[0];
};

export const getFileExtension = (file) => {
  return file.name.split('.').pop();
};
