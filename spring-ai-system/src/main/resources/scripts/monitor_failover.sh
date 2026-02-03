#!/bin/bash

# Configuration
PRIMARY_NODE="primary"
SECONDARY_NODE="secondary"
CHECK_INTERVAL=10
MAX_RETRIES=3

# Function to check node status
check_node() {
    local node=$1
    local retries=$2
    
    for ((i=0; i<$retries; i++)); do
        if curl -s "http://$node:8080/health" > /dev/null; then
            return 0
        fi
        sleep $CHECK_INTERVAL
    done
    return 1
}

# Function to switch to secondary
switch_to_secondary() {
    echo "[$(date)] Primary node down, switching to secondary..." >> /var/log/failover.log
    
    # Update Nginx configuration
    sed -i 's/backup//g' /etc/nginx/sites-enabled/spring-ai
    systemctl reload nginx
    
    # Notify secondary to take over
    curl -s "http://$SECONDARY_NODE:8080/activate-primary"
    
    # Wait for secondary to be ready
    if check_node $SECONDARY_NODE 3; then
        echo "[$(date)] Successfully switched to secondary node" >> /var/log/failover.log
    else
        echo "[$(date)] Failed to switch to secondary node" >> /var/log/failover.log
    fi
}

# Function to switch back to primary
switch_to_primary() {
    echo "[$(date)] Primary node back up, switching back..." >> /var/log/failover.log
    
    # Update Nginx configuration
    sed -i 's/\(server secondary:8080\)/\1 backup/' /etc/nginx/sites-enabled/spring-ai
    systemctl reload nginx
    
    # Notify secondary to standby
    curl -s "http://$SECONDARY_NODE:8080/standby"
    
    echo "[$(date)] Successfully switched back to primary node" >> /var/log/failover.log
}

# Main monitoring loop
while true; do
    # Check primary node
    if ! check_node $PRIMARY_NODE $MAX_RETRIES; then
        switch_to_secondary
    else
        # Check if we need to switch back
        if ! grep -q "backup" /etc/nginx/sites-enabled/spring-ai; then
            switch_to_primary
        fi
    fi
    
    sleep $CHECK_INTERVAL
done
