"""
Evaluation Metrics for Vietnamese Language Processing

This module provides various evaluation metrics for assessing the quality of
Vietnamese language models, embeddings, and other NLP components.
"""

import numpy as np
from typing import List, Dict, Any, Optional, Tuple, Union, Callable
from dataclasses import dataclass, field
import math
import warnings

# Try to import optional dependencies
try:
    import Levenshtein
    LEVENSHTEIN_AVAILABLE = True
except ImportError:
    LEVENSHTEIN_AVAILABLE = False
    warnings.warn(
        "python-Levenshtein package not found. Some metrics will be slower. "
        "Install with: pip install python-Levenshtein"
    )

try:
    from sklearn.metrics import (
        accuracy_score, precision_score, recall_score, f1_score,
        classification_report, confusion_matrix, roc_auc_score,
        average_precision_score, precision_recall_curve, roc_curve,
        mean_squared_error, mean_absolute_error, r2_score
    )
    SKLEARN_AVAILABLE = True
except ImportError:
    SKLEARN_AVAILABLE = False
    warnings.warn(
        "scikit-learn package not found. Some metrics will not be available. "
        "Install with: pip install scikit-learn"
    )

@dataclass
class MetricResult:
    """Container for metric results with additional metadata."""
    name: str
    value: float
    higher_is_better: bool = True
    metadata: Dict[str, Any] = field(default_factory=dict)
    
    def __str__(self) -> str:
        """Return a string representation of the metric result."""
        direction = "↑" if self.higher_is_better else "↓"
        return f"{self.name}: {self.value:.4f} {direction}"

