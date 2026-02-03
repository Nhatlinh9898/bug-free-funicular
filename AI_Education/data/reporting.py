import pandas as pd
import numpy as np
import json
from typing import Dict, Any, List
from datetime import datetime
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from quality import DataQualityChecker
from analysis import DataAnalyzer
from documentation import DataDocumentationGenerator
from performance_monitor import PerformanceMonitor

class DataReporter:
    def __init__(self, dataset_type: str, version: str, output_dir: str = None):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.output_dir = output_dir or PROCESSING_CONFIG['reports']['output_dir']
        if not os.path.exists(self.output_dir):
            os.makedirs(self.output_dir)
        
        self.quality_checker = DataQualityChecker(dataset_type, version)
        self.analyzer = DataAnalyzer(dataset_type, version)
        self.documentation = DataDocumentationGenerator(dataset_type, version, output_dir)
        self.performance = PerformanceMonitor(dataset_type, version)

    def generate_executive_summary(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate executive summary report"""
        summary = {
            'dataset_overview': {
                'rows': len(data),
                'columns': len(data.columns),
                'size_mb': round(data.memory_usage(deep=True).sum() / 1e6, 2)
            },
            'quality_score': self.quality_checker.get_quality_score(
                self.quality_checker.generate_quality_report(data)
            ),
            'key_insights': self.analyzer.get_insights(
                self.analyzer.create_analysis_report(data)
            ),
            'performance_metrics': self.performance.generate_performance_report(data)
        }
        return summary

    def generate_data_quality_report(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate detailed data quality report"""
        quality_report = self.quality_checker.generate_quality_report(data)
        
        # Add quality recommendations
        recommendations = []
        if quality_report['missing_values']:
            recommendations.append("Consider implementing data imputation for missing values")
        if quality_report['outliers']:
            recommendations.append("Investigate and handle outliers in affected columns")
        if quality_report['type_mismatches']:
            recommendations.append("Review and fix data type inconsistencies")
        
        return {
            'quality_report': quality_report,
            'recommendations': recommendations,
            'quality_score': self.quality_checker.get_quality_score(quality_report)
        }

    def generate_performance_report(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate detailed performance report"""
        performance_report = self.performance.generate_performance_report(data)
        
        # Add performance recommendations
        recommendations = []
        if performance_report['overall_performance']['memory_usage'] > PROCESSING_CONFIG['performance']['memory_threshold']:
            recommendations.append("Consider implementing batch processing")
        if performance_report['overall_performance']['cpu_usage'] > PROCESSING_CONFIG['performance']['cpu_threshold']:
            recommendations.append("Consider parallel processing")
        
        return {
            'performance_report': performance_report,
            'recommendations': recommendations
        }

    def generate_analysis_report(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate detailed analysis report"""
        analysis_report = self.analyzer.create_analysis_report(data)
        
        # Add analysis insights
        insights = self.analyzer.get_insights(analysis_report)
        
        return {
            'analysis_report': analysis_report,
            'insights': insights,
            'recommendations': [
                "Investigate significant relationships between features",
                "Explore patterns in outlier detection",
                "Analyze clustering results for potential segmentation"
            ]
        }

    def generate_documentation_report(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate comprehensive documentation report"""
        documentation = self.documentation.generate_comprehensive_documentation(data)
        
        # Add documentation recommendations
        recommendations = []
        if len(documentation['schema']['features']) > PROCESSING_CONFIG['documentation']['max_features']:
            recommendations.append("Consider simplifying schema")
        if documentation['quality']['quality_score'] < PROCESSING_CONFIG['quality']['threshold']:
            recommendations.append("Review and improve data quality")
        
        return {
            'documentation': documentation,
            'recommendations': recommendations
        }

    def generate_comprehensive_report(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate comprehensive report combining all aspects"""
        report = {
            'metadata': {
                'dataset_type': self.dataset_type,
                'version': self.version,
                'timestamp': datetime.now().isoformat(),
                'generated_by': 'DataReporter'
            },
            'executive_summary': self.generate_executive_summary(data),
            'data_quality': self.generate_data_quality_report(data),
            'performance': self.generate_performance_report(data),
            'analysis': self.generate_analysis_report(data),
            'documentation': self.generate_documentation_report(data),
            'recommendations': []
        }
        
        # Combine all recommendations
        for section in ['data_quality', 'performance', 'analysis', 'documentation']:
            report['recommendations'].extend(report[section]['recommendations'])
        
        return report

    def save_report(self, report: Dict[str, Any], filename: str = None) -> None:
        """Save report to file"""
        if not filename:
            filename = f'report_{self.dataset_type}_v{self.version}_{datetime.now().strftime("%Y%m%d_%H%M%S")}.json'
        
        output_path = os.path.join(self.output_dir, filename)
        with open(output_path, 'w') as f:
            json.dump(report, f, indent=4, default=str)

    def generate_html_report(self, report: Dict[str, Any]) -> str:
        """Generate HTML version of the report"""
        html = f"""
        <!DOCTYPE html>
        <html>
        <head>
            <title>Data Report - {report['metadata']['dataset_type']} v{report['metadata']['version']}</title>
            <style>
                body {{ font-family: Arial, sans-serif; }}
                .section {{ margin: 20px 0; }}
                .header {{ background-color: #f0f0f0; padding: 10px; }}
                .metric {{ display: inline-block; margin: 10px; padding: 5px; background-color: #e0e0e0; }}
                .recommendation {{ margin: 10px 0; padding: 10px; background-color: #f9f9f9; }}
            </style>
        </head>
        <body>
            <h1>Data Report</h1>
            <p>Generated: {report['metadata']['timestamp']}</p>
            
            <div class="section">
                <h2>Executive Summary</h2>
                <div class="metric">Quality Score: {report['executive_summary']['quality_score']}%</div>
                <div class="metric">Rows: {report['executive_summary']['dataset_overview']['rows']}</div>
                <div class="metric">Columns: {report['executive_summary']['dataset_overview']['columns']}</div>
            </div>
            
            <div class="section">
                <h2>Data Quality</h2>
                <p>Quality Score: {report['data_quality']['quality_score']}%</p>
                <h3>Recommendations:</h3>
                {''.join(f'<div class="recommendation">{rec}</div>' for rec in report['data_quality']['recommendations'])}
            </div>
            
            <div class="section">
                <h2>Performance</h2>
                <h3>Recommendations:</h3>
                {''.join(f'<div class="recommendation">{rec}</div>' for rec in report['performance']['recommendations'])}
            </div>
            
            <div class="section">
                <h2>Analysis</h2>
                <h3>Insights:</h3>
                {''.join(f'<div class="recommendation">{ins}</div>' for ins in report['analysis']['insights'])}
            </div>
            
            <div class="section">
                <h2>Documentation</h2>
                <h3>Recommendations:</h3>
                {''.join(f'<div class="recommendation">{rec}</div>' for rec in report['documentation']['recommendations'])}
            </div>
        </body>
        </html>
        """
        return html
