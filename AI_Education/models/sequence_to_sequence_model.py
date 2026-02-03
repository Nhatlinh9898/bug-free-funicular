import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torchtext.data import Field, BucketIterator
from torchtext.data.metrics import bleu_score
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class Encoder(nn.Module):
    """Encoder for sequence-to-sequence model"""
    def __init__(self, 
                input_dim: int,
                emb_dim: int,
                enc_hid_dim: int,
                dec_hid_dim: int,
                dropout: float):
        super().__init__()
        
        self.embedding = nn.Embedding(input_dim, emb_dim)
        self.rnn = nn.GRU(emb_dim, enc_hid_dim, bidirectional=True)
        self.fc = nn.Linear(enc_hid_dim * 2, dec_hid_dim)
        self.dropout = nn.Dropout(dropout)
        
    def forward(self, src):
        # src = [src len, batch size]
        embedded = self.dropout(self.embedding(src))
        # embedded = [src len, batch size, emb dim]
        
        outputs, hidden = self.rnn(embedded)
        # outputs = [src len, batch size, hid dim * num directions]
        # hidden = [n layers * num directions, batch size, hid dim]
        
        # hidden is stacked [forward_1, backward_1, forward_2, backward_2, ...]
        # outputs are always from the last layer
        
        # hidden [-2, :, : ] is the last of the forwards RNN 
        # hidden [-1, :, : ] is the last of the backwards RNN
        
        # initial decoder hidden is final hidden state of the forwards and backwards 
        #  encoder RNNs fed through a linear layer
        hidden = torch.tanh(self.fc(torch.cat((hidden[-2,:,:], hidden[-1,:,:]), dim = 1)))
        
        # outputs = [src len, batch size, enc hid dim * 2]
        # hidden = [batch size, dec hid dim]
        
        return outputs, hidden

class Attention(nn.Module):
    """Attention mechanism for sequence-to-sequence model"""
    def __init__(self, 
                enc_hid_dim: int,
                dec_hid_dim: int,
                attn_dim: int):
        super().__init__()
        
        self.enc_hid_dim = enc_hid_dim
        self.dec_hid_dim = dec_hid_dim
        
        self.attn_in = (enc_hid_dim * 2) + dec_hid_dim
        
        self.attn = nn.Linear(self.attn_in, attn_dim)
        
    def forward(self, 
               decoder_hidden: torch.Tensor,
               encoder_outputs: torch.Tensor) -> torch.Tensor:
        # decoder_hidden = [batch size, dec hid dim]
        # encoder_outputs = [src len, batch size, enc hid dim * 2]
        
        src_len = encoder_outputs.shape[0]
        
        # repeat decoder hidden state src_len times
        repeated_decoder_hidden = decoder_hidden.unsqueeze(1).repeat(1, src_len, 1)
        
        encoder_outputs = encoder_outputs.permute(1, 0, 2)
        
        # decoder_hidden = [batch size, src len, dec hid dim]
        # encoder_outputs = [batch size, src len, enc hid dim * 2]
        
        energy = torch.tanh(self.attn(
            torch.cat((
                repeated_decoder_hidden,
                encoder_outputs),
                dim = 2)))
        
        # energy = [batch size, src len, attn_dim]
        
        attention = torch.sum(energy, dim=2)
        
        # attention= [batch size, src len]
        
        return F.softmax(attention, dim=1)

