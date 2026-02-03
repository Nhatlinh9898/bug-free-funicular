import { z } from 'zod';

const validationSchemas = {
  user: z.object({
    email: z.string().email(),
    password: z.string().min(8),
    name: z.string().min(2).max(50)
  }),

  file: z.object({
    name: z.string().min(1),
    type: z.string(),
    size: z.number().max(10485760) // 10MB
  }),

  aiRequest: z.object({
    prompt: z.string().min(1),
    model: z.string().optional(),
    temperature: z.number().min(0).max(1).optional(),
    maxTokens: z.number().optional()
  })
};

export const validate = (type, data) => {
  const schema = validationSchemas[type];
  if (!schema) {
    throw new Error(`No validation schema found for type: ${type}`);
  }
  return schema.parse(data);
};

export const validateFile = (file) => {
  const { type, size } = file;
  
  // Check file type
  const allowedTypes = ['image/jpeg', 'image/png', 'application/pdf', 'text/plain'];
  if (!allowedTypes.includes(type)) {
    throw new Error(`Invalid file type. Allowed types: ${allowedTypes.join(', ')}`);
  }
  
  // Check file size
  if (size > 10485760) { // 10MB
    throw new Error('File size exceeds maximum allowed size (10MB)');
  }
  
  return true;
};
