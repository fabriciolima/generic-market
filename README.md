# Sistema de Mercado - Generic Market

Um sistema completo de gerenciamento de mercado desenvolvido com **Quarkus (Java)** no backend e **React + Bootstrap** no frontend.

## 📋 Visão Geral

Este projeto implementa um sistema de gerenciamento completo para mercados, incluindo:

- **Gerenciamento de Clientes** (CRUD completo)
- **Gerenciamento de Produtos** (CRUD completo)
- **Sistema de Pedidos** (criação e gerenciamento de pedidos com produtos)
- **Dashboard** com estatísticas em tempo real
- **Interface responsiva** e moderna

## 🏗️ Arquitetura

### Backend (Quarkus - Java)
- **Framework**: Quarkus 3.x
- **Banco**: PostgreSQL/H2 (desenvolvimento)
- **ORM**: Hibernate Panache (Active Record Pattern)
- **API**: RESTful com JAX-RS
- **Validação**: Bean Validation
- **Documentação**: OpenAPI/Swagger

### Frontend (React + Bootstrap)
- **Framework**: React 18
- **UI**: Bootstrap 5 + React Bootstrap
- **Roteamento**: React Router v6
- **HTTP Client**: Axios
- **Ícones**: Bootstrap Icons

## 🚀 Como Executar

### Opção 1: Docker (Recomendado) 🐳

Execute tudo com um único comando:

```bash
# Na raiz do projeto
./docker-run.sh
```

**Serviços disponíveis após execução:**
- 🌐 **Frontend**: http://localhost:3000
- 🔧 **Backend API**: http://localhost:8080
- 🗄️ **MySQL**: localhost:3306

**Para parar os serviços:**
```bash
docker-compose -f src/main/docker/docker-compose.yml down
```

**Para parar e remover dados:**
```bash
docker-compose -f src/main/docker/docker-compose.yml down --volumes
```

### Opção 2: Desenvolvimento Local

#### Pré-requisitos

- **Java 17+** (para o backend)
- **Node.js 16+** (para o frontend)
- **Maven 3.8+** (para build do backend)
- **MySQL** (ou usar Docker apenas para o banco)

#### 1. Banco de Dados (MySQL)

```bash
# Usando Docker para MySQL apenas
docker run --name mysql-dev \
  -e MYSQL_ROOT_PASSWORD=rootpassword \
  -e MYSQL_DATABASE=quarkusdb \
  -e MYSQL_USER=quarkus \
  -e MYSQL_PASSWORD=quarkus123 \
  -p 3306:3306 \
  -v mysql_data:/var/lib/mysql \
  -d mysql:8.0
```

#### 2. Backend (Quarkus)

```bash
# Na raiz do projeto
./mvnw quarkus:dev
```

Backend disponível em: `http://localhost:8080`

#### 3. Frontend (React)

```bash
# Em outro terminal
cd frontend
npm install
npm start
```

Frontend disponível em: `http://localhost:3000`

### 3. Acessar a Aplicação

Abra seu navegador e acesse: `http://localhost:3000`

## 📊 Funcionalidades

### 👥 Gerenciamento de Clientes
- ✅ Listar todos os clientes
- ✅ Buscar clientes por nome
- ✅ Cadastrar novo cliente
- ✅ Editar cliente existente
- ✅ Excluir cliente (soft delete)
- ✅ Visualizar estatísticas

### 📦 Gerenciamento de Produtos
- ✅ Listar todos os produtos
- ✅ Buscar produtos por descrição
- ✅ Filtrar por faixa de preço
- ✅ Cadastrar novo produto
- ✅ Editar produto existente
- ✅ Excluir produto (soft delete)
- ✅ Visualizar estatísticas

### 🛒 Sistema de Pedidos
- ✅ Listar todos os pedidos
- ✅ Filtrar pedidos por status
- ✅ Criar novo pedido
- ✅ Adicionar produtos ao pedido
- ✅ Ajustar quantidades
- ✅ Calcular totais automaticamente
- ✅ Remover itens do pedido
- ✅ Finalizar/cancelar pedidos

### 📈 Dashboard
- ✅ Estatísticas gerais (clientes, produtos, pedidos)
- ✅ Contadores em tempo real
- ✅ Ações rápidas
- ✅ Resumo de pedidos por status

## 🗄️ Estrutura do Banco de Dados

### Entidades Principais

#### Cliente
- `id` (UUID) - Chave primária
- `nome` (String) - Nome completo
- `email` (String) - Email único
- `createdAt` (LocalDateTime) - Data de criação
- `updatedAt` (LocalDateTime) - Data de atualização
- `deletedAt` (LocalDateTime) - Soft delete

#### Produto
- `id` (UUID) - Chave primária
- `descricao` (String) - Descrição do produto
- `preco` (BigDecimal) - Preço unitário
- `createdAt` (LocalDateTime) - Data de criação
- `updatedAt` (LocalDateTime) - Data de atualização
- `deletedAt` (LocalDateTime) - Soft delete

#### Pedido
- `id` (UUID) - Chave primária
- `cliente_id` (UUID) - Chave estrangeira
- `observacao` (String) - Observações do pedido
- `status` (StatusPedido) - Status do pedido
- `createdAt` (LocalDateTime) - Data de criação
- `updatedAt` (LocalDateTime) - Data de atualização
- `deletedAt` (LocalDateTime) - Soft delete