class Decoder(nn.Module):
    """Decoder for sequence-to-sequence model"""
    def __init__(self, 
                output_dim: int,
                emb_dim: int,
                enc_hid_dim: int,
                dec_hid_dim: int,
                dropout: float,
                attention: nn.Module):
        super().__init__()
        
        self.output_dim = output_dim
        self.attention = attention
        
        self.embedding = nn.Embedding(output_dim, emb_dim)
        
        self.rnn = nn.GRU((enc_hid_dim * 2) + emb_dim, dec_hid_dim)
        
        self.out = nn.Linear(self.attention.attn_in + emb_dim, output_dim)
        
        self.dropout = nn.Dropout(dropout)
        
    def _weighted_encoder_rep(self,
                             decoder_hidden: torch.Tensor,
                             encoder_outputs: torch.Tensor) -> torch.Tensor:
        # decoder_hidden = [batch size, dec hid dim]
        # encoder_outputs = [src len, batch size, enc hid dim * 2]
        
        # attention = [batch size, src len]
        attention = self.attention(decoder_hidden, encoder_outputs)
        
        attention = attention.unsqueeze(1)
        
        encoder_outputs = encoder_outputs.permute(1, 0, 2)
        
        # encoder_outputs = [batch size, src len, enc hid dim * 2]
        weighted_encoder_rep = torch.bmm(attention, encoder_outputs)
        
        # weighted_encoder_rep = [batch size, 1, enc hid dim * 2]
        weighted_encoder_rep = weighted_encoder_rep.permute(1, 0, 2)
        
        # weighted_encoder_rep = [1, batch size, enc hid dim * 2]
        
        return weighted_encoder_rep
        
    def forward(self, 
               input: torch.Tensor,
               decoder_hidden: torch.Tensor,
               encoder_outputs: torch.Tensor) -> Tuple[torch.Tensor, torch.Tensor]:
        # input = [batch size]
        # decoder_hidden = [batch size, dec hid dim]
        # encoder_outputs = [src len, batch size, enc hid dim * 2]
        
        input = input.unsqueeze(0)
        
        # input = [1, batch size]
        
        embedded = self.dropout(self.embedding(input))
        
        # embedded = [1, batch size, emb dim]
        
        weighted_encoder_rep = self._weighted_encoder_rep(decoder_hidden, encoder_outputs)
        
        # weighted_encoder_rep = [1, batch size, enc hid dim * 2]
        
        rnn_input = torch.cat((embedded, weighted_encoder_rep), dim = 2)
        
        # rnn_input = [1, batch size, (enc hid dim * 2) + emb dim]
        
        output, hidden = self.rnn(rnn_input, decoder_hidden.unsqueeze(0))
        
        # output = [seq len, batch size, dec hid dim * n directions]
        # hidden = [n layers * n directions, batch size, dec hid dim]
        
        assert (output == hidden).all()
        
        embedded = embedded.squeeze(0)
        output = output.squeeze(0)
        weighted_encoder_rep = weighted_encoder_rep.squeeze(0)
        
        output = self.out(torch.cat((output,
                                     weighted_encoder_rep,
                                     embedded),
                                    dim = 1))
        
        # output = [batch size, output dim]
        
        return output, hidden.squeeze(0)

class Seq2Seq(nn.Module):
    """Sequence-to-sequence model"""
    def __init__(self,
                encoder: nn.Module,
                decoder: nn.Module,
                device: torch.device):
        super().__init__()
        
        self.encoder = encoder
        self.decoder = decoder
        self.device = device
        
    def forward(self,
               src: torch.Tensor,
               trg: torch.Tensor,
               teacher_forcing_ratio: float = 0.5) -> torch.Tensor:
        # src = [src len, batch size]
        # trg = [trg len, batch size]
        # teacher_forcing_ratio is probability to use teacher forcing
        # e.g. if teacher_forcing_ratio is 0.75 we use ground-truth inputs 75% of the time
        
        batch_size = trg.shape[1]
        trg_len = trg.shape[0]
        trg_vocab_size = self.decoder.output_dim
        
        # tensor to store decoder outputs
        outputs = torch.zeros(trg_len, batch_size, trg_vocab_size).to(self.device)
        
        # last hidden state of the encoder is used as the initial hidden state of the decoder
        encoder_outputs, hidden = self.encoder(src)
        
        # first input to the decoder is the <sos> tokens
        input = trg[0,:]
        
        for t in range(1, trg_len):
            
            # insert input token embedding, previous hidden state and all encoder hidden states
            # receive output tensor (predictions) and new hidden state
            output, hidden = self.decoder(input, hidden, encoder_outputs)
            
            # place predictions in a tensor holding predictions for each token
            outputs[t] = output
            
            # decide if we are going to use teacher forcing or not
            teacher_force = random.random() < teacher_forcing_ratio
            
            # get the highest predicted token from our predictions
            top1 = output.argmax(1) 
            
            # if teacher forcing, use actual next token as next input
            # if not, use predicted token
            input = trg[t] if teacher_force else top1
        
        return outputs

