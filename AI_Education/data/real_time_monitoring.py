import asyncio
import json
import websockets
import aiohttp
from typing import Dict, Any, List
from datetime import datetime
from monitoring import DataMonitor
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class RealTimeMonitor:
    def __init__(self, dataset_type: str, version: str, 
                config: Dict[str, Any] = None):
        self.dataset_type = dataset_type
        self.version = version
        self.config = config or PROCESSING_CONFIG['real_time_monitoring']
        self.monitor = DataMonitor(dataset_type, version)
        self.metrics = {}
        self.alerts = []
        self.websocket_clients = set()

    async def start_monitoring(self, data_stream: AsyncGenerator[Dict[str, Any], None]) -> None:
        """Start real-time monitoring"""
        async for data in data_stream:
            try:
                # Process data
                df = pd.DataFrame([data])
                
                # Calculate metrics
                metrics = self.monitor.monitor_data_quality(df)
                
                # Detect drift
                if self.metrics:
                    drift_metrics = self.monitor.detect_drift(df, pd.DataFrame([self.metrics]))
                else:
                    drift_metrics = None
                
                # Generate report
                report = self.monitor.create_monitoring_report(df)
                
                # Generate alerts
                alerts = self.monitor.alert_on_anomalies(report)
                
                # Update metrics
                self.metrics.update(metrics)
                
                # Broadcast to websocket clients
                await self._broadcast_report(report, drift_metrics, alerts)
                
                # Store metrics
                await self._store_metrics(report)
                
                # Handle alerts
                await self._handle_alerts(alerts)
                
            except Exception as e:
                self._log_error(f"Monitoring error: {str(e)}")

    async def _broadcast_report(self, report: Dict[str, Any], 
                              drift_metrics: Dict[str, Any], 
                              alerts: List[str]) -> None:
        """Broadcast monitoring report to websocket clients"""
        message = {
            'report': report,
            'drift_metrics': drift_metrics,
            'alerts': alerts,
            'timestamp': datetime.now().isoformat()
        }
        
        for client in self.websocket_clients:
            try:
                await client.send(json.dumps(message))
            except Exception as e:
                self._log_error(f"WebSocket broadcast error: {str(e)}")

    async def _store_metrics(self, report: Dict[str, Any]) -> None:
        """Store metrics in monitoring storage"""
        try:
            async with aiohttp.ClientSession() as session:
                async with session.post(
                    self.config['storage_url'],
                    json=report
                ) as response:
                    if response.status != 200:
                        self._log_error(f"Metrics storage failed: {response.status}")
        except Exception as e:
            self._log_error(f"Metrics storage error: {str(e)}")

    async def _handle_alerts(self, alerts: List[str]) -> None:
        """Handle monitoring alerts"""
        if alerts:
            for alert in alerts:
                # Send alert notification
                await self._send_alert(alert)
                
                # Store alert
                await self._store_alert(alert)

    async def _send_alert(self, alert: str) -> None:
        """Send alert notification"""
        try:
            async with aiohttp.ClientSession() as session:
                async with session.post(
                    self.config['alert_url'],
                    json={'alert': alert}
                ) as response:
                    if response.status != 200:
                        self._log_error(f"Alert sending failed: {response.status}")
        except Exception as e:
            self._log_error(f"Alert sending error: {str(e)}")

    async def _store_alert(self, alert: str) -> None:
        """Store alert in database"""
        try:
            async with aiohttp.ClientSession() as session:
                async with session.post(
                    self.config['alert_storage_url'],
                    json={
                        'alert': alert,
                        'timestamp': datetime.now().isoformat(),
                        'dataset_type': self.dataset_type,
                        'version': self.version
                    }
                ) as response:
                    if response.status != 200:
                        self._log_error(f"Alert storage failed: {response.status}")
        except Exception as e:
            self._log_error(f"Alert storage error: {str(e)}")

    async def start_websocket_server(self, host: str = 'localhost', 
                                    port: int = 8765) -> None:
        """Start websocket server for real-time monitoring"""
        async def handler(websocket, path):
            self.websocket_clients.add(websocket)
            try:
                async for message in websocket:
                    data = json.loads(message)
                    if data.get('type') == 'subscribe':
                        await websocket.send(json.dumps({
                            'type': 'subscription_confirmed',
                            'timestamp': datetime.now().isoformat()
                        }))
            finally:
                self.websocket_clients.remove(websocket)
        
        server = await websockets.serve(handler, host, port)
        await server.wait_closed()

    def _log_error(self, message: str) -> None:
        """Log monitoring errors"""
        import logging
        logger = logging.getLogger('real_time_monitor')
        logger.error(message)

    async def create_dashboard_data(self, window_size: int = 100) -> Dict[str, Any]:
        """Create data for real-time dashboard"""
        # Get recent metrics
        async with aiohttp.ClientSession() as session:
            async with session.get(
                f"{self.config['storage_url']}/recent?window={window_size}"
            ) as response:
                metrics = await response.json()
        
        # Calculate trends
        trends = self._calculate_trends(metrics)
        
        # Get recent alerts
        async with aiohttp.ClientSession() as session:
            async with session.get(
                f"{self.config['alert_storage_url']}/recent?window={window_size}"
            ) as response:
                alerts = await response.json()
        
        return {
            'metrics': metrics,
            'trends': trends,
            'alerts': alerts,
            'timestamp': datetime.now().isoformat()
        }

    def _calculate_trends(self, metrics: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Calculate trends from metrics"""
        trends = {}
        
        for metric in metrics[0].keys():
            values = [m[metric] for m in metrics]
            
            # Calculate slope
            x = np.arange(len(values))
            y = np.array(values)
            slope, _ = np.polyfit(x, y, 1)
            
            trends[metric] = {
                'slope': slope,
                'direction': 'up' if slope > 0 else 'down',
                'strength': abs(slope)
            }
        
        return trends

    async def create_alert_dashboard(self, window_size: int = 24) -> Dict[str, Any]:
        """Create alert dashboard"""
        # Get recent alerts
        async with aiohttp.ClientSession() as session:
            async with session.get(
                f"{self.config['alert_storage_url']}/recent?window={window_size}"
            ) as response:
                alerts = await response.json()
        
        # Group alerts by type
        alert_types = {}
        for alert in alerts:
            alert_type = alert['type']
            if alert_type not in alert_types:
                alert_types[alert_type] = []
            alert_types[alert_type].append(alert)
        
        return {
            'alert_types': alert_types,
            'total_alerts': len(alerts),
            'timestamp': datetime.now().isoformat()
        }

    async def create_performance_dashboard(self, window_size: int = 60) -> Dict[str, Any]:
        """Create performance dashboard"""
        # Get recent metrics
        async with aiohttp.ClientSession() as session:
            async with session.get(
                f"{self.config['storage_url']}/recent?window={window_size}"
            ) as response:
                metrics = await response.json()
        
        # Calculate performance metrics
        performance = {
            'response_time': self._calculate_response_time(metrics),
            'throughput': self._calculate_throughput(metrics),
            'error_rate': self._calculate_error_rate(metrics)
        }
        
        return {
            'performance': performance,
            'timestamp': datetime.now().isoformat()
        }

    def _calculate_response_time(self, metrics: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Calculate response time metrics"""
        response_times = [m['response_time'] for m in metrics if 'response_time' in m]
        return {
            'mean': np.mean(response_times),
            'std': np.std(response_times),
            '95th_percentile': np.percentile(response_times, 95)
        }

    def _calculate_throughput(self, metrics: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Calculate throughput metrics"""
        timestamps = [datetime.fromisoformat(m['timestamp']) for m in metrics]
        time_diffs = [(t - timestamps[0]).total_seconds() for t in timestamps]
        return {
            'requests_per_second': len(metrics) / (time_diffs[-1] if time_diffs else 1)
        }

    def _calculate_error_rate(self, metrics: List[Dict[str, Any]]) -> Dict[str, Any]:
        """Calculate error rate"""
        errors = [m for m in metrics if m.get('error')]
        return {
            'error_rate': len(errors) / len(metrics) if metrics else 0,
            'error_types': {e['error_type'] for e in errors}
        }
