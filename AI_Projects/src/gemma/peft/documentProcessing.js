import { AIService } from '../gm/aiService';

class DocumentProcessing {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Extract key information from document
   * @param {string} text - Document text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Extracted information
   */
  async extractInformation(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Extract key information from this document:\n${text}\n\nExtracted Information:`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        information: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to extract information: ${error.message}`);
    }
  }

  /**
   * Generate document summary
   * @param {string} text - Document text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Document summary
   */
  async generateSummary(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a concise summary of this document:\n${text}\n\nSummary:`,
        {
          temperature: 0.5,
          max_tokens: 300
        }
      );

      return {
        summary: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate summary: ${error.message}`);
    }
  }

  /**
   * Generate document outline
   * @param {string} text - Document text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Document outline
   */
  async generateOutline(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate an outline for this document:\n${text}\n\nOutline:`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        outline: response.text.split('\n').filter(line => line.trim()),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate outline: ${error.message}`);
    }
  }

  /**
   * Generate document questions
   * @param {string} text - Document text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of questions
   */
  async generateQuestions(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate key questions based on this document:\n${text}\n\nQuestions:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      return {
        questions: response.text.split('\n').filter(q => q.trim()),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate questions: ${error.message}`);
    }
  }

  /**
   * Generate document tags
   * @param {string} text - Document text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of tags
   */
  async generateTags(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate relevant tags for this document:\n${text}\n\nTags:`,
        {
          temperature: 0.5,
          max_tokens: 100
        }
      );

      return {
        tags: response.text.split(',').map(tag => tag.trim()),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate tags: ${error.message}`);
    }
  }

  /**
   * Generate document translation
   * @param {string} text - Document text
   * @param {string} targetLanguage - Target language code
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Translated document
   */
  async translateDocument(text, targetLanguage, options = {}) {
    try {
      const response = await this.aiService.translateText(
        text,
        targetLanguage,
        options
      );

      return {
        translation: response.translation,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to translate document: ${error.message}`);
    }
  }

  /**
   * Generate document analysis
   * @param {string} text - Document text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Document analysis
   */
  async analyzeDocument(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Analyze this document and provide insights:\n${text}\n\nAnalysis:`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        analysis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to analyze document: ${error.message}`);
    }
  }

  /**
   * Generate document review
   * @param {string} text - Document text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Document review
   */
  async generateReview(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Review this document and provide feedback:\n${text}\n\nReview:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        review: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate review: ${error.message}`);
    }
  }

  /**
   * Generate document improvements
   * @param {string} text - Document text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Document improvement suggestions
   */
  async generateImprovements(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Suggest improvements for this document:\n${text}\n\nImprovements:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        improvements: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate improvements: ${error.message}`);
    }
  }
}

export default new DocumentProcessing();
