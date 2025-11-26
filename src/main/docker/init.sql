-- init.sql - Sistema de Mercado Generic
CREATE DATABASE IF NOT EXISTS quarkusdb;
USE quarkusdb;

-- Tabela Cliente
CREATE TABLE IF NOT EXISTS cliente (
    id VARCHAR(36) PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL
);

-- Tabela Produto
CREATE TABLE IF NOT EXISTS produto (
    id VARCHAR(36) PRIMARY KEY,
    descricao VARCHAR(255) NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL
);

-- Tabela Pedido
CREATE TABLE IF NOT EXISTS pedido (
    id VARCHAR(36) PRIMARY KEY,
    cliente_id VARCHAR(36) NOT NULL,
    observacao TEXT,
    status ENUM('ABERTO', 'FINALIZADO', 'CANCELADO') NOT NULL DEFAULT 'ABERTO',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
);

-- Tabela ItemPedido
CREATE TABLE IF NOT EXISTS item_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id VARCHAR(36) NOT NULL,
    produto_id VARCHAR(36) NOT NULL,
    quantidade INT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pedido_id) REFERENCES pedido(id),
    FOREIGN KEY (produto_id) REFERENCES produto(id)
);

-- Dados iniciais para teste
INSERT IGNORE INTO cliente (id, nome, email) VALUES
('550e8400-e29b-41d4-a716-446655440001', 'João Silva', 'joao@email.com'),
('550e8400-e29b-41d4-a716-446655440002', 'Maria Santos', 'maria@email.com'),
('550e8400-e29b-41d4-a716-446655440003', 'Carlos Oliveira', 'carlos@email.com'),
('550e8400-e29b-41d4-a716-446655440004', 'Ana Costa', 'ana@email.com');

INSERT IGNORE INTO produto (id, descricao, preco) VALUES
('660e8400-e29b-41d4-a716-446655440001', 'Arroz Branco 1kg', 5.99),
('660e8400-e29b-41d4-a716-446655440002', 'Feijão Carioca 1kg', 8.50),
('660e8400-e29b-41d4-a716-446655440003', 'Óleo de Soja 900ml', 4.99),
('660e8400-e29b-41d4-a716-446655440004', 'Açúcar Refinado 1kg', 3.49),
('660e8400-e29b-41d4-a716-446655440005', 'Café Torrado 500g', 12.99),
('660e8400-e29b-41d4-a716-446655440006', 'Leite Integral 1L', 4.29),
('660e8400-e29b-41d4-a716-446655440007', 'Pão Francês', 0.50),
('660e8400-e29b-41d4-a716-446655440008', 'Queijo Mussarela 500g', 15.99);
