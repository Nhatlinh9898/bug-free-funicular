import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional
import torch
import torch.nn as nn
import torch.optim as optim
from torch.autograd import Variable
from torchvision.utils import save_image
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class Generator(nn.Module):
    """Generator network for GAN"""
    def __init__(self, 
                latent_dim: int,
                img_shape: tuple):
        super().__init__()
        self.img_shape = img_shape
        
        def block(in_feat, out_feat, normalize=True):
            layers = [nn.Linear(in_feat, out_feat)]
            if normalize:
                layers.append(nn.BatchNorm1d(out_feat, 0.8))
            layers.append(nn.LeakyReLU(0.2, inplace=True))
            return layers
            
        self.model = nn.Sequential(
            *block(latent_dim, 128, normalize=False),
            *block(128, 256),
            *block(256, 512),
            *block(512, 1024),
            nn.Linear(1024, int(np.prod(img_shape))),
            nn.Tanh()
        )
        
    def forward(self, z):
        img = self.model(z)
        img = img.view(img.size(0), *self.img_shape)
        return img

class Discriminator(nn.Module):
    """Discriminator network for GAN"""
    def __init__(self, img_shape: tuple):
        super().__init__()
        
        self.model = nn.Sequential(
            nn.Linear(int(np.prod(img_shape)), 512),
            nn.LeakyReLU(0.2, inplace=True),
            nn.Linear(512, 256),
            nn.LeakyReLU(0.2, inplace=True),
            nn.Linear(256, 1),
            nn.Sigmoid()
        )
        
    def forward(self, img):
        img_flat = img.view(img.size(0), -1)
        validity = self.model(img_flat)
        return validity

class VAE(nn.Module):
    """Variational Autoencoder"""
    def __init__(self, 
                input_dim: int,
                latent_dim: int):
        super().__init__()
        
        # Encoder
        self.encoder = nn.Sequential(
            nn.Linear(input_dim, 512),
            nn.ReLU(),
            nn.Linear(512, 256),
            nn.ReLU()
        )
        
        self.fc_mu = nn.Linear(256, latent_dim)
        self.fc_logvar = nn.Linear(256, latent_dim)
        
        # Decoder
        self.decoder = nn.Sequential(
            nn.Linear(latent_dim, 256),
            nn.ReLU(),
            nn.Linear(256, 512),
            nn.ReLU(),
            nn.Linear(512, input_dim),
            nn.Sigmoid()
        )
        
    def encode(self, x):
        h = self.encoder(x)
        return self.fc_mu(h), self.fc_logvar(h)
        
    def reparameterize(self, mu, logvar):
        std = torch.exp(0.5 * logvar)
        eps = torch.randn_like(std)
        return mu + eps * std
        
    def decode(self, z):
        return self.decoder(z)
        
    def forward(self, x):
        mu, logvar = self.encode(x)
        z = self.reparameterize(mu, logvar)
        return self.decode(z), mu, logvar

