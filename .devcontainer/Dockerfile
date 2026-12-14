# Imagem base: Java 25 + Maven (tags confirmadas no Docker Hub em 2026-12-14)
FROM maven:3.9.16-eclipse-temurin-25-noble

# Ferramentas de linha de comando do ambiente
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        sqlite3 \
        git \
        curl \
        ca-certificates \
        gnupg \
    && rm -rf /var/lib/apt/lists/*

# Node.js LTS (necessário para o Claude Code)
RUN curl -fsSL https://deb.nodesource.com/setup_26.x | bash - \
    && apt-get install -y --no-install-recommends nodejs \
    && rm -rf /var/lib/apt/lists/*

# Claude Code CLI disponível no terminal do container
RUN npm install -g --allow-scripts=@anthropic-ai/claude-code @anthropic-ai/claude-code

# Usuário da imagem base (UID/GID 1000, igual ao do host)
USER ubuntu

# Repositório Maven local fica na pasta do usuário (evita tentar escrever em /root)
ENV MAVEN_CONFIG=/home/ubuntu/.m2

# Pasta de trabalho montada pelo docker-compose.yml
WORKDIR /workspace
