#!/bin/bash

# Variables
PROMETHEUS_VERSION="2.46.0"
GRAFANA_VERSION="10.0.0"
ALERTMANAGER_VERSION="0.26.0"
NODE_EXPORTER_VERSION="1.6.1"

# Create directories
mkdir -p /opt/prometheus /opt/grafana /opt/alertmanager /opt/node_exporter

# Download Prometheus
wget https://github.com/prometheus/prometheus/releases/download/v${PROMETHEUS_VERSION}/prometheus-${PROMETHEUS_VERSION}.linux-amd64.tar.gz -O /tmp/prometheus.tar.gz
tar xzf /tmp/prometheus.tar.gz -C /opt/prometheus --strip-components=1
rm /tmp/prometheus.tar.gz

# Download Grafana
wget https://dl.grafana.com/oss/release/grafana-${GRAFANA_VERSION}.linux-amd64.tar.gz -O /tmp/grafana.tar.gz
tar xzf /tmp/grafana.tar.gz -C /opt/grafana --strip-components=1
rm /tmp/grafana.tar.gz

# Download Alertmanager
wget https://github.com/prometheus/alertmanager/releases/download/v${ALERTMANAGER_VERSION}/alertmanager-${ALERTMANAGER_VERSION}.linux-amd64.tar.gz -O /tmp/alertmanager.tar.gz
tar xzf /tmp/alertmanager.tar.gz -C /opt/alertmanager --strip-components=1
rm /tmp/alertmanager.tar.gz

# Download Node Exporter
wget https://github.com/prometheus/node_exporter/releases/download/v${NODE_EXPORTER_VERSION}/node_exporter-${NODE_EXPORTER_VERSION}.linux-amd64.tar.gz -O /tmp/node_exporter.tar.gz
tar xzf /tmp/node_exporter.tar.gz -C /opt/node_exporter --strip-components=1
rm /tmp/node_exporter.tar.gz

# Copy configuration files
cp /path/to/monitoring/prometheus.yml /opt/prometheus/prometheus.yml
cp /path/to/monitoring/alertmanager/alertmanager.yml /opt/alertmanager/alertmanager.yml
cp /path/to/monitoring/grafana/provisioning/datasources/prometheus.yml /opt/grafana/conf/provisioning/datasources/prometheus.yml
cp /path/to/monitoring/grafana/provisioning/dashboards/dashboard.yml /opt/grafana/conf/provisioning/dashboards/dashboard.yml

cp /path/to/monitoring/grafana/dashboard.json /opt/grafana/data/dashboards/api.json

# Create systemd services

# Prometheus service
cat > /etc/systemd/system/prometheus.service << EOL
[Unit]
Description=Prometheus
Wants=network-online.target
After=network-online.target

[Service]
Type=simple
ExecStart=/opt/prometheus/prometheus --config.file=/opt/prometheus/prometheus.yml
Restart=always

[Install]
WantedBy=multi-user.target
EOL

# Grafana service
cat > /etc/systemd/system/grafana.service << EOL
[Unit]
Description=Grafana
After=network.target

[Service]
Type=simple
ExecStart=/opt/grafana/bin/grafana-server
Restart=always

[Install]
WantedBy=multi-user.target
EOL

# Alertmanager service
cat > /etc/systemd/system/alertmanager.service << EOL
[Unit]
Description=Alertmanager
Wants=network-online.target
After=network-online.target

[Service]
Type=simple
ExecStart=/opt/alertmanager/alertmanager --config.file=/opt/alertmanager/alertmanager.yml
Restart=always

[Install]
WantedBy=multi-user.target
EOL

# Node Exporter service
cat > /etc/systemd/system/node_exporter.service << EOL
[Unit]
Description=Node Exporter
After=network.target

[Service]
Type=simple
ExecStart=/opt/node_exporter/node_exporter
Restart=always

[Install]
WantedBy=multi-user.target
EOL

# Start services
systemctl daemon-reload
systemctl start prometheus
systemctl start grafana
systemctl start alertmanager
systemctl start node_exporter

# Enable services to start on boot
systemctl enable prometheus
systemctl enable grafana
systemctl enable alertmanager
systemctl enable node_exporter

# Check status
echo "\nService Status:"
systemctl status prometheus --no-pager
systemctl status grafana --no-pager
systemctl status alertmanager --no-pager
systemctl status node_exporter --no-pager

echo "\nMonitoring stack deployed successfully!"
echo "Access Grafana at: http://localhost:3000"
echo "Access Prometheus at: http://localhost:9090"
echo "Access Alertmanager at: http://localhost:9093"
