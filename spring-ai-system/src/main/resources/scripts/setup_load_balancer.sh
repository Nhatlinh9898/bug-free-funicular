#!/bin/bash

# Install Nginx
apt-get update
apt-get install -y nginx

# Create Nginx configuration
NGINX_CONF="/etc/nginx/sites-available/spring-ai"
cat > $NGINX_CONF << 'EOL'
server {
    listen 80;
    server_name localhost;

    location /api/ {
        proxy_pass http://spring-ai-backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}

upstream spring-ai-backend {
    server primary:8080;
    server secondary:8080 backup;
}
EOL

# Create symlink
ln -s /etc/nginx/sites-available/spring-ai /etc/nginx/sites-enabled/

# Remove default configuration
rm /etc/nginx/sites-enabled/default

# Test configuration
nginx -t

# Reload Nginx
systemctl reload nginx

# Create health check script
HEALTH_CHECK_SCRIPT="/usr/local/bin/health-check.sh"
cat > $HEALTH_CHECK_SCRIPT << 'EOL'
#!/bin/bash

PRIMARY="primary"
SECONDARY="secondary"

while true; do
    # Check primary node
    if ! curl -s "http://$PRIMARY:8080/health" > /dev/null; then
        echo "Primary node down, switching to secondary"
        # Update Nginx configuration
        sed -i 's/backup//g' /etc/nginx/sites-enabled/spring-ai
        systemctl reload nginx
    else
        # Check if we need to switch back
        if ! grep -q "backup" /etc/nginx/sites-enabled/spring-ai; then
            echo "Primary node back up, switching back"
            sed -i 's/\(server secondary:8080\)/\1 backup/' /etc/nginx/sites-enabled/spring-ai
            systemctl reload nginx
        fi
    fi
    sleep 10

done
EOL

chmod +x $HEALTH_CHECK_SCRIPT

# Start health check in background
nohup $HEALTH_CHECK_SCRIPT > /var/log/health-check.log 2>&1 &

# Create log rotation
LOGROTATE_CONF="/etc/logrotate.d/spring-ai"
cat > $LOGROTATE_CONF << 'EOL'
/var/log/health-check.log {
    daily
    rotate 7
    compress
    delaycompress
    missingok
    notifempty
}
EOL

# Restart Nginx
systemctl restart nginx

echo "Load balancer setup completed successfully!"
