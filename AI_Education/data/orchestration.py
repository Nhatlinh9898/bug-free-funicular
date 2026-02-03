import json
import asyncio
import logging
from typing import Dict, Any, List, Callable
from datetime import datetime
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from lineage import DataLineage
from metadata import DataMetadata
from automation import DataAutomation

class DataOrchestrator:
    def __init__(self, config: Dict[str, Any] = None):
        self.config = config or PROCESSING_CONFIG['orchestration']
        self.logger = self._setup_logger()
        self.lineage = DataLineage()
        self.metadata = DataMetadata()
        self.automation = DataAutomation()
        self.workflows = {}
        self.tasks = {}

    def _setup_logger(self) -> logging.Logger:
        """Setup logging for orchestration"""
        logger = logging.getLogger('data_orchestrator')
        logger.setLevel(logging.INFO)
        
        formatter = logging.Formatter('%(asctime)s - %(name)s - %(levelname)s - %(message)s')
        
        # File handler
        file_handler = logging.FileHandler(self.config['log_file'])
        file_handler.setFormatter(formatter)
        logger.addHandler(file_handler)
        
        # Console handler
        console_handler = logging.StreamHandler()
        console_handler.setFormatter(formatter)
        logger.addHandler(console_handler)
        
        return logger

    def create_workflow(self, workflow_id: str, 
                       steps: List[Dict[str, Any]], 
                       dependencies: Dict[str, List[str]] = None) -> None:
        """Create a new workflow"""
        if dependencies is None:
            dependencies = {}
        
        self.workflows[workflow_id] = {
            'steps': steps,
            'dependencies': dependencies,
            'status': 'created',
            'created_at': datetime.now().isoformat()
        }
        
        self.logger.info(f"Workflow {workflow_id} created")

    async def execute_workflow(self, workflow_id: str, 
                             data: Dict[str, Any] = None) -> Dict[str, Any]:
        """Execute a workflow"""
        workflow = self.workflows[workflow_id]
        results = {}
        
        # Track workflow execution
        self.lineage.track_data_source(
            f"workflow_{workflow_id}",
            "workflow",
            {
                'steps': len(workflow['steps']),
                'dependencies': workflow['dependencies']
            }
        )
        
        # Execute steps in order of dependencies
        for step in workflow['steps']:
            step_id = step['id']
            dependencies = workflow['dependencies'].get(step_id, [])
            
            # Wait for dependencies
            await self._wait_for_dependencies(dependencies, results)
            
            # Execute step
            try:
                result = await self._execute_step(step, data)
                results[step_id] = result
                
                # Track step execution
                self.lineage.track_data_flow(
                    f"workflow_{workflow_id}",
                    f"step_{step_id}",
                    step['type'],
                    {
                        'status': 'completed',
                        'result': result
                    }
                )
                
                self.logger.info(f"Step {step_id} completed successfully")
            except Exception as e:
                self.logger.error(f"Step {step_id} failed: {str(e)}")
                results[step_id] = {'error': str(e)}
                break
        
        return results

    async def _wait_for_dependencies(self, dependencies: List[str], 
                                   results: Dict[str, Any]) -> None:
        """Wait for dependent steps to complete"""
        for dep in dependencies:
            if dep not in results:
                await asyncio.sleep(0.1)  # Wait briefly before checking again

    async def _execute_step(self, step: Dict[str, Any], 
                           data: Dict[str, Any]) -> Dict[str, Any]:
        """Execute a single step"""
        step_type = step['type']
        
        if step_type == 'data_processing':
            return await self._execute_data_processing(step, data)
        elif step_type == 'data_validation':
            return await self._execute_data_validation(step, data)
        elif step_type == 'data_transformation':
            return await self._execute_data_transformation(step, data)
        elif step_type == 'data_storage':
            return await self._execute_data_storage(step, data)
        else:
            raise ValueError(f"Unknown step type: {step_type}")

    async def _execute_data_processing(self, step: Dict[str, Any], 
                                     data: Dict[str, Any]) -> Dict[str, Any]:
        """Execute data processing step"""
        processor = step['processor']
        return await processor.process(data)

    async def _execute_data_validation(self, step: Dict[str, Any], 
                                     data: Dict[str, Any]) -> Dict[str, Any]:
        """Execute data validation step"""
        validator = step['validator']
        return validator.validate(data)

    async def _execute_data_transformation(self, step: Dict[str, Any], 
                                        data: Dict[str, Any]) -> Dict[str, Any]:
        """Execute data transformation step"""
        transformer = step['transformer']
        return transformer.transform(data)

    async def _execute_data_storage(self, step: Dict[str, Any], 
                                  data: Dict[str, Any]) -> Dict[str, Any]:
        """Execute data storage step"""
        storage = step['storage']
        return await storage.store(data)

    def create_task(self, task_id: str, 
                   workflow_id: str, 
                   parameters: Dict[str, Any]) -> None:
        """Create a new task"""
        self.tasks[task_id] = {
            'workflow_id': workflow_id,
            'parameters': parameters,
            'status': 'pending',
            'created_at': datetime.now().isoformat()
        }
        
        self.logger.info(f"Task {task_id} created")

    async def execute_task(self, task_id: str) -> Dict[str, Any]:
        """Execute a task"""
        task = self.tasks[task_id]
        workflow_id = task['workflow_id']
        parameters = task['parameters']
        
        try:
            # Execute workflow
            result = await self.execute_workflow(workflow_id, parameters)
            
            # Update task status
            self.tasks[task_id]['status'] = 'completed'
            self.tasks[task_id]['result'] = result
            self.tasks[task_id]['completed_at'] = datetime.now().isoformat()
            
            self.logger.info(f"Task {task_id} completed successfully")
            return result
        except Exception as e:
            self.tasks[task_id]['status'] = 'failed'
            self.tasks[task_id]['error'] = str(e)
            self.logger.error(f"Task {task_id} failed: {str(e)}")
            raise

    def create_pipeline(self, pipeline_id: str, 
                       workflows: List[str], 
                       parameters: Dict[str, Any]) -> None:
        """Create a pipeline of workflows"""
        self.workflows[pipeline_id] = {
            'type': 'pipeline',
            'workflows': workflows,
            'parameters': parameters,
            'status': 'created',
            'created_at': datetime.now().isoformat()
        }
        
        self.logger.info(f"Pipeline {pipeline_id} created")

    async def execute_pipeline(self, pipeline_id: str) -> Dict[str, Any]:
        """Execute a pipeline of workflows"""
        pipeline = self.workflows[pipeline_id]
        results = {}
        
        for workflow_id in pipeline['workflows']:
            try:
                result = await self.execute_workflow(workflow_id, pipeline['parameters'])
                results[workflow_id] = result
            except Exception as e:
                self.logger.error(f"Workflow {workflow_id} failed in pipeline: {str(e)}")
                results[workflow_id] = {'error': str(e)}
                break
        
        return results

    def monitor_workflows(self) -> Dict[str, Any]:
        """Monitor all workflows"""
        status = {}
        
        for workflow_id, workflow in self.workflows.items():
            status[workflow_id] = {
                'status': workflow['status'],
                'created_at': workflow['created_at'],
                'steps': len(workflow['steps'])
            }
        
        return status

    def monitor_tasks(self) -> Dict[str, Any]:
        """Monitor all tasks"""
        status = {}
        
        for task_id, task in self.tasks.items():
            status[task_id] = {
                'status': task['status'],
                'created_at': task['created_at'],
                'workflow_id': task['workflow_id']
            }
        
        return status
