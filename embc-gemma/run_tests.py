#!/usr/bin/env python3
"""
Test runner for the EMBC Gemma Content Management System.

This script runs all available tests for the CMS, including unit tests
and integration tests.
"""

import unittest
import sys
import os
from pathlib import Path

def discover_and_run_tests():
    """Discover and run all tests in the tests directory."""
    # Add the project root to the Python path
    project_root = str(Path(__file__).parent.absolute())
    if project_root not in sys.path:
        sys.path.insert(0, project_root)
    
    # Discover all tests in the tests directory
    test_loader = unittest.TestLoader()
    test_suite = test_loader.discover(
        start_dir=os.path.join(project_root, 'tests'),
        pattern='test_*.py',
        top_level_dir=project_root
    )
    
    # Run the tests
    test_runner = unittest.TextTestRunner(verbosity=2)
    result = test_runner.run(test_suite)
    
    # Return appropriate exit code
    return 0 if result.wasSuccessful() else 1

def run_integration_tests():
    """Run only the integration tests."""
    # Add the project root to the Python path
    project_root = str(Path(__file__).parent.absolute())
    if project_root not in sys.path:
        sys.path.insert(0, project_root)
    
    # Load and run integration tests
    test_loader = unittest.TestLoader()
    test_suite = test_loader.loadTestsFromName('test_cms_integration.TestContentManagementSystem')
    
    # Run the tests
    test_runner = unittest.TextTestRunner(verbosity=2)
    result = test_runner.run(test_suite)
    
    # Return appropriate exit code
    return 0 if result.wasSuccessful() else 1

def main():
    """Main entry point for the test runner."""
    import argparse
    
    parser = argparse.ArgumentParser(description='Run EMBC Gemma CMS tests')
    parser.add_argument(
        '--integration-only',
        action='store_true',
        help='Run only integration tests'
    )
    
    args = parser.parse_args()
    
    try:
        if args.integration_only:
            return run_integration_tests()
        return discover_and_run_tests()
    except Exception as e:
        print(f"Error running tests: {e}", file=sys.stderr)
        return 1

if __name__ == "__main__":
    sys.exit(main())