class GenerativeModel(BaseModel):
    """Base class for generative models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'gan'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')
        
    def train(self, 
             X_train: pd.DataFrame, 
             y_train: pd.Series, 
             X_val: Optional[pd.DataFrame] = None, 
             y_val: Optional[pd.Series] = None) -> Dict[str, Any]:
        """Train generative model"""
        if self.model_type == 'gan':
            return self.train_gan(X_train)
        else:  # vae
            return self.train_vae(X_train)
            
    def train_gan(self, X_train: pd.DataFrame) -> Dict[str, Any]:
        """Train GAN model"""
        # Initialize models
        generator = Generator(
            latent_dim=self.config['latent_dim'],
            img_shape=self.config['img_shape']
        ).to(self.device)
        
        discriminator = Discriminator(
            img_shape=self.config['img_shape']
        ).to(self.device)
        
        # Optimizers
        optimizer_G = torch.optim.Adam(
            generator.parameters(),
            lr=self.config['learning_rate'],
            betas=(0.5, 0.999)
        )
        
        optimizer_D = torch.optim.Adam(
            discriminator.parameters(),
            lr=self.config['learning_rate'],
            betas=(0.5, 0.999)
        )
        
        # Loss function
        adversarial_loss = torch.nn.BCELoss()
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            for i in range(len(X_train) // self.config['batch_size']):
                # Configure input
                real_imgs = X_train[i * self.config['batch_size']:
                                  (i + 1) * self.config['batch_size']]
                real_imgs = Variable(real_imgs.type(torch.FloatTensor)).to(self.device)
                
                # Train Generator
                optimizer_G.zero_grad()
                
                # Sample noise as generator input
                z = Variable(
                    torch.FloatTensor(
                        np.random.normal(0, 1, (
                            self.config['batch_size'],
                            self.config['latent_dim']
                        ))
                    )
                ).to(self.device)
                
                # Generate a batch of images
                gen_imgs = generator(z)
                
                # Loss measures generator's ability to fool the discriminator
                g_loss = adversarial_loss(
                    discriminator(gen_imgs),
                    Variable(torch.ones((self.config['batch_size'], 1))).to(self.device)
                )
                
                g_loss.backward()
                optimizer_G.step()
                
                # Train Discriminator
                optimizer_D.zero_grad()
                
                # Measure discriminator's ability to classify real from generated samples
                real_loss = adversarial_loss(
                    discriminator(real_imgs),
                    Variable(torch.ones((self.config['batch_size'], 1))).to(self.device)
                )
                
                fake_loss = adversarial_loss(
                    discriminator(gen_imgs.detach()),
                    Variable(torch.zeros((self.config['batch_size'], 1))).to(self.device)
                )
                
                d_loss = (real_loss + fake_loss) / 2
                d_loss.backward()
                optimizer_D.step()
                
                # Store results
                training_history.append({
                    'epoch': epoch,
                    'g_loss': g_loss.item(),
                    'd_loss': d_loss.item()
                })
                
                # Print progress
                if i % 100 == 0:
                    print(f"[Epoch {epoch}/{self.config['epochs']}]")
                    print(f"[Batch {i}/{len(X_train) // self.config['batch_size']}]")
                    print(f"[D loss: {d_loss.item():.4f}]")
                    print(f"[G loss: {g_loss.item():.4f}]")
                    
                    # Save generated images
                    save_image(gen_imgs.data[:25],
                              f"images/epoch_{epoch}_batch_{i}.png",
                              nrow=5,
                              normalize=True)
        
        self.model = {'generator': generator, 'discriminator': discriminator}
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def train_vae(self, X_train: pd.DataFrame) -> Dict[str, Any]:
        """Train VAE model"""
        # Initialize model
        vae = VAE(
            input_dim=X_train.shape[1],
            latent_dim=self.config['latent_dim']
        ).to(self.device)
        
        # Optimizer
        optimizer = torch.optim.Adam(
            vae.parameters(),
            lr=self.config['learning_rate']
        )
        
        # Training loop
        training_history = []
        for epoch in range(self.config['epochs']):
            for i in range(len(X_train) // self.config['batch_size']):
                # Get batch
                batch = X_train[i * self.config['batch_size']:
                              (i + 1) * self.config['batch_size']]
                batch = Variable(batch.type(torch.FloatTensor)).to(self.device)
                
                # Forward pass
                recon_batch, mu, logvar = vae(batch)
                
                # Calculate loss
                recon_loss = F.binary_cross_entropy(recon_batch,
                                                    batch.view(-1, X_train.shape[1]),
                                                    reduction='sum')
                
                kld_loss = -0.5 * torch.sum(1 + logvar - mu.pow(2) - logvar.exp())
                
                loss = recon_loss + self.config['kld_weight'] * kld_loss
                
                # Backward pass
                optimizer.zero_grad()
                loss.backward()
                optimizer.step()
                
                # Store results
                training_history.append({
                    'epoch': epoch,
                    'loss': loss.item(),
                    'recon_loss': recon_loss.item(),
                    'kld_loss': kld_loss.item()
                })
                
                # Print progress
                if i % 100 == 0:
                    print(f"[Epoch {epoch}/{self.config['epochs']}]")
                    print(f"[Batch {i}/{len(X_train) // self.config['batch_size']}]")
                    print(f"[Loss: {loss.item():.4f}]")
        
        self.model = vae
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def generate(self, n_samples: int = 1) -> np.ndarray:
        """Generate new samples"""
        if self.model_type == 'gan':
            # Generate random noise
            z = Variable(
                torch.FloatTensor(
                    np.random.normal(0, 1, (n_samples, self.config['latent_dim']))
                )
            ).to(self.device)
            
            # Generate samples
            gen_imgs = self.model['generator'](z)
            return gen_imgs.cpu().detach().numpy()
            
        else:  # vae
            # Sample from latent space
            z = Variable(
                torch.FloatTensor(
                    np.random.normal(0, 1, (n_samples, self.config['latent_dim']))
                )
            ).to(self.device)
            
            # Generate samples
            recon = self.model.decode(z)
            return recon.cpu().detach().numpy()
        
    def reconstruct(self, X: pd.DataFrame) -> np.ndarray:
        """Reconstruct input data"""
        if self.model_type != 'vae':
            raise ValueError("Reconstruction is only available for VAE models")
            
        X = Variable(X.type(torch.FloatTensor)).to(self.device)
        recon, _, _ = self.model(X)
        return recon.cpu().detach().numpy()
        
    def get_latent_representation(self, X: pd.DataFrame) -> np.ndarray:
        """Get latent representation"""
        if self.model_type != 'vae':
            raise ValueError("Latent representation is only available for VAE models")
            
        X = Variable(X.type(torch.FloatTensor)).to(self.device)
        mu, _ = self.model.encode(X)
        return mu.cpu().detach().numpy()
