# 🐳 Docker - Sistema de Mercado

Documentação completa para execução do Sistema de Mercado usando Docker.

## 📋 Visão Geral

Este projeto inclui configuração completa de Docker para executar:

- **MySQL 8.0** - Banco de dados
- **Quarkus Backend** - API REST
- **React Frontend** - Interface web
- **Nginx** - Servidor web para o frontend

## 🚀 Execução Rápida

```bash
# Na raiz do projeto
./docker-run.sh
```

Isso irá:
1. ✅ Verificar se Docker está instalado
2. 🏗️ Construir as imagens necessárias
3. 🏃‍♂️ Iniciar todos os serviços
4. 🏥️ Aguardar health checks
5. 📊 Mostrar status dos serviços

## 📁 Estrutura dos Arquivos

```
src/main/docker/
├── docker-compose.yml    # Orquestração principal
├── Dockerfile.jvm        # Build do backend Quarkus
└── init.sql             # Dados iniciais do banco

frontend/
├── Dockerfile           # Build do frontend React
├── nginx.conf          # Configuração do Nginx
└── .dockerignore       # Otimizações de build

docker-run.sh           # Script de execução automatizada
```

## 🔧 Configuração Detalhada

### Docker Compose

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: quarkusdb
      MYSQL_USER: quarkus
      MYSQL_PASSWORD: quarkus123
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      timeout: 20s
      retries: 10

  backend:
    build:
      context: ../../..
      dockerfile: src/main/docker/Dockerfile.jvm
    environment:
      QUARKUS_DATASOURCE_JDBC_URL: jdbc:mysql://mysql:3306/quarkusdb
      QUARKUS_DATASOURCE_USERNAME: quarkus
      QUARKUS_DATASOURCE_PASSWORD: quarkus123
    ports:
      - "8080:8080"
    depends_on:
      mysql:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/q/health"]
      interval: 30s
      timeout: 10s
      retries: 5

  frontend:
    build:
      context: ../../../frontend
      dockerfile: Dockerfile
    ports:
      - "3000:3000"
    depends_on:
      backend:
        condition: service_healthy
    environment:
      REACT_APP_API_URL: http://backend:8080
```

### Variáveis de Ambiente

#### Backend
- `QUARKUS_DATASOURCE_JDBC_URL`: URL de conexão com MySQL
- `QUARKUS_DATASOURCE_USERNAME`: Usuário do banco
- `QUARKUS_DATASOURCE_PASSWORD`: Senha do banco

#### Frontend
- `REACT_APP_API_URL`: URL da API do backend

## 🗄️ Banco de Dados

### Configuração Inicial

```sql
-- Criação das tabelas
CREATE TABLE cliente (...)
CREATE TABLE produto (...)
CREATE TABLE pedido (...)
CREATE TABLE item_pedido (...)

-- Dados iniciais
INSERT INTO cliente (id, nome, email) VALUES (...)
INSERT INTO produto (id, descricao, preco) VALUES (...)
```

### Acesso Externo

```bash
# Conectar ao MySQL via Docker
docker exec -it quarkus-mysql mysql -u quarkus -p quarkusdb

# Senha: quarkus123
```

## 🔍 Health Checks

### MySQL
```bash
# Verificar se MySQL está saudável
docker ps | grep mysql
curl http://localhost:3306 (não acessível diretamente)
```

### Backend
```bash
# Health check da API
curl http://localhost:8080/q/health
```

### Frontend
```bash
# Verificar se aplicação responde
curl -I http://localhost:3000
```

## 🛠️ Desenvolvimento

### Modificar Código

1. **Backend**: Alterações são refletidas automaticamente (dev mode)
2. **Frontend**: Rebuild necessário para mudanças no código
3. **Banco**: Dados persistem no volume `mysql_data`

### Logs

```bash
# Ver logs de todos os serviços
docker compose -f src/main/docker/docker-compose.yml logs -f

# Logs específicos
docker logs quarkus-backend
docker logs react-frontend
docker logs quarkus-mysql
```

### Debug

```bash
# Acessar container do backend
docker exec -it quarkus-backend bash

# Acessar container do frontend
docker exec -it react-frontend sh

# Acessar MySQL
docker exec -it quarkus-mysql mysql -u quarkus -p quarkusdb
```

## 🚦 Comandos Úteis

### Gestão de Containers

```bash
# Listar containers
docker ps

# Parar todos os serviços
docker compose -f src/main/docker/docker-compose.yml down

# Parar e remover volumes
docker compose -f src/main/docker/docker-compose.yml down --volumes

# Limpar imagens não utilizadas
docker image prune -f
```

### Monitoramento

```bash
# Status dos serviços
docker compose -f src/main/docker/docker-compose.yml ps

# Recursos utilizados
docker stats

# Espaço em disco
docker system df
```

## 🔒 Segurança

### Produção

1. **Alterar senhas padrão** no `docker-compose.yml`
2. **Usar secrets do Docker** para senhas
3. **Configurar rede isolada** (não expor portas desnecessárias)
4. **Usar HTTPS** no frontend
5. **Configurar CORS** adequadamente

### Desenvolvimento

- Senhas padrão são aceitáveis
- Portas expostas para debug
- CORS permissivo para localhost

## 🐛 Troubleshooting

### Problemas Comuns

#### 1. Portas já em uso
```bash
# Verificar portas em uso
netstat -tulpn | grep :3000
netstat -tulpn | grep :8080
netstat -tulpn | grep :3306

# Solução: parar serviços conflitantes ou alterar portas
```

#### 2. Build falhando
```bash
# Limpar cache do Docker
docker system prune -f

# Rebuild forçado
docker compose -f src/main/docker/docker-compose.yml build --no-cache
```

#### 3. Dados não persistem
```bash
# Verificar volume
docker volume ls | grep mysql_data

# Remover e recriar volume se necessário
docker compose -f src/main/docker/docker-compose.yml down --volumes
```

#### 4. Frontend não conecta ao backend
```bash
# Verificar se backend está saudável
curl http://localhost:8080/q/health

# Verificar variáveis de ambiente no container
docker exec react-frontend env | grep REACT_APP
```

## 📊 Performance

### Otimizações Implementadas

- **Multi-stage builds** para reduzir tamanho das imagens
- **Health checks** para garantir startup ordenado
- **Gzip compression** no Nginx
- **Cache de assets estáticos**
- **Connection pooling** no backend

### Métricas

```bash
# Tamanho das imagens
docker images | grep quarkus

# Uso de recursos
docker stats quarkus-backend react-frontend quarkus-mysql
```

## 🔄 Atualização

### Backend
```bash
# Rebuild apenas do backend
docker compose -f src/main/docker/docker-compose.yml up --build backend
```

### Frontend
```bash
# Rebuild apenas do frontend
docker compose -f src/main/docker/docker-compose.yml up --build frontend
```

### Banco de Dados
```bash
# Para mudanças no schema, recriar containers
docker compose -f src/main/docker/docker-compose.yml down --volumes
docker compose -f src/main/docker/docker-compose.yml up --build
```

## 📞 Suporte

Para problemas específicos:

1. Verificar logs dos containers
2. Testar conectividade entre serviços
3. Verificar configuração de rede Docker
4. Consultar documentação oficial do Docker

---

**🎉 Sistema pronto para desenvolvimento e produção!**
