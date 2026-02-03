import time
import psutil
import resource
from typing import Dict, Any, List
from datetime import datetime
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from quality import DataQualityChecker
from analysis import DataAnalyzer

class PerformanceMonitor:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.metrics = {}

    def measure_time(self, func, *args, **kwargs) -> Dict[str, Any]:
        """Measure execution time of a function"""
        start_time = time.time()
        result = func(*args, **kwargs)
        end_time = time.time()
        
        return {
            'execution_time': end_time - start_time,
            'result': result
        }

    def measure_memory_usage(self, func, *args, **kwargs) -> Dict[str, Any]:
        """Measure memory usage of a function"""
        process = psutil.Process(os.getpid())
        initial_memory = process.memory_info().rss
        
        result = func(*args, **kwargs)
        
        final_memory = process.memory_info().rss
        
        return {
            'memory_usage': final_memory - initial_memory,
            'result': result
        }

    def measure_cpu_usage(self, func, *args, **kwargs) -> Dict[str, Any]:
        """Measure CPU usage of a function"""
        process = psutil.Process(os.getpid())
        initial_cpu = process.cpu_percent(interval=0.1)
        
        result = func(*args, **kwargs)
        
        final_cpu = process.cpu_percent(interval=0.1)
        
        return {
            'cpu_usage': final_cpu - initial_cpu,
            'result': result
        }

    def measure_system_resources(self, func, *args, **kwargs) -> Dict[str, Any]:
        """Measure system resources usage"""
        process = psutil.Process(os.getpid())
        
        # Initial measurements
        initial_memory = process.memory_info().rss
        initial_cpu = process.cpu_percent(interval=0.1)
        initial_time = time.time()
        
        result = func(*args, **kwargs)
        
        # Final measurements
        final_memory = process.memory_info().rss
        final_cpu = process.cpu_percent(interval=0.1)
        final_time = time.time()
        
        return {
            'execution_time': final_time - initial_time,
            'memory_usage': final_memory - initial_memory,
            'cpu_usage': final_cpu - initial_cpu,
            'system_resources': {
                'disk_usage': psutil.disk_usage('/').percent,
                'network_io': psutil.net_io_counters().bytes_sent + psutil.net_io_counters().bytes_recv,
                'swap_memory': psutil.swap_memory().percent
            },
            'result': result
        }

    def profile_pipeline(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Profile entire data processing pipeline"""
        pipeline_metrics = {}
        
        # Profile preprocessing
        preprocessor = DataPreprocessor(self.dataset_type, self.version)
        preprocessing = self.measure_system_resources(
            preprocessor.preprocess, 
            data.copy()
        )
        pipeline_metrics['preprocessing'] = preprocessing
        
        # Profile feature engineering
        engineer = FeatureEngineer(self.dataset_type, self.version)
        feature_engineering = self.measure_system_resources(
            engineer.engineer_features, 
            data.copy()
        )
        pipeline_metrics['feature_engineering'] = feature_engineering
        
        # Profile transformation
        transformer = DataTransformer(self.dataset_type, self.version)
        transformation = self.measure_system_resources(
            transformer.transform, 
            data.copy(), 
            self.config['preprocessing']
        )
        pipeline_metrics['transformation'] = transformation
        
        # Profile analysis
        analyzer = DataAnalyzer(self.dataset_type, self.version)
        analysis = self.measure_system_resources(
            analyzer.create_analysis_report, 
            data.copy()
        )
        pipeline_metrics['analysis'] = analysis
        
        return pipeline_metrics

    def generate_performance_report(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Generate comprehensive performance report"""
        report = {
            'metadata': {
                'dataset_type': self.dataset_type,
                'version': self.version,
                'timestamp': datetime.now().isoformat(),
                'system_info': {
                    'cpu_count': psutil.cpu_count(),
                    'memory_total': psutil.virtual_memory().total,
                    'disk_total': psutil.disk_usage('/').total
                }
            },
            'pipeline_metrics': self.profile_pipeline(data),
            'overall_performance': {
                'memory_usage': psutil.Process(os.getpid()).memory_info().rss,
                'cpu_usage': psutil.Process(os.getpid()).cpu_percent(interval=0.1),
                'disk_usage': psutil.disk_usage('/').percent
            }
        }
        
        return report

    def save_performance_report(self, report: Dict[str, Any], output_path: str) -> None:
        """Save performance report to file"""
        import json
        with open(output_path, 'w') as f:
            json.dump(report, f, indent=4, default=str)

    def get_performance_insights(self, report: Dict[str, Any]) -> Dict[str, List[str]]:
        """Extract performance insights from report"""
        insights = {
            'performance_warnings': [],
            'optimization_suggestions': [],
            'resource_usage': []
        }
        
        # Check for performance warnings
        for stage, metrics in report['pipeline_metrics'].items():
            if metrics['execution_time'] > PROCESSING_CONFIG['performance']['time_threshold']:
                insights['performance_warnings'].append(
                    f"{stage} execution time exceeds threshold ({metrics['execution_time']}s)"
                )
            if metrics['memory_usage'] > PROCESSING_CONFIG['performance']['memory_threshold']:
                insights['performance_warnings'].append(
                    f"{stage} memory usage exceeds threshold ({metrics['memory_usage']} bytes)"
                )
        
        # Generate optimization suggestions
        if report['overall_performance']['memory_usage'] > PROCESSING_CONFIG['performance']['memory_threshold']:
            insights['optimization_suggestions'].append(
                "Consider implementing batch processing for large datasets"
            )
        
        # Analyze resource usage
        if report['overall_performance']['cpu_usage'] > PROCESSING_CONFIG['performance']['cpu_threshold']:
            insights['resource_usage'].append(
                "High CPU usage detected - consider parallel processing"
            )
        
        return insights