class TextMetrics:
    """
    A collection of text metrics for evaluating Vietnamese language processing tasks.
    """
    
    @staticmethod
    def levenshtein_similarity(s1: str, s2: str) -> float:
        """
        Calculate the Levenshtein similarity between two strings.
        
        Args:
            s1: First string
            s2: Second string
            
        Returns:
            Similarity score between 0 and 1, where 1 means identical
        """
        if not s1 and not s2:
            return 1.0
            
        if LEVENSHTEIN_AVAILABLE:
            distance = Levenshtein.distance(s1, s2)
        else:
            # Fallback to pure Python implementation
            if len(s1) < len(s2):
                return TextMetrics.levenshtein_similarity(s2, s1)
                
            if not s2:
                return 0.0
                
            previous_row = range(len(s2) + 1)
            for i, c1 in enumerate(s1):
                current_row = [i + 1]
                for j, c2 in enumerate(s2):
                    insertions = previous_row[j + 1] + 1
                    deletions = current_row[j] + 1
                    substitutions = previous_row[j] + (c1 != c2)
                    current_row.append(min(insertions, deletions, substitutions))
                previous_row = current_row
                
            distance = previous_row[-1]
        
        max_len = max(len(s1), len(s2))
        return 1.0 - (distance / max_len)
    
    @staticmethod
    def jaccard_similarity(s1: str, s2: str, ngram: int = 1) -> float:
        """
        Calculate the Jaccard similarity between two strings using n-grams.
        
        Args:
            s1: First string
            s2: Second string
            ngram: Size of n-grams to use (default: 1 for character-level)
            
        Returns:
            Jaccard similarity score between 0 and 1
        """
        def get_ngrams(text, n):
            return [text[i:i+n] for i in range(len(text)-n+1)]
            
        if not s1 and not s2:
            return 1.0
            
        set1 = set(get_ngrams(s1, ngram))
        set2 = set(get_ngrams(s2, ngram))
        
        if not set1 and not set2:
            return 1.0
            
        intersection = len(set1.intersection(set2))
        union = len(set1.union(set2))
        
        return intersection / union if union > 0 else 0.0
    
    @staticmethod
    def cosine_similarity(vec1: np.ndarray, vec2: np.ndarray) -> float:
        """
        Calculate the cosine similarity between two vectors.
        
        Args:
            vec1: First vector
            vec2: Second vector
            
        Returns:
            Cosine similarity between -1 and 1
        """
        vec1 = np.asarray(vec1, dtype=float)
        vec2 = np.asarray(vec2, dtype=float)
        
        if vec1.shape != vec2.shape:
            raise ValueError("Input vectors must have the same shape")
            
        dot_product = np.dot(vec1, vec2)
        norm1 = np.linalg.norm(vec1)
        norm2 = np.linalg.norm(vec2)
        
        if norm1 == 0 or norm2 == 0:
            return 0.0
            
        return dot_product / (norm1 * norm2)
    
    @staticmethod
    def bleu_score(
        candidate: str,
        references: List[str],
        weights: Optional[List[float]] = None,
        smoothing: bool = True
    ) -> float:
        """
        Calculate BLEU score for a candidate translation against one or more references.
        
        Args:
            candidate: Candidate translation
            references: List of reference translations
            weights: Weights for n-gram precisions (default: [0.25, 0.25, 0.25, 0.25])
            smoothing: Whether to apply smoothing (recommended for short texts)
            
        Returns:
            BLEU score between 0 and 1
        """
        if not candidate or not references or not all(references):
            return 0.0
            
        if weights is None:
            weights = [0.25] * 4  # Default BLEU-4
            
        candidate_tokens = candidate.split()
        reference_tokens_list = [ref.split() for ref in references]
        
        # Clipping the maximum n-gram order to the length of the candidate
        max_n = min(len(weights), len(candidate_tokens))
        if max_n == 0:
            return 0.0
            
        weights = weights[:max_n]
        
        # Calculate modified n-gram precision
        p_n = []
        for n in range(1, max_n + 1):
            # Get n-grams for candidate
            candidate_ngrams = {}
            for i in range(len(candidate_tokens) - n + 1):
                ngram = tuple(candidate_tokens[i:i+n])
                candidate_ngrams[ngram] = candidate_ngrams.get(ngram, 0) + 1
                
            if not candidate_ngrams:
                p_n.append(0)
                continue
                
            # Get max counts for each n-gram across references
            max_counts = {}
            for ref_tokens in reference_tokens_list:
                ref_ngrams = {}
                for i in range(len(ref_tokens) - n + 1):
                    ngram = tuple(ref_tokens[i:i+n])
                    ref_ngrams[ngram] = ref_ngrams.get(ngram, 0) + 1
                
                for ngram in candidate_ngrams:
                    max_counts[ngram] = max(
                        max_counts.get(ngram, 0),
                        ref_ngrams.get(ngram, 0)
                    )
            
            # Clip counts and compute precision
            clipped_counts = []
            for ngram, count in candidate_ngrams.items():
                clipped = min(count, max_counts.get(ngram, 0))
                clipped_counts.append(clipped)
                
            total_clipped = sum(clipped_counts)
            total = sum(candidate_ngrams.values())
            
            p_n.append(total_clipped / total if total > 0 else 0)
        
        # Compute geometric mean of the n-gram precisions
        if all(p == 0 for p in p_n):
            return 0.0
            
        # Apply smoothing if needed (add 1 to numerator and denominator for n-grams with zero counts)
        if smoothing:
            p_n = [(p * i + 1) / (i + 1) for i, p in enumerate(p_n)]
            
        # Compute weighted geometric mean
        log_p_n = [w * math.log(p) if p > 0 else float('-inf') for w, p in zip(weights, p_n)]
        log_bleu = sum(log_p_n)
        
        # Brevity penalty
        c = len(candidate_tokens)
        r = min(len(ref_tokens) for ref_tokens in reference_tokens_list)
        brevity_penalty = 1.0 if c > r else math.exp(1 - r / c) if c > 0 else 0.0
        
        return brevity_penalty * math.exp(log_bleu)
    
    @staticmethod
    def rouge_l_score(candidate: str, reference: str, beta: float = 1.0) -> float:
        """
        Calculate ROUGE-L (Longest Common Subsequence) score.
        
        Args:
            candidate: Candidate text
            reference: Reference text
            beta: Beta parameter for F-measure (beta -> 0: precision, beta -> inf: recall)
            
        Returns:
            ROUGE-L F1 score between 0 and 1
        """
        def lcs_length(s1, s2):
            """Compute length of longest common subsequence."""
            m, n = len(s1), len(s2)
            dp = [[0] * (n + 1) for _ in range(m + 1)]
            
            for i in range(1, m + 1):
                for j in range(1, n + 1):
                    if s1[i-1] == s2[j-1]:
                        dp[i][j] = dp[i-1][j-1] + 1
                    else:
                        dp[i][j] = max(dp[i-1][j], dp[i][j-1])
                        
            return dp[m][n]
        
        candidate_tokens = candidate.split()
        reference_tokens = reference.split()
        
        if not candidate_tokens or not reference_tokens:
            return 0.0
            
        lcs = lcs_length(candidate_tokens, reference_tokens)
        precision = lcs / len(candidate_tokens)
        recall = lcs / len(reference_tokens)
        
        # Handle edge cases
        if precision == 0 and recall == 0:
            return 0.0
            
        # F-measure
        beta_sq = beta ** 2
        f_score = ((1 + beta_sq) * precision * recall) / (beta_sq * precision + recall + 1e-10)
        
        return f_score
    
    @staticmethod
    def perplexity(
        log_probs: List[float],
        lengths: Optional[List[int]] = None
    ) -> float:
        """
        Calculate perplexity from log probabilities.
        
        Args:
            log_probs: List of log probabilities for each token
            lengths: Lengths of each sequence (for batch processing)
            
        Returns:
            Perplexity score (lower is better)
        """
        if not log_probs:
            return float('inf')
            
        if lengths is None:
            lengths = [len(log_probs)]
            log_probs = [log_probs]
            
        total_log_prob = 0.0
        total_tokens = 0
        
        for seq_log_probs, seq_len in zip(log_probs, lengths):
            if seq_len == 0:
                continue
                
            # Sum log probabilities for the sequence
            seq_log_prob = sum(seq_log_probs[:seq_len])
            total_log_prob += seq_log_prob
            total_tokens += seq_len
            
        if total_tokens == 0:
            return float('inf')
            
        avg_log_prob = total_log_prob / total_tokens
        return math.exp(-avg_log_prob)
    
    @staticmethod
    def evaluate_classification(
        y_true: List[Any],
        y_pred: List[Any],
        labels: Optional[List[Any]] = None,
        average: str = 'weighted',
        zero_division: Any = 'warn'
    ) -> Dict[str, MetricResult]:
        """
        Evaluate classification metrics.
        
        Args:
            y_true: Ground truth labels
            y_pred: Predicted labels
            labels: List of labels to include in the results
            average: Averaging method for multi-class classification
            zero_division: What to do when there is a zero division
            
        Returns:
            Dictionary of metric results
        """
        if not SKLEARN_AVAILABLE:
            raise ImportError(
                "scikit-learn is required for classification metrics. "
                "Install with: pip install scikit-learn"
            )
            
        results = {}
        
        # Accuracy
        accuracy = accuracy_score(y_true, y_pred)
        results['accuracy'] = MetricResult(
            name="Accuracy",
            value=accuracy,
            higher_is_better=True
        )
        
        # Precision, Recall, F1
        precision = precision_score(
            y_true, y_pred, 
            labels=labels, 
            average=average,
            zero_division=zero_division
        )
        
        recall = recall_score(
            y_true, y_pred,
            labels=labels,
            average=average,
            zero_division=zero_division
        )
        
        f1 = f1_score(
            y_true, y_pred,
            labels=labels,
            average=average,
            zero_division=zero_division
        )
        
        results['precision'] = MetricResult(
            name="Precision",
            value=precision,
            higher_is_better=True,
            metadata={"average": average}
        )
        
        results['recall'] = MetricResult(
            name="Recall",
            value=recall,
            higher_is_better=True,
            metadata={"average": average}
        )
        
        results['f1'] = MetricResult(
            name="F1 Score",
            value=f1,
            higher_is_better=True,
            metadata={"average": average}
        )
        
        # Classification report
        report = classification_report(
            y_true, y_pred,
            labels=labels,
            output_dict=True,
            zero_division=zero_division
        )
        
        results['report'] = MetricResult(
            name="Classification Report",
            value=0.0,  # Dummy value, actual report is in metadata
            higher_is_better=True,
            metadata={"report": report}
        )
        
        return results
    
    @staticmethod
    def evaluate_regression(
        y_true: List[float],
        y_pred: List[float],
        sample_weight: Optional[List[float]] = None
    ) -> Dict[str, MetricResult]:
        """
        Evaluate regression metrics.
        
        Args:
            y_true: Ground truth values
            y_pred: Predicted values
            sample_weight: Sample weights
            
        Returns:
            Dictionary of metric results
        """
        if not SKLEARN_AVAILABLE:
            raise ImportError(
                "scikit-learn is required for regression metrics. "
                "Install with: pip install scikit-learn"
            )
            
        results = {}
        
        # MSE
        mse = mean_squared_error(y_true, y_pred, sample_weight=sample_weight)
        results['mse'] = MetricResult(
            name="Mean Squared Error",
            value=mse,
            higher_is_better=False
        )
        
        # RMSE
        rmse = math.sqrt(mse)
        results['rmse'] = MetricResult(
            name="Root Mean Squared Error",
            value=rmse,
            higher_is_better=False
        )
        
        # MAE
        mae = mean_absolute_error(y_true, y_pred, sample_weight=sample_weight)
        results['mae'] = MetricResult(
            name="Mean Absolute Error",
            value=mae,
            higher_is_better=False
        )
        
        # R²
        r2 = r2_score(y_true, y_pred, sample_weight=sample_weight)
        results['r2'] = MetricResult(
            name="R² Score",
            value=r2,
            higher_is_better=True
        )
        
        return results

# Default metrics instance for convenience
default_metrics = TextMetrics()
