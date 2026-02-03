import asyncio
import json
import websockets
import aiohttp
from typing import Dict, Any, List, AsyncGenerator
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from validation import DataValidator
from preprocessing import DataPreprocessor

class DataStreamer:
    def __init__(self, stream_config: Dict[str, Any] = None):
        self.stream_config = stream_config or PROCESSING_CONFIG['streaming']
        self.validator = DataValidator()
        self.preprocessor = DataPreprocessor()

    async def stream_from_websocket(self, uri: str) -> AsyncGenerator[Dict[str, Any], None]:
        """Stream data from a websocket"""
        async with websockets.connect(uri) as websocket:
            while True:
                try:
                    data = await websocket.recv()
                    yield json.loads(data)
                except Exception as e:
                    print(f"Error in websocket stream: {e}")
                    break

    async def stream_from_http(self, url: str, interval: float = 1.0) -> AsyncGenerator[Dict[str, Any], None]:
        """Stream data from an HTTP endpoint"""
        async with aiohttp.ClientSession() as session:
            while True:
                try:
                    async with session.get(url) as response:
                        data = await response.json()
                        yield data
                    await asyncio.sleep(interval)
                except Exception as e:
                    print(f"Error in HTTP stream: {e}")
                    break

    async def process_stream(self, stream: AsyncGenerator[Dict[str, Any], None], 
                           batch_size: int = 100) -> AsyncGenerator[List[Dict[str, Any]], None]:
        """Process streaming data in batches"""
        batch = []
        async for data in stream:
            try:
                # Validate data
                if not self.validator.validate_data(pd.DataFrame([data])):
                    continue
                
                # Preprocess data
                processed = self.preprocessor.preprocess(pd.DataFrame([data]))
                
                batch.append(processed.to_dict('records')[0])
                
                if len(batch) >= batch_size:
                    yield batch
                    batch = []
            except Exception as e:
                print(f"Error processing stream data: {e}")
                continue
        
        if batch:
            yield batch

    async def stream_to_websocket(self, data: AsyncGenerator[List[Dict[str, Any]], None], 
                                uri: str) -> None:
        """Stream processed data to a websocket"""
        async with websockets.connect(uri) as websocket:
            async for batch in data:
                try:
                    await websocket.send(json.dumps(batch))
                except Exception as e:
                    print(f"Error sending to websocket: {e}")
                    break

    async def stream_to_http(self, data: AsyncGenerator[List[Dict[str, Any]], None], 
                           url: str) -> None:
        """Stream processed data to an HTTP endpoint"""
        async with aiohttp.ClientSession() as session:
            async for batch in data:
                try:
                    async with session.post(url, json=batch) as response:
                        if response.status != 200:
                            print(f"Error sending to HTTP endpoint: {response.status}")
                except Exception as e:
                    print(f"Error sending to HTTP endpoint: {e}")
                    break

    async def create_stream_pipeline(self, source: str, target: str, 
                                   source_config: Dict[str, Any], 
                                   target_config: Dict[str, Any]) -> None:
        """Create a complete streaming pipeline"""
        # Create source stream
        if source == 'websocket':
            source_stream = self.stream_from_websocket(source_config['uri'])
        elif source == 'http':
            source_stream = self.stream_from_http(source_config['url'], source_config.get('interval', 1.0))
        
        # Process stream
        processed_stream = self.process_stream(source_stream, source_config.get('batch_size', 100))
        
        # Create target stream
        if target == 'websocket':
            await self.stream_to_websocket(processed_stream, target_config['uri'])
        elif target == 'http':
            await self.stream_to_http(processed_stream, target_config['url'])

    async def monitor_stream(self, stream: AsyncGenerator[List[Dict[str, Any]], None], 
                           metrics: List[str]) -> Dict[str, Any]:
        """Monitor streaming data metrics"""
        stats = {metric: [] for metric in metrics}
        
        async for batch in stream:
            for metric in metrics:
                if metric in batch[0]:
                    stats[metric].extend([item[metric] for item in batch])
        
        return {
            'metrics': stats,
            'summary': {
                metric: {
                    'mean': np.mean(values),
                    'std': np.std(values),
                    'min': min(values),
                    'max': max(values)
                } for metric, values in stats.items()
            }
        }

    async def create_stream_processor(self, source: str, target: str, 
                                    source_config: Dict[str, Any], 
                                    target_config: Dict[str, Any], 
                                    metrics: List[str] = None) -> None:
        """Create a complete stream processor with monitoring"""
        # Create source stream
        if source == 'websocket':
            source_stream = self.stream_from_websocket(source_config['uri'])
        elif source == 'http':
            source_stream = self.stream_from_http(source_config['url'], source_config.get('interval', 1.0))
        
        # Process stream
        processed_stream = self.process_stream(source_stream, source_config.get('batch_size', 100))
        
        # Monitor stream if metrics are provided
        if metrics:
            monitoring_task = asyncio.create_task(
                self.monitor_stream(processed_stream, metrics)
            )
        
        # Create target stream
        if target == 'websocket':
            target_task = asyncio.create_task(
                self.stream_to_websocket(processed_stream, target_config['uri'])
            )
        elif target == 'http':
            target_task = asyncio.create_task(
                self.stream_to_http(processed_stream, target_config['url'])
            )
        
        # Wait for tasks to complete
        await asyncio.gather(target_task)
        
        # Get monitoring results if available
        if metrics:
            monitoring_results = await monitoring_task
            print(f"Stream monitoring results: {monitoring_results}")
