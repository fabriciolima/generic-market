#!/bin/bash

# Script para executar o Sistema de Mercado com Docker
# Autor: Fabricio

set -e

echo "🚀 Iniciando Sistema de Mercado com Docker..."

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Função para imprimir mensagens coloridas
print_message() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Verificar se Docker está instalado
if ! command -v docker &> /dev/null; then
    print_error "Docker não está instalado. Instale o Docker primeiro."
    exit 1
fi

# Verificar se Docker Compose está instalado
if ! docker compose version &> /dev/null; then
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose não está instalado. Instale o Docker Compose primeiro."
        exit 1
    else
        COMPOSE_CMD="docker-compose"
    fi
else
    COMPOSE_CMD="docker compose"
fi

# Parar e remover containers existentes (opcional)
print_message "Verificando containers existentes..."
$COMPOSE_CMD -f src/main/docker/docker-compose.yml down --volumes 2>/dev/null || true

# Construir e iniciar os serviços
print_message "Construindo e iniciando serviços..."
print_message "Isso pode levar alguns minutos na primeira execução..."

$COMPOSE_CMD -f src/main/docker/docker-compose.yml up --build -d

# Aguardar os serviços ficarem prontos
print_message "Aguardando serviços ficarem prontos..."

# Aguardar MySQL
print_message "Aguardando MySQL..."
sleep 30

# Aguardar Backend
print_message "Aguardando Backend..."
sleep 30

# Aguardar Frontend
print_message "Aguardando Frontend..."
sleep 10

# Verificar se os serviços estão rodando
print_message "Verificando status dos serviços..."

if docker ps | grep -q "quarkus-backend"; then
    print_success "✅ Backend está rodando"
else
    print_error "❌ Backend não está rodando"
fi

if docker ps | grep -q "react-frontend"; then
    print_success "✅ Frontend está rodando"
else
    print_error "❌ Frontend não está rodando"
fi

if docker ps | grep -q "quarkus-mysql"; then
    print_success "✅ MySQL está rodando"
else
    print_error "❌ MySQL não está rodando"
fi

print_success ""
print_success "🎉 Sistema de Mercado iniciado com sucesso!"
print_success ""
print_success "📋 Serviços disponíveis:"
print_success "   🌐 Frontend:     http://localhost:3000"
print_success "   🔧 Backend API:  http://localhost:8080"
print_success "   🗄️  MySQL:        localhost:3306"
print_success ""
print_success "📊 Dados iniciais:"
print_success "   👥 4 clientes cadastrados"
print_success "   📦 8 produtos cadastrados"
print_success ""
print_success "🛑 Para parar os serviços:"
print_success "   $COMPOSE_CMD -f src/main/docker/docker-compose.yml down"
print_success ""
print_success "🧹 Para parar e remover volumes:"
print_success "   $COMPOSE_CMD -f src/main/docker/docker-compose.yml down --volumes"
print_success ""
print_success "📋 Comandos adicionais:"
print_success "   Ver logs:    $COMPOSE_CMD -f src/main/docker/docker-compose.yml logs -f"
print_success "   Status:      $COMPOSE_CMD -f src/main/docker/docker-compose.yml ps"
print_success "   Reiniciar:   $COMPOSE_CMD -f src/main/docker/docker-compose.yml restart"
print_success ""
print_success "📖 Documentação completa: DOCKER.md"
