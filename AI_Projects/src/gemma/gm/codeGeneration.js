import { AIService } from './aiService';

class CodeGeneration {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate code based on a description
   * @param {string} description - Description of the code to generate
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated code and explanation
   */
  async generateCode(description, language, options = {}) {
    try {
      const systemPrompt = `Generate ${language} code based on this description.`;
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nDescription: ${description}\n\nCode:`,
        {
          model: 'code-davinci-002',
          temperature: options.temperature || 0.5,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        code: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate code: ${error.message}`);
    }
  }

  /**
   * Generate documentation for code
   * @param {string} code - Code to document
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated documentation
   */
  async generateDocumentation(code, options = {}) {
    try {
      const systemPrompt = 'Generate documentation for this code.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nCode:\n${code}\n\nDocumentation:`,
        {
          temperature: options.temperature || 0.5,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        documentation: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate documentation: ${error.message}`);
    }
  }

  /**
   * Generate test cases for code
   * @param {string} code - Code to generate tests for
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated test cases
   */
  async generateTestCases(code, options = {}) {
    try {
      const systemPrompt = 'Generate test cases for this code.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nCode:\n${code}\n\nTest Cases:`,
        {
          temperature: options.temperature || 0.5,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        testCases: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate test cases: ${error.message}`);
    }
  }

  /**
   * Generate code optimization suggestions
   * @param {string} code - Code to optimize
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Optimization suggestions
   */
  async optimizeCode(code, options = {}) {
    try {
      const systemPrompt = 'Provide optimization suggestions for this code.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nCode:\n${code}\n\nOptimization Suggestions:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        suggestions: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate optimization suggestions: ${error.message}`);
    }
  }

  /**
   * Generate code review comments
   * @param {string} code - Code to review
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Review comments
   */
  async generateReviewComments(code, options = {}) {
    try {
      const systemPrompt = 'Provide code review comments and suggestions.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nCode:\n${code}\n\nReview Comments:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        comments: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate review comments: ${error.message}`);
    }
  }

  /**
   * Generate code refactoring suggestions
   * @param {string} code - Code to refactor
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Refactoring suggestions
   */
  async generateRefactoringSuggestions(code, language, options = {}) {
    try {
      const systemPrompt = `Provide refactoring suggestions for this ${language} code.`;
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nCode:\n${code}\n\nRefactoring Suggestions:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        suggestions: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate refactoring suggestions: ${error.message}`);
    }
  }

  /**
   * Generate code architecture analysis
   * @param {string} code - Code to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Architecture analysis
   */
  async generateArchitectureAnalysis(code, options = {}) {
    try {
      const systemPrompt = 'Analyze the architecture of this code and provide insights.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nCode:\n${code}\n\nArchitecture Analysis:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 1000
        }
      );

      return {
        analysis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate architecture analysis: ${error.message}`);
    }
  }

  /**
   * Generate code complexity analysis
   * @param {string} code - Code to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Complexity analysis
   */
  async generateComplexityAnalysis(code, options = {}) {
    try {
      const systemPrompt = 'Analyze the complexity of this code and provide metrics.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nCode:\n${code}\n\nComplexity Analysis:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        analysis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate complexity analysis: ${error.message}`);
    }
  }

  /**
   * Generate code security analysis
   * @param {string} code - Code to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Security analysis
   */
  async generateSecurityAnalysis(code, options = {}) {
    try {
      const systemPrompt = 'Analyze the security aspects of this code and identify vulnerabilities.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nCode:\n${code}\n\nSecurity Analysis:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        analysis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate security analysis: ${error.message}`);
    }
  }

  /**
   * Generate code performance optimization
   * @param {string} code - Code to optimize
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Performance optimization suggestions
   */
  async generatePerformanceOptimization(code, options = {}) {
    try {
      const systemPrompt = 'Provide performance optimization suggestions for this code.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nCode:\n${code}\n\nPerformance Optimization:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        optimization: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate performance optimization: ${error.message}`);
    }
  }
}

export default new CodeGeneration();
