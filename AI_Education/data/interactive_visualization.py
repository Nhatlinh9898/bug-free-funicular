import pandas as pd
import plotly.express as px
import plotly.graph_objects as go
from typing import Dict, Any, List
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS
from analysis import DataAnalyzer

class InteractiveVisualizer:
    def __init__(self, dataset_type: str, version: str):
        self.dataset_type = dataset_type
        self.version = version
        self.config = DATASET_CONFIGS[dataset_type][version]
        self.analyzer = DataAnalyzer(dataset_type, version)

    def create_interactive_dashboard(self, data: pd.DataFrame) -> Dict[str, Any]:
        """Create interactive dashboard with multiple visualizations"""
        dashboard = {}
        
        # Create numerical distributions
        numerical_cols = [col for col in data.columns if data[col].dtype != 'object']
        for col in numerical_cols:
            fig = px.histogram(data, x=col, marginal="box")
            dashboard[f'dist_{col}'] = fig.to_html(full_html=False)
        
        # Create correlation heatmap
        corr_matrix = data.corr()
        fig = px.imshow(corr_matrix, color_continuous_scale='RdBu_r')
        dashboard['correlation_heatmap'] = fig.to_html(full_html=False)
        
        # Create time series plots
        time_cols = [col for col in data.columns if 'time' in col.lower()]
        for time_col in time_cols:
            for col in numerical_cols:
                fig = px.line(data, x=time_col, y=col)
                dashboard[f'timeseries_{time_col}_{col}'] = fig.to_html(full_html=False)
        
        # Create scatter plots for numerical features
        for i in range(len(numerical_cols)):
            for j in range(i + 1, len(numerical_cols)):
                col1 = numerical_cols[i]
                col2 = numerical_cols[j]
                fig = px.scatter(data, x=col1, y=col2, trendline="ols")
                dashboard[f'scatter_{col1}_{col2}'] = fig.to_html(full_html=False)
        
        return dashboard

    def create_interactive_map(self, data: pd.DataFrame, 
                             lat_col: str, lon_col: str, 
                             size_col: str = None, color_col: str = None) -> str:
        """Create interactive map visualization"""
        fig = px.scatter_mapbox(
            data,
            lat=lat_col,
            lon=lon_col,
            size=size_col,
            color=color_col,
            zoom=10,
            height=600
        )
        fig.update_layout(mapbox_style="open-street-map")
        return fig.to_html(full_html=False)

    def create_interactive_timeseries(self, data: pd.DataFrame, 
                                    time_col: str, value_col: str) -> str:
        """Create interactive time series visualization"""
        fig = px.line(
            data,
            x=time_col,
            y=value_col,
            title=f"Time Series of {value_col}",
            template="plotly_dark"
        )
        fig.update_xaxes(rangeslider_visible=True)
        return fig.to_html(full_html=False)

    def create_interactive_correlation_matrix(self, data: pd.DataFrame) -> str:
        """Create interactive correlation matrix"""
        corr_matrix = data.corr()
        fig = px.imshow(
            corr_matrix,
            labels=dict(color="Correlation"),
            color_continuous_scale='RdBu_r'
        )
        return fig.to_html(full_html=False)

    def create_interactive_distribution(self, data: pd.DataFrame, 
                                      feature: str, 
                                      bins: int = 30) -> str:
        """Create interactive distribution plot"""
        fig = px.histogram(
            data,
            x=feature,
            marginal="box",
            nbins=bins,
            title=f"Distribution of {feature}"
        )
        return fig.to_html(full_html=False)

    def create_interactive_boxplot(self, data: pd.DataFrame, 
                                 x: str, y: str) -> str:
        """Create interactive boxplot"""
        fig = px.box(
            data,
            x=x,
            y=y,
            points="all",
            title=f"Boxplot of {y} by {x}"
        )
        return fig.to_html(full_html=False)

    def create_interactive_scatter_matrix(self, data: pd.DataFrame, 
                                        dimensions: List[str]) -> str:
        """Create interactive scatter matrix"""
        fig = px.scatter_matrix(
            data,
            dimensions=dimensions,
            title="Scatter Matrix"
        )
        return fig.to_html(full_html=False)

    def create_interactive_pie_chart(self, data: pd.DataFrame, 
                                    values: str, names: str) -> str:
        """Create interactive pie chart"""
        fig = px.pie(
            data,
            values=values,
            names=names,
            title=f"Pie Chart of {names}"
        )
        return fig.to_html(full_html=False)

    def create_interactive_bar_chart(self, data: pd.DataFrame, 
                                    x: str, y: str) -> str:
        """Create interactive bar chart"""
        fig = px.bar(
            data,
            x=x,
            y=y,
            title=f"Bar Chart of {y} by {x}"
        )
        return fig.to_html(full_html=False)
