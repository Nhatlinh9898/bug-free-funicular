FROM python:3.9-slim

# Install system dependencies
RUN apt-get update && apt-get install -y \
    build-essential \
    cmake \
    git \
    wget \
    unzip \
    libsm6 \
    libxext6 \
    && rm -rf /var/lib/apt/lists/*

# Install Python dependencies
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Install dlib
RUN wget http://dlib.net/files/dlib-19.22.99.tar.bz2 && \
    tar -xvf dlib-19.22.99.tar.bz2 && \
    cd dlib-19.22.99 && \
    python3 setup.py install --yes USE_AVX_INSTRUCTIONS

# Create multi-stage build for production
FROM base AS production

WORKDIR /app

# Copy only necessary files from base stage
COPY --from=base /app/requirements.txt .
COPY --from=base /app/src ./src
COPY --from=base /app/data ./data
COPY --from=base /app/configs ./configs
COPY --from=base /app/contracts ./contracts

# Install production dependencies
RUN pip install --no-cache-dir -r requirements.txt

# Set environment variables
ENV PYTHONPATH=/app
ENV PYTHONUNBUFFERED=1

# Expose port
EXPOSE 8000

# Start application
CMD ["uvicorn", "src.server.main:app", "--host", "0.0.0.0", "--port", "8000"]

# Create development stage
FROM base AS development

WORKDIR /app

# Copy all files for development
COPY . .

# Expose ports
EXPOSE 8000

# Set environment variables
ENV PYTHONPATH=/app

# Command to run the application
CMD ["python", "src/server/main.py"]
