import { AIService } from '../gm/aiService';

class CodeGeneration {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate code
   * @param {string} description - Code description
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated code
   */
  async generateCode(description, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${language} code for this description:\n${description}\n\nCode:`,
        {
          temperature: 0.7,
          max_tokens: 1000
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
   * Generate documentation
   * @param {string} code - Code to document
   * @param {string} format - Documentation format
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Documentation
   */
  async generateDocumentation(code, format, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${format} documentation for this code:\n${code}\n\nDocumentation:`,
        {
          temperature: 0.7,
          max_tokens: 1000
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
   * Generate test cases
   * @param {string} code - Code to test
   * @param {string} framework - Testing framework
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Test cases
   */
  async generateTestCases(code, framework, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${framework} test cases for this code:\n${code}\n\nTest Cases:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      const testCases = response.text.split('\n\n').filter(test => test.trim());
      return {
        testCases: testCases.map(test => ({
          text: test,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate test cases: ${error.message}`);
    }
  }

  /**
   * Generate code optimization
   * @param {string} code - Code to optimize
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Optimized code
   */
  async optimizeCode(code, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Optimize this ${language} code:\n${code}\n\nOptimized Code:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      return {
        optimized: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to optimize code: ${error.message}`);
    }
  }

  /**
   * Generate code review
   * @param {string} code - Code to review
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Code review
   */
  async generateCodeReview(code, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Review this ${language} code:\n${code}\n\nReview:`,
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
      throw new Error(`Failed to generate code review: ${error.message}`);
    }
  }

  /**
   * Generate code refactoring suggestions
   * @param {string} code - Code to refactor
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Refactoring suggestions
   */
  async generateRefactoringSuggestions(code, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Provide refactoring suggestions for this ${language} code:\n${code}\n\nSuggestions:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const suggestions = response.text.split('\n').filter(suggestion => suggestion.trim());
      return {
        suggestions,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate refactoring suggestions: ${error.message}`);
    }
  }

  /**
   * Generate code metrics
   * @param {string} code - Code to analyze
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Code metrics
   */
  async generateMetrics(code, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate metrics for this ${language} code:\n${code}\n\nMetrics:`,
        {
          temperature: 0.5,
          max_tokens: 200
        }
      );

      return {
        metrics: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate code metrics: ${error.message}`);
    }
  }

  /**
   * Generate code patterns
   * @param {string} code - Code to analyze
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Code patterns
   */
  async generatePatterns(code, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Identify patterns in this ${language} code:\n${code}\n\nPatterns:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      const patterns = response.text.split('\n').filter(pattern => pattern.trim());
      return {
        patterns,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate code patterns: ${error.message}`);
    }
  }

  /**
   * Generate code architecture
   * @param {string} description - System description
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Code architecture
   */
  async generateArchitecture(description, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${language} architecture for this system:\n${description}\n\nArchitecture:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      return {
        architecture: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate architecture: ${error.message}`);
    }
  }

  /**
   * Generate code debugging suggestions
   * @param {string} code - Code with errors
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Debugging suggestions
   */
  async generateDebuggingSuggestions(code, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Provide debugging suggestions for this ${language} code:\n${code}\n\nSuggestions:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const suggestions = response.text.split('\n').filter(suggestion => suggestion.trim());
      return {
        suggestions,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate debugging suggestions: ${error.message}`);
    }
  }

  /**
   * Generate code implementation
   * @param {string} requirements - Requirements description
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Code implementation
   */
  async generateImplementation(requirements, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${language} implementation for these requirements:\n${requirements}\n\nImplementation:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      return {
        implementation: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate implementation: ${error.message}`);
    }
  }

  /**
   * Generate code integration
   * @param {string} components - Components to integrate
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Integration code
   */
  async generateIntegration(components, language, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${language} integration code for these components:\n${components}\n\nIntegration:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      return {
        integration: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate integration: ${error.message}`);
    }
  }

  /**
   * Generate code deployment
   * @param {string} code - Code to deploy
   * @param {string} environment - Deployment environment
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Deployment instructions
   */
  async generateDeployment(code, environment, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate deployment instructions for this code in ${environment} environment:\n${code}\n\nDeployment:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        deployment: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate deployment instructions: ${error.message}`);
    }
  }
}

export default new CodeGeneration();
