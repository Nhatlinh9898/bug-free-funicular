import { AIService } from '../gm/aiService';

class AudioProcessing {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Transcribe audio file
   * @param {string} audioUrl - URL of the audio file
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Transcription results
   */
  async transcribeAudio(audioUrl, options = {}) {
    try {
      const response = await this.aiService.client.post('/audio/transcriptions', {
        file: audioUrl,
        model: options.model || 'whisper-1',
        response_format: options.response_format || 'json',
        temperature: options.temperature || 0,
        language: options.language
      });

      return {
        text: response.data.text,
        usage: response.data.usage
      };
    } catch (error) {
      throw new Error(`Failed to transcribe audio: ${error.message}`);
    }
  }

  /**
   * Translate audio to text in target language
   * @param {string} audioUrl - URL of the audio file
   * @param {string} targetLanguage - Target language code
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Translation results
   */
  async translateAudio(audioUrl, targetLanguage, options = {}) {
    try {
      const response = await this.aiService.client.post('/audio/translations', {
        file: audioUrl,
        model: options.model || 'whisper-1',
        response_format: options.response_format || 'json',
        temperature: options.temperature || 0
      });

      return {
        text: response.data.text,
        usage: response.data.usage
      };
    } catch (error) {
      throw new Error(`Failed to translate audio: ${error.message}`);
    }
  }

  /**
   * Generate speech from text
   * @param {string} text - Text to convert to speech
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Speech audio URL
   */
  async textToSpeech(text, options = {}) {
    try {
      const response = await this.aiService.client.post('/audio/speech', {
        text,
        model: options.model || 'tts-1',
        voice: options.voice || 'alloy',
        response_format: options.response_format || 'mp3',
        speed: options.speed || 1.0
      });

      return {
        url: response.data.url,
        usage: response.data.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate speech: ${error.message}`);
    }
  }

  /**
   * Generate audio description
   * @param {string} audioUrl - URL of the audio file
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Audio description
   */
  async generateAudioDescription(audioUrl, options = {}) {
    try {
      // First transcribe the audio
      const transcription = await this.transcribeAudio(audioUrl, options);

      // Then analyze the content
      const analysis = await this.aiService.generateText(
        `Analyze this audio content and provide a detailed description:\n${transcription.text}\n\nDescription:`,
        {
          temperature: 0.5,
          max_tokens: 300
        }
      );

      return {
        description: analysis.text,
        transcription: transcription.text,
        usage: {
          total_tokens: analysis.usage.total_tokens + transcription.usage.total_tokens
        }
      };
    } catch (error) {
      throw new Error(`Failed to generate audio description: ${error.message}`);
    }
  }

  /**
   * Generate audio summary
   * @param {string} audioUrl - URL of the audio file
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Audio summary
   */
  async generateAudioSummary(audioUrl, options = {}) {
    try {
      // First transcribe the audio
      const transcription = await this.transcribeAudio(audioUrl, options);

      // Then generate a summary
      const summary = await this.aiService.generateText(
        `Generate a concise summary of this audio content:\n${transcription.text}\n\nSummary:`,
        {
          temperature: 0.5,
          max_tokens: 200
        }
      );

      return {
        summary: summary.text,
        transcription: transcription.text,
        usage: {
          total_tokens: summary.usage.total_tokens + transcription.usage.total_tokens
        }
      };
    } catch (error) {
      throw new Error(`Failed to generate audio summary: ${error.message}`);
    }
  }

  /**
   * Generate audio tags
   * @param {string} audioUrl - URL of the audio file
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of audio tags
   */
  async generateAudioTags(audioUrl, options = {}) {
    try {
      // First transcribe the audio
      const transcription = await this.transcribeAudio(audioUrl, options);

      // Then generate tags
      const tags = await this.aiService.generateText(
        `Generate relevant tags for this audio content:\n${transcription.text}\n\nTags:`,
        {
          temperature: 0.5,
          max_tokens: 100
        }
      );

      return {
        tags: tags.text.split(',').map(tag => tag.trim()),
        transcription: transcription.text,
        usage: {
          total_tokens: tags.usage.total_tokens + transcription.usage.total_tokens
        }
      };
    } catch (error) {
      throw new Error(`Failed to generate audio tags: ${error.message}`);
    }
  }
}

export default new AudioProcessing();
