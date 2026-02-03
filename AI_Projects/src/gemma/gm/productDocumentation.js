import { AIService } from './aiService';

class ProductDocumentation {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate product documentation plan
   * @param {string} product - Product description
   * @param {string} scope - Documentation scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Documentation plan
   */
  async generateDocumentationPlan(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate documentation plan:\nProduct: ${product}\nScope: ${scope}\n\nDocumentation Plan:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        plan: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate documentation plan: ${error.message}`);
    }
  }

  /**
   * Generate user manual
   * @param {string} product - Product description
   * @param {string} scope - Manual scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} User manual
   */
  async generateUserManual(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate user manual:\nProduct: ${product}\nScope: ${scope}\n\nUser Manual:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        manual: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate user manual: ${error.message}`);
    }
  }

  /**
   * Generate technical documentation
   * @param {string} product - Product description
   * @param {string} scope - Technical scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Technical documentation
   */
  async generateTechnicalDocumentation(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate technical documentation:\nProduct: ${product}\nScope: ${scope}\n\nTechnical Documentation:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        documentation: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate technical documentation: ${error.message}`);
    }
  }

  /**
   * Generate API documentation
   * @param {string} product - Product description
   * @param {string} scope - API scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} API documentation
   */
  async generateAPIDocumentation(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate API documentation:\nProduct: ${product}\nScope: ${scope}\n\nAPI Documentation:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        documentation: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate API documentation: ${error.message}`);
    }
  }

  /**
   * Generate installation guide
   * @param {string} product - Product description
   * @param {string} scope - Installation scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Installation guide
   */
  async generateInstallationGuide(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate installation guide:\nProduct: ${product}\nScope: ${scope}\n\nInstallation Guide:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        guide: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate installation guide: ${error.message}`);
    }
  }

  /**
   * Generate troubleshooting guide
   * @param {string} product - Product description
   * @param {string} scope - Troubleshooting scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Troubleshooting guide
   */
  async generateTroubleshootingGuide(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate troubleshooting guide:\nProduct: ${product}\nScope: ${scope}\n\nTroubleshooting Guide:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        guide: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate troubleshooting guide: ${error.message}`);
    }
  }

  /**
   * Generate maintenance documentation
   * @param {string} product - Product description
   * @param {string} scope - Maintenance scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Maintenance documentation
   */
  async generateMaintenanceDocumentation(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate maintenance documentation:\nProduct: ${product}\nScope: ${scope}\n\nMaintenance Documentation:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        documentation: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate maintenance documentation: ${error.message}`);
    }
  }

  /**
   * Generate safety documentation
   * @param {string} product - Product description
   * @param {string} scope - Safety scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Safety documentation
   */
  async generateSafetyDocumentation(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate safety documentation:\nProduct: ${product}\nScope: ${scope}\n\nSafety Documentation:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        documentation: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate safety documentation: ${error.message}`);
    }
  }

  /**
   * Generate training documentation
   * @param {string} product - Product description
   * @param {string} scope - Training scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Training documentation
   */
  async generateTrainingDocumentation(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training documentation:\nProduct: ${product}\nScope: ${scope}\n\nTraining Documentation:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        documentation: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate training documentation: ${error.message}`);
    }
  }

  /**
   * Generate documentation standards
   * @param {string} product - Product description
   * @param {string} scope - Standards scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Documentation standards
   */
  async generateDocumentationStandards(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate documentation standards:\nProduct: ${product}\nScope: ${scope}\n\nDocumentation Standards:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        standards: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate documentation standards: ${error.message}`);
    }
  }

  /**
   * Generate documentation review plan
   * @param {string} product - Product description
   * @param {string} scope - Review scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Review plan
   */
  async generateDocumentationReviewPlan(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate documentation review plan:\nProduct: ${product}\nScope: ${scope}\n\nReview Plan:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        plan: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate documentation review plan: ${error.message}`);
    }
  }

  /**
   * Generate documentation metrics
   * @param {string} product - Product description
   * @param {string} scope - Metrics scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Documentation metrics
   */
  async generateDocumentationMetrics(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate documentation metrics:\nProduct: ${product}\nScope: ${scope}\n\nDocumentation Metrics:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        metrics: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate documentation metrics: ${error.message}`);
    }
  }

  /**
   * Generate documentation quality plan
   * @param {string} product - Product description
   * @param {string} scope - Quality scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Quality plan
   */
  async generateDocumentationQualityPlan(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate documentation quality plan:\nProduct: ${product}\nScope: ${scope}\n\nQuality Plan:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        plan: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate documentation quality plan: ${error.message}`);
    }
  }
}

export default new ProductDocumentation();
