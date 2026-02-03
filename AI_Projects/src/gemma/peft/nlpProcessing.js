import { AIService } from '../gm/aiService';

class NLPProcessing {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Perform sentiment analysis
   * @param {string} text - Text to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Sentiment analysis results
   */
  async analyzeSentiment(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Analyze the sentiment of this text and provide a score from -1 to 1:\n${text}\n\nAnalysis:`,
        {
          temperature: 0.2,
          max_tokens: 100
        }
      );

      // Parse the sentiment score
      const scoreMatch = response.text.match(/score:\s*(-?\d+(?:\.\d+)?)/i);
      const score = scoreMatch ? parseFloat(scoreMatch[1]) : 0;

      return {
        sentiment: score >= 0.5 ? 'positive' : score <= -0.5 ? 'negative' : 'neutral',
        score,
        analysis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to analyze sentiment: ${error.message}`);
    }
  }

  /**
   * Perform named entity recognition
   * @param {string} text - Text to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of entities
   */
  async extractEntities(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Extract named entities from this text:\n${text}\n\nEntities:`,
        {
          temperature: 0.5,
          max_tokens: 300
        }
      );

      // Parse entities in format: Entity: Type
      const entities = response.text.split('\n')
        .filter(line => line.trim())
        .map(line => {
          const [entity, type] = line.split(':').map(part => part.trim());
          return { entity, type };
        });

      return {
        entities,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to extract entities: ${error.message}`);
    }
  }

  /**
   * Perform text classification
   * @param {string} text - Text to classify
   * @param {Array} categories - List of categories
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Classification results
   */
  async classifyText(text, categories, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Classify this text into one of these categories: ${categories.join(', ')}:\n${text}\n\nClassification:`,
        {
          temperature: 0.2,
          max_tokens: 100
        }
      );

      // Parse the classification
      const classification = response.text.split('\n')[0].trim();
      const score = response.text.match(/confidence:\s*(\d+(?:\.\d+)?)/i);
      const confidence = score ? parseFloat(score[1]) : 0.5;

      return {
        category: classification,
        confidence,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to classify text: ${error.message}`);
    }
  }

  /**
   * Generate text similarity
   * @param {string} text1 - First text
   * @param {string} text2 - Second text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Similarity score
   */
  async calculateSimilarity(text1, text2, options = {}) {
    try {
      // First get embeddings for both texts
      const [embedding1, embedding2] = await Promise.all([
        this.aiService.generateEmbedding(text1, options),
        this.aiService.generateEmbedding(text2, options)
      ]);

      // Calculate cosine similarity
      const dotProduct = embedding1.embedding.reduce((sum, value, index) => 
        sum + (value * embedding2.embedding[index]), 0
      );
      
      const magnitude1 = Math.sqrt(embedding1.embedding.reduce((sum, value) => sum + (value * value), 0));
      const magnitude2 = Math.sqrt(embedding2.embedding.reduce((sum, value) => sum + (value * value), 0));

      const similarity = dotProduct / (magnitude1 * magnitude2);

      return {
        similarity,
        usage: {
          total_tokens: embedding1.usage.total_tokens + embedding2.usage.total_tokens
        }
      };
    } catch (error) {
      throw new Error(`Failed to calculate similarity: ${error.message}`);
    }
  }

  /**
   * Generate text clustering
   * @param {Array} texts - List of texts to cluster
   * @param {number} numClusters - Number of clusters
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Clusters
   */
  async clusterTexts(texts, numClusters, options = {}) {
    try {
      // Get embeddings for all texts
      const embeddings = await Promise.all(
        texts.map(text => this.aiService.generateEmbedding(text, options))
      );

      // This would typically involve clustering algorithm
      // For now, we'll simulate with text analysis
      const response = await this.aiService.generateText(
        `Cluster these texts into ${numClusters} groups:\n${texts.join('\n')}\n\nClusters:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        clusters: response.text.split('\n').filter(line => line.trim()),
        usage: {
          total_tokens: embeddings.reduce((sum, emb) => sum + emb.usage.total_tokens, 0) + response.usage.total_tokens
        }
      };
    } catch (error) {
      throw new Error(`Failed to cluster texts: ${error.message}`);
    }
  }

  /**
   * Generate text summarization
   * @param {string} text - Text to summarize
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Summary
   */
  async generateSummary(text, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a concise summary of this text:\n${text}\n\nSummary:`,
        {
          temperature: 0.5,
          max_tokens: 200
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
   * Generate text translation
   * @param {string} text - Text to translate
   * @param {string} targetLanguage - Target language code
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Translation
   */
  async translateText(text, targetLanguage, options = {}) {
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
      throw new Error(`Failed to translate text: ${error.message}`);
    }
  }
}

export default new NLPProcessing();
