import { AIService } from './aiService';

class ProductTraining {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate training strategy
   * @param {string} product - Product description
   * @param {string} scope - Training scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Training strategy
   */
  async generateTrainingStrategy(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training strategy:\nProduct: ${product}\nScope: ${scope}\n\nTraining Strategy:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        strategy: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate training strategy: ${error.message}`);
    }
  }

  /**
   * Generate training plan
   * @param {string} product - Product description
   * @param {string} scope - Plan scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Training plan
   */
  async generateTrainingPlan(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training plan:\nProduct: ${product}\nScope: ${scope}\n\nTraining Plan:`,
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
      throw new Error(`Failed to generate training plan: ${error.message}`);
    }
  }

  /**
   * Generate training materials
   * @param {string} product - Product description
   * @param {string} scope - Materials scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Training materials
   */
  async generateTrainingMaterials(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training materials:\nProduct: ${product}\nScope: ${scope}\n\nTraining Materials:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        materials: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate training materials: ${error.message}`);
    }
  }

  /**
   * Generate training schedule
   * @param {string} product - Product description
   * @param {string} scope - Schedule scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Training schedule
   */
  async generateTrainingSchedule(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training schedule:\nProduct: ${product}\nScope: ${scope}\n\nTraining Schedule:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        schedule: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate training schedule: ${error.message}`);
    }
  }

  /**
   * Generate training assessment plan
   * @param {string} product - Product description
   * @param {string} scope - Assessment scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Assessment plan
   */
  async generateTrainingAssessmentPlan(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training assessment plan:\nProduct: ${product}\nScope: ${scope}\n\nAssessment Plan:`,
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
      throw new Error(`Failed to generate assessment plan: ${error.message}`);
    }
  }

  /**
   * Generate training metrics
   * @param {string} product - Product description
   * @param {string} scope - Metrics scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Training metrics
   */
  async generateTrainingMetrics(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training metrics:\nProduct: ${product}\nScope: ${scope}\n\nTraining Metrics:`,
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
      throw new Error(`Failed to generate training metrics: ${error.message}`);
    }
  }

  /**
   * Generate training optimization
   * @param {string} product - Product description
   * @param {string} scope - Optimization scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Training optimization
   */
  async generateTrainingOptimization(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training optimization:\nProduct: ${product}\nScope: ${scope}\n\nTraining Optimization:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        optimization: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate training optimization: ${error.message}`);
    }
  }

  /**
   * Generate training documentation
   * @param {string} product - Product description
   * @param {string} scope - Documentation scope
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
   * Generate training KPIs
   * @param {string} product - Product description
   * @param {string} scope - KPI scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Training KPIs
   */
  async generateTrainingKPIs(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training KPIs:\nProduct: ${product}\nScope: ${scope}\n\nTraining KPIs:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        kpis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate training KPIs: ${error.message}`);
    }
  }

  /**
   * Generate training evaluation plan
   * @param {string} product - Product description
   * @param {string} scope - Evaluation scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Evaluation plan
   */
  async generateTrainingEvaluationPlan(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training evaluation plan:\nProduct: ${product}\nScope: ${scope}\n\nEvaluation Plan:`,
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
      throw new Error(`Failed to generate evaluation plan: ${error.message}`);
    }
  }

  /**
   * Generate training certification plan
   * @param {string} product - Product description
   * @param {string} scope - Certification scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Certification plan
   */
  async generateTrainingCertificationPlan(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training certification plan:\nProduct: ${product}\nScope: ${scope}\n\nCertification Plan:`,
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
      throw new Error(`Failed to generate certification plan: ${error.message}`);
    }
  }

  /**
   * Generate training risk management
   * @param {string} product - Product description
   * @param {string} scope - Risk scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Risk management
   */
  async generateTrainingRiskManagement(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training risk management:\nProduct: ${product}\nScope: ${scope}\n\nRisk Management:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        management: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate risk management: ${error.message}`);
    }
  }

  /**
   * Generate training content outline
   * @param {string} product - Product description
   * @param {string} scope - Content scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Content outline
   */
  async generateTrainingContentOutline(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training content outline:\nProduct: ${product}\nScope: ${scope}\n\nContent Outline:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: 1000
        }
      );

      return {
        outline: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate content outline: ${error.message}`);
    }
  }

  /**
   * Generate training quality plan
   * @param {string} product - Product description
   * @param {string} scope - Quality scope
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Quality plan
   */
  async generateTrainingQualityPlan(product, scope, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training quality plan:\nProduct: ${product}\nScope: ${scope}\n\nQuality Plan:`,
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
      throw new Error(`Failed to generate quality plan: ${error.message}`);
    }
  }
}

export default new ProductTraining();
