# Build arguments with default values
ARG VERSION="1.0.0"
ARG COMMIT=""
ARG BUILD_DATE=""

# Build stage
FROM golang:1.21-alpine AS builder

# Install build dependencies
RUN apk add --no-cache \
    gcc \
    musl-dev \
    linux-headers \
    git \
    make

# Set working directory
WORKDIR /embc

# Copy go mod files
COPY go.mod go.sum ./

# Download dependencies
RUN go mod download

# Copy source code
COPY . .

# Build EMBC MarketChain
RUN make embc

# Runtime stage
FROM alpine:3.18

# Install runtime dependencies
RUN apk add --no-cache \
    ca-certificates \
    tzdata \
    jq \
    curl \
    bash

# Create non-root user
RUN addgroup -S embc && adduser -S -G embc embc

# Set working directory
WORKDIR /home/embc

# Copy binary from builder
COPY --from=builder /embc/build/bin/embc /usr/local/bin/

# Copy scripts and configs
COPY --chown=embc:embc ./docker/entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh

# Create data directory
RUN mkdir -p /home/embc/.embc && \
    chown -R embc:embc /home/embc/.embc

# Switch to non-root user
USER embc

# Expose ports
# 8545 - HTTP RPC
# 8546 - WebSocket
# 30303 - P2P (TCP)
# 30303/udp - P2P (UDP)
# 6060 - Metrics
EXPOSE 8545 8546 30303 30303/udp 6060

# Set volume for persistent data
VOLUME ["/home/embc/.embc"]

# Set entrypoint
ENTRYPOINT ["/entrypoint.sh"]

# Default command
CMD ["embc", "--config", "/home/embc/config.toml"]

# Add metadata labels
LABEL \
    org.opencontainers.image.title="EMBC MarketChain" \
    org.opencontainers.image.description="EMBC MarketChain - Blockchain platform for EMBC e-Marketplace" \
    org.opencontainers.image.version="$VERSION" \
    org.opencontainers.image.created="$BUILD_DATE" \
    org.opencontainers.image.revision="$COMMIT" \
    org.opencontainers.image.licenses="LGPL-3.0" \
    org.opencontainers.image.source="https://github.com/your-org/embc-marketchain"
