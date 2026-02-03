import json
import networkx as nx
from typing import Dict, Any, List
from datetime import datetime
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class DataLineage:
    def __init__(self, config: Dict[str, Any] = None):
        self.config = config or PROCESSING_CONFIG['lineage']
        self.graph = nx.DiGraph()
        self.metadata = {}

    def track_data_source(self, source_id: str, 
                        source_type: str, 
                        metadata: Dict[str, Any]) -> None:
        """Track a data source"""
        self.graph.add_node(
            source_id,
            type=source_type,
            metadata=metadata,
            created_at=datetime.now().isoformat()
        )
        self.metadata[source_id] = metadata

    def track_data_flow(self, source_id: str, 
                       target_id: str, 
                       operation: str, 
                       metadata: Dict[str, Any]) -> None:
        """Track data flow between nodes"""
        self.graph.add_edge(
            source_id,
            target_id,
            operation=operation,
            metadata=metadata,
            timestamp=datetime.now().isoformat()
        )

    def get_lineage_graph(self) -> Dict[str, Any]:
        """Get the complete lineage graph"""
        graph_data = {
            'nodes': [],
            'edges': [],
            'metadata': self.metadata
        }
        
        for node in self.graph.nodes:
            graph_data['nodes'].append({
                'id': node,
                'type': self.graph.nodes[node]['type'],
                'created_at': self.graph.nodes[node]['created_at'],
                'metadata': self.graph.nodes[node]['metadata']
            })
        
        for edge in self.graph.edges:
            graph_data['edges'].append({
                'source': edge[0],
                'target': edge[1],
                'operation': self.graph.edges[edge]['operation'],
                'timestamp': self.graph.edges[edge]['timestamp'],
                'metadata': self.graph.edges[edge]['metadata']
            })
        
        return graph_data

    def get_data_path(self, source_id: str, 
                     target_id: str) -> List[Dict[str, Any]]:
        """Get the path between two nodes"""
        try:
            path = nx.shortest_path(self.graph, source_id, target_id)
            path_data = []
            
            for i in range(len(path) - 1):
                edge = (path[i], path[i + 1])
                path_data.append({
                    'source': path[i],
                    'target': path[i + 1],
                    'operation': self.graph.edges[edge]['operation'],
                    'timestamp': self.graph.edges[edge]['timestamp'],
                    'metadata': self.graph.edges[edge]['metadata']
                })
            
            return path_data
        except nx.NetworkXNoPath:
            return []

    def get_downstream_nodes(self, node_id: str) -> List[str]:
        """Get all downstream nodes"""
        return list(nx.descendants(self.graph, node_id))

    def get_upstream_nodes(self, node_id: str) -> List[str]:
        """Get all upstream nodes"""
        return list(nx.ancestors(self.graph, node_id))

    def create_lineage_report(self, node_id: str) -> Dict[str, Any]:
        """Create a lineage report for a node"""
        return {
            'node_id': node_id,
            'node_type': self.graph.nodes[node_id]['type'],
            'created_at': self.graph.nodes[node_id]['created_at'],
            'metadata': self.graph.nodes[node_id]['metadata'],
            'upstream': self.get_upstream_nodes(node_id),
            'downstream': self.get_downstream_nodes(node_id),
            'operations': self.get_data_path(node_id, node_id),
            'timestamp': datetime.now().isoformat()
        }

    def visualize_lineage(self, node_id: str = None) -> str:
        """Create a visualization of the lineage graph"""
        import plotly.graph_objects as go
        
        if node_id:
            subgraph = self.graph.subgraph(
                nx.descendants(self.graph, node_id).union({node_id})
            )
        else:
            subgraph = self.graph
        
        pos = nx.spring_layout(subgraph)
        
        edge_x = []
        edge_y = []
        for edge in subgraph.edges():
            x0, y0 = pos[edge[0]]
            x1, y1 = pos[edge[1]]
            edge_x.extend([x0, x1, None])
            edge_y.extend([y0, y1, None])
        
        edge_trace = go.Scatter(
            x=edge_x, y=edge_y,
            line=dict(width=0.5, color='#888'),
            hoverinfo='none',
            mode='lines'
        )
        
        node_x = []
        node_y = []
        node_text = []
        for node in subgraph.nodes():
            x, y = pos[node]
            node_x.append(x)
            node_y.append(y)
            node_text.append(f"Node: {node}<br>Type: {subgraph.nodes[node]['type']}")
        
        node_trace = go.Scatter(
            x=node_x, y=node_y,
            mode='markers',
            hoverinfo='text',
            text=node_text,
            marker=dict(
                showscale=True,
                colorscale='YlGnBu',
                size=10,
                colorbar=dict(
                    thickness=15,
                    title='Node Connections',
                    xanchor='left',
                    titleside='right'
                ),
                line_width=2
            )
        )
        
        fig = go.Figure(
            data=[edge_trace, node_trace],
            layout=go.Layout(
                title='Data Lineage Graph',
                showlegend=False,
                hovermode='closest',
                margin=dict(b=20,l=5,r=5,t=40),
                xaxis=dict(showgrid=False, zeroline=False, showticklabels=False),
                yaxis=dict(showgrid=False, zeroline=False, showticklabels=False)
            )
        )
        
        return fig.to_html(full_html=False)

    def track_data_transformation(self, source_id: str, 
                                target_id: str, 
                                operation: str, 
                                parameters: Dict[str, Any]) -> None:
        """Track a data transformation operation"""
        self.track_data_flow(
            source_id,
            target_id,
            operation,
            {
                'parameters': parameters,
                'operation_type': 'transformation',
                'timestamp': datetime.now().isoformat()
            }
        )

    def track_data_aggregation(self, source_ids: List[str], 
                             target_id: str, 
                             operation: str, 
                             parameters: Dict[str, Any]) -> None:
        """Track data aggregation operation"""
        for source_id in source_ids:
            self.track_data_flow(
                source_id,
                target_id,
                operation,
                {
                    'parameters': parameters,
                    'operation_type': 'aggregation',
                    'timestamp': datetime.now().isoformat()
                }
            )

    def track_data_split(self, source_id: str, 
                        target_ids: List[str], 
                        operation: str, 
                        parameters: Dict[str, Any]) -> None:
        """Track data split operation"""
        for target_id in target_ids:
            self.track_data_flow(
                source_id,
                target_id,
                operation,
                {
                    'parameters': parameters,
                    'operation_type': 'split',
                    'timestamp': datetime.now().isoformat()
                }
            )

    def get_transformation_history(self, node_id: str) -> List[Dict[str, Any]]:
        """Get transformation history for a node"""
        history = []
        
        # Get all incoming edges
        for edge in self.graph.in_edges(node_id):
            history.append({
                'source': edge[0],
                'operation': self.graph.edges[edge]['operation'],
                'parameters': self.graph.edges[edge]['metadata']['parameters'],
                'timestamp': self.graph.edges[edge]['metadata']['timestamp']
            })
        
        return sorted(history, key=lambda x: x['timestamp'])
