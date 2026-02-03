#!/bin/bash

# Create security keys
openssl genrsa -out private.key 2048
openssl rsa -in private.key -pubout -out public.key

# Generate JWT secret
openssl rand -base64 32 > jwt.secret

# Create admin user
ADMIN_PASSWORD=$(openssl rand -base64 12)
echo "Admin password: $ADMIN_PASSWORD"

# Create database user
mysql -u root -p << EOF
CREATE DATABASE IF NOT EXISTS ecommerce_db;
CREATE USER IF NOT EXISTS 'ecommerce'@'localhost' IDENTIFIED BY 'ecommerce';
GRANT ALL PRIVILEGES ON ecommerce_db.* TO 'ecommerce'@'localhost';
EOF

# Setup firewall rules
sudo ufw allow 8080/tcp
sudo ufw allow 3306/tcp
sudo ufw allow 5432/tcp
sudo ufw allow 6379/tcp

# Setup SSL certificate
openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
    -keyout ssl.key -out ssl.crt \
    -subj "/C=VN/ST=HCM/L=HCM/O=Company/CN=localhost"