class SequenceToSequenceModel(BaseModel):
    """Base class for sequence-to-sequence models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'seq2seq'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train sequence-to-sequence model"""
        # Create fields
        SRC = Field(tokenize = lambda x: x.split(),
                   init_token = '<sos>',
                   eos_token = '<eos>',
                   lower = True)
        
        TRG = Field(tokenize = lambda x: x.split(),
                   init_token = '<sos>',
                   eos_token = '<eos>',
                   lower = True)
        
        # Create dataset
        train_data = self.create_dataset(X_train, y_train, SRC, TRG)
        
        # Build vocab
        SRC.build_vocab(train_data, max_size=self.config['max_vocab_size'])
        TRG.build_vocab(train_data, max_size=self.config['max_vocab_size'])
        
        # Create iterators
        train_iterator = BucketIterator(
            train_data,
            batch_size=self.config['batch_size'],
            device=self.device
        )
        
        # Create model components
        attention = Attention(
            self.config['enc_hid_dim'],
            self.config['dec_hid_dim'],
            self.config['attn_dim']
        )
        
        encoder = Encoder(
            len(SRC.vocab),
            self.config['emb_dim'],
            self.config['enc_hid_dim'],
            self.config['dec_hid_dim'],
            self.config['dropout']
        )
        
        decoder = Decoder(
            len(TRG.vocab),
            self.config['emb_dim'],
            self.config['enc_hid_dim'],
            self.config['dec_hid_dim'],
            self.config['dropout'],
            attention
        )
        
        self.model = Seq2Seq(encoder, decoder, self.device).to(self.device)
        
        # Optimizer and loss
        optimizer = optim.Adam(self.model.parameters())
        TRG_PAD_IDX = TRG.vocab.stoi[TRG.pad_token]
        criterion = nn.CrossEntropyLoss(ignore_index = TRG_PAD_IDX)
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            self.model.train()
            epoch_loss = 0
            
            for batch in train_iterator:
                src = batch.src
                trg = batch.trg
                
                optimizer.zero_grad()
                
                output = self.model(src, trg)
                
                # trg = [trg len, batch size]
                # output = [trg len, batch size, output dim]
                
                output_dim = output.shape[-1]
                
                output = output[1:].view(-1, output_dim)
                trg = trg[1:].view(-1)
                
                # trg = [(trg len - 1) * batch size]
                # output = [(trg len - 1) * batch size, output dim]
                
                loss = criterion(output, trg)
                
                loss.backward()
                
                torch.nn.utils.clip_grad_norm_(self.model.parameters(), self.config['clip'])
                
                optimizer.step()
                
                epoch_loss += loss.item()
            
            # Calculate metrics
            train_metrics = self.evaluate(X_train, y_train, SRC, TRG)
            
            # Calculate validation metrics if validation data is provided
            val_metrics = None
            if X_val is not None and y_val is not None:
                val_metrics = self.evaluate(X_val, y_val, SRC, TRG)
            
            # Store results
            training_history.append({
                'epoch': epoch,
                'loss': epoch_loss / len(train_iterator),
                'train_metrics': train_metrics,
                'validation_metrics': val_metrics
            })
            
            # Print progress
            if epoch % 10 == 0:
                print(f"Epoch {epoch}: Loss = {epoch_loss/len(train_iterator):.4f}")
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def create_dataset(self, 
                      X: pd.DataFrame,
                      y: pd.Series,
                      SRC: Field,
                      TRG: Field) -> Any:
        """Create dataset for sequence-to-sequence model"""
        examples = []
        for i in range(len(X)):
            examples.append(
                {'src': X.iloc[i],
                 'trg': y.iloc[i]}
            )
        
        return Dataset(examples, {'src': SRC, 'trg': TRG})
        
    def predict(self, X: pd.DataFrame) -> List[str]:
        """Make predictions"""
        self.model.eval()
        
        predictions = []
        with torch.no_grad():
            for i in range(len(X)):
                src = X.iloc[i]
                src = torch.LongTensor([src]).to(self.device)
                
                trg = self.generate_sequence(src)
                predictions.append(trg)
        
        return predictions
        
    def generate_sequence(self, src: torch.Tensor) -> str:
        """Generate sequence from source"""
        max_len = self.config['max_len']
        
        with torch.no_grad():
            encoder_outputs, hidden = self.model.encoder(src)
            
            trg_indexes = [self.config['trg_vocab']['<sos>']]
            
            for i in range(max_len):
                trg_tensor = torch.LongTensor([trg_indexes[-1]]).to(self.device)
                
                with torch.no_grad():
                    output, hidden = self.model.decoder(
                        trg_tensor,
                        hidden,
                        encoder_outputs
                    )
                
                pred_token = output.argmax(1).item()
                trg_indexes.append(pred_token)
                
                if pred_token == self.config['trg_vocab']['<eos>']:
                    break
            
            trg_tokens = [self.config['trg_vocab'][i] for i in trg_indexes]
            
            return ' '.join(trg_tokens[1:])
        
    def evaluate(self, 
                X: pd.DataFrame, 
                y: pd.Series,
                SRC: Field,
                TRG: Field) -> Dict[str, Any]:
        """Evaluate sequence-to-sequence model"""
        predictions = self.predict(X)
        
        return {
            'bleu_score': bleu_score(predictions, y.tolist()),
            'accuracy': self.calculate_accuracy(predictions, y)
        }
        
    def calculate_accuracy(self, 
                         predictions: List[str],
                         targets: pd.Series) -> float:
        """Calculate accuracy"""
        correct = 0
        total = len(predictions)
        
        for pred, target in zip(predictions, targets):
            if pred == target:
                correct += 1
        
        return correct / total