#### ItemPedido
- `id` (Integer) - Chave primária
- `pedido_id` (UUID) - Chave estrangeira
- `produto_id` (UUID) - Chave estrangeira
- `quantidade` (Integer) - Quantidade do produto
- `precoUnitario` (BigDecimal) - Preço unitário na compra
- `createdAt` (LocalDateTime) - Data de criação

### Status do Pedido
- **ABERTO**: Pedido em andamento
- **FINALIZADO**: Pedido concluído
- **CANCELADO**: Pedido cancelado

## 🔌 API Endpoints

### Clientes
```
GET    /clientes                    # Listar todos
GET    /clientes/{id}               # Buscar por ID
GET    /clientes/buscar-por-nome    # Buscar por nome
POST   /clientes                    # Criar cliente
PUT    /clientes/{id}               # Atualizar cliente
DELETE /clientes/{id}               # Excluir cliente
GET    /clientes/estatisticas/contagem # Contar ativos
```

### Produtos
```
GET    /produtos                         # Listar todos
GET    /produtos/{id}                    # Buscar por ID
GET    /produtos/buscar-por-descricao    # Buscar por descrição
GET    /produtos/buscar-por-preco        # Buscar por faixa de preço
POST   /produtos                         # Criar produto
PUT    /produtos/{id}                    # Atualizar produto
DELETE /produtos/{id}                    # Excluir produto
POST   /produtos/{id}/restaurar          # Restaurar excluído
GET    /produtos/estatisticas/contagem   # Contar ativos
```

### Pedidos
```
GET    /pedidos                           # Listar todos
GET    /pedidos/{id}                      # Buscar por ID
GET    /pedidos/cliente/{clienteId}       # Buscar por cliente
GET    /pedidos/status/{status}           # Buscar por status
POST   /pedidos                           # Criar pedido
POST   /pedidos/{id}/itens                # Adicionar item
PUT    /pedidos/{id}/itens/{itemId}       # Atualizar quantidade
DELETE /pedidos/{id}/itens/{itemId}       # Remover item
POST   /pedidos/{id}/finalizar            # Finalizar pedido
POST   /pedidos/{id}/cancelar             # Cancelar pedido
GET    /pedidos/{id}/total                # Calcular total
GET    /pedidos/{id}/itens                # Listar itens
DELETE /pedidos/{id}                      # Excluir pedido
```

## 🧪 Testes

### Backend
```bash
# Executar testes unitários
./mvnw test

# Executar testes de integração
./mvnw verify
```

### Frontend
```bash
cd frontend
npm test
```

## 🐳 Docker

### Arquivos de Configuração

- `docker-compose.yml` - Orquestração completa dos serviços
- `Dockerfile.jvm` - Build do backend Quarkus
- `frontend/Dockerfile` - Build do frontend React
- `frontend/nginx.conf` - Configuração do servidor web
- `docker-run.sh` - Script automatizado para execução

### Serviços Docker

1. **MySQL 8.0**
   - Porta: `3306`
   - Banco: `quarkusdb`
   - Usuário: `quarkus`
   - Senha: `quarkus123`
   - Volume persistente: `mysql_data`

2. **Backend (Quarkus)**
   - Porta: `8080`
   - Health check: `/q/health`
   - Perfil: `docker` (configurado em `application.properties`)

3. **Frontend (React + Nginx)**
   - Porta: `3000`
   - Build otimizado para produção
   - API URL: `http://backend:8080`

### Dados Iniciais

O banco de dados é inicializado com:
- **4 clientes** de exemplo
- **8 produtos** de mercado
- Estrutura completa das tabelas

## 📦 Build e Deploy

### Docker (Recomendado)

```bash
# Build e execução completa
./docker-run.sh

# Ou manualmente
docker compose -f src/main/docker/docker-compose.yml up --build -d
```

### Desenvolvimento Local

#### Backend
```bash
# Build para produção
./mvnw clean package -Dquarkus.profile=prod

# Executar JAR
java -jar target/quarkus-app/quarkus-run.jar
```

#### Frontend
```bash
cd frontend

# Build para produção
npm run build

# Servir arquivos estáticos
npm install -g serve
serve -s build -l 3000
```

### Produção com Docker

```bash
# Build das imagens
docker compose -f src/main/docker/docker-compose.yml build

# Executar em background
docker compose -f src/main/docker/docker-compose.yml up -d

# Ver logs
docker compose -f src/main/docker/docker-compose.yml logs -f

# Parar serviços
docker compose -f src/main/docker/docker-compose.yml down
```

## 🛠️ Tecnologias Utilizadas

### Backend
- **Quarkus**: Framework Java superrápido
- **Hibernate Panache**: ORM simplificado
- **JAX-RS**: API REST
- **Bean Validation**: Validação de dados
- **H2/PostgreSQL**: Banco de dados
- **OpenAPI**: Documentação da API

### Frontend
- **React**: Biblioteca JavaScript para UI
- **Bootstrap 5**: Framework CSS responsivo
- **React Bootstrap**: Componentes React
- **React Router**: Roteamento SPA
- **Axios**: Cliente HTTP
- **Bootstrap Icons**: Ícones vetoriais

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/nova-feature`)
3. Commit suas mudanças (`git commit -am 'Adiciona nova feature'`)
4. Push para a branch (`git push origin feature/nova-feature`)
5. Abra um Pull Request

## 📝 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

## 👨‍💻 Autor

**Fabricio** - Desenvolvimento Full-Stack

## 🙋‍♂️ Suporte

Para dúvidas ou problemas, abra uma issue no repositório ou entre em contato.

---

**⭐ Se este projeto foi útil, dê uma estrela!**