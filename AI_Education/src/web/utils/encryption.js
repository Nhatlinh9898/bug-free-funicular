import CryptoJS from 'crypto-js';

export const encryptFile = async (file, password) => {
  try {
    // Generate a random salt
    const salt = CryptoJS.lib.WordArray.random(128 / 8);
    
    // Derive key using PBKDF2
    const key = CryptoJS.PBKDF2(password, salt, {
      keySize: 256 / 32,
      iterations: 1000,
    });

    // Read file as binary
    const reader = new FileReader();
    const promise = new Promise((resolve, reject) => {
      reader.onload = () => resolve(reader.result);
      reader.onerror = reject;
    });
    reader.readAsArrayBuffer(file);
    const binary = await promise;

    // Convert binary to WordArray
    const wordArray = CryptoJS.lib.WordArray.create(new Uint8Array(binary));

    // Encrypt
    const encrypted = CryptoJS.AES.encrypt(wordArray, key, {
      iv: CryptoJS.lib.WordArray.random(128 / 8),
      mode: CryptoJS.mode.CBC,
      padding: CryptoJS.pad.Pkcs7,
    });

    // Combine salt and encrypted data
    const encryptedData = salt.concat(encrypted.ciphertext);

    // Create new encrypted file
    const encryptedFile = new File([
      encryptedData
    ], `${file.name}.enc`, {
      type: 'application/octet-stream',
    });

    return encryptedFile;
  } catch (error) {
    throw new Error(`Encryption failed: ${error.message}`);
  }
};

export const decryptFile = async (file, password) => {
  try {
    // Read encrypted file
    const reader = new FileReader();
    const promise = new Promise((resolve, reject) => {
      reader.onload = () => resolve(reader.result);
      reader.onerror = reject;
    });
    reader.readAsArrayBuffer(file);
    const binary = await promise;

    // Extract salt and encrypted data
    const salt = new Uint8Array(binary.slice(0, 16));
    const encryptedData = new Uint8Array(binary.slice(16));

    // Derive key using PBKDF2
    const key = CryptoJS.PBKDF2(password, salt, {
      keySize: 256 / 32,
      iterations: 1000,
    });

    // Convert encrypted data to WordArray
    const wordArray = CryptoJS.lib.WordArray.create(encryptedData);

    // Decrypt
    const decrypted = CryptoJS.AES.decrypt({
      ciphertext: wordArray,
    }, key, {
      mode: CryptoJS.mode.CBC,
      padding: CryptoJS.pad.Pkcs7,
    });

    // Create original file
    const originalFile = new File([
      decrypted.words
    ], file.name.replace('.enc', ''), {
      type: file.type,
    });

    return originalFile;
  } catch (error) {
    throw new Error(`Decryption failed: ${error.message}`);
  }
};
