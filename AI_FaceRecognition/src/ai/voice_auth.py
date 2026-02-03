import argparse
import os
from voice_verification import VoiceVerifier
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

def main():
    # Set up argument parser
    parser = argparse.ArgumentParser(description='Voice Authentication System')
    parser.add_argument('audio_path', help='Path to the audio file')
    parser.add_argument('--user-id', help='User ID to verify against')
    parser.add_argument('--add', action='store_true', help='Add new voice sample to database')
    parser.add_argument('--new-user-id', help='User ID for new voice sample when adding')
    
    args = parser.parse_args()
    
    # Validate arguments
    if not os.path.exists(args.audio_path):
        logger.error(f"Audio file not found: {args.audio_path}")
        exit(1)
    
    if args.add and not args.new_user_id:
        logger.error("Error: --new-user-id is required when adding a new voice sample")
        exit(1)
    
    # Initialize verifier
    verifier = VoiceVerifier()
    
    if args.add:
        # Add new voice sample
        success = verifier.add_voice_sample(args.audio_path, args.new_user_id)
        if success:
            logger.info(f"Successfully added voice sample for user: {args.new_user_id}")
        else:
            logger.error("Failed to add voice sample")
    else:
        # Verify voice
        result = verifier.verify_voice(args.audio_path, args.user_id)
        
        if result['success']:
            if result['matched']:
                logger.info(f"Voice verified! User: {result.get('user_id', 'Unknown')}")
                logger.info(f"Confidence: {result['confidence']:.2f}")
            else:
                logger.info("Voice not verified")
                logger.info(f"Confidence: {result['confidence']:.2f}")
        else:
            logger.error(f"Error: {result['message']}")

if __name__ == "__main__":
    main()
