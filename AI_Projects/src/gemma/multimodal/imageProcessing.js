import { AIService } from '../gm/aiService';

class ImageProcessing {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate image from description
   * @param {string} description - Description of the image to generate
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated image URL and metadata
   */
  async generateImage(description, options = {}) {
    try {
      const response = await this.aiService.generateImage(description, options);
      return {
        url: response.url,
        created: response.created,
        model: response.model,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate image: ${error.message}`);
    }
  }

  /**
   * Generate image variations
   * @param {string} imageUrl - URL of the image to vary
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of variation URLs
   */
  async generateVariations(imageUrl, options = {}) {
    try {
      const response = await this.aiService.client.post('/images/variations', {
        image: imageUrl,
        n: options.count || 4,
        size: options.size || '1024x1024'
      });

      return {
        variations: response.data.data.map(variation => variation.url),
        usage: response.data.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate image variations: ${error.message}`);
    }
  }

  /**
   * Edit image based on mask and prompt
   * @param {string} imageUrl - URL of the image to edit
   * @param {string} maskUrl - URL of the mask image
   * @param {string} prompt - Description of the edit
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Edited image URL and metadata
   */
  async editImage(imageUrl, maskUrl, prompt, options = {}) {
    try {
      const response = await this.aiService.client.post('/images/edits', {
        image: imageUrl,
        mask: maskUrl,
        prompt,
        n: options.count || 1,
        size: options.size || '1024x1024'
      });

      return {
        url: response.data.data[0].url,
        created: response.data.created,
        model: response.data.model,
        usage: response.data.usage
      };
    } catch (error) {
      throw new Error(`Failed to edit image: ${error.message}`);
    }
  }

  /**
   * Generate image from text and style
   * @param {string} text - Text content for the image
   * @param {string} style - Style description
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated image URL and metadata
   */
  async generateStyledImage(text, style, options = {}) {
    try {
      const prompt = `Create an image that represents "${text}" in a ${style} style.`;
      const response = await this.aiService.generateImage(prompt, options);
      return {
        url: response.url,
        created: response.created,
        model: response.model,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate styled image: ${error.message}`);
    }
  }

  /**
   * Generate image collage
   * @param {Array} descriptions - Array of image descriptions
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of image URLs
   */
  async generateCollage(descriptions, options = {}) {
    try {
      const images = await Promise.all(
        descriptions.map(description => 
          this.generateImage(description, options)
        )
      );

      return {
        images,
        usage: {
          total_tokens: images.reduce((sum, img) => sum + img.usage.total_tokens, 0)
        }
      };
    } catch (error) {
      throw new Error(`Failed to generate collage: ${error.message}`);
    }
  }

  /**
   * Generate image sequence
   * @param {string} story - Story description
   * @param {number} frames - Number of frames to generate
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of image URLs
   */
  async generateSequence(story, frames = 4, options = {}) {
    try {
      // First generate descriptions for each frame
      const descriptions = await this.aiService.generateText(
        `Generate ${frames} descriptive scenes for this story:\n${story}\n\nScenes:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      // Then generate images for each description
      const images = await Promise.all(
        descriptions.text.split('\n').map(description => 
          this.generateImage(description.trim(), options)
        )
      );

      return {
        frames: images,
        usage: {
          total_tokens: images.reduce((sum, img) => sum + img.usage.total_tokens, 0)
        }
      };
    } catch (error) {
      throw new Error(`Failed to generate sequence: ${error.message}`);
    }
  }
}

export default new ImageProcessing();
