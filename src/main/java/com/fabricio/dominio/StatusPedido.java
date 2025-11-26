package com.fabricio.dominio;

public enum StatusPedido {
    
    ABERTO("Aberto", "Pedido em andamento"),
    FINALIZADO("Finalizado", "Pedido concluído"),
    CANCELADO("Cancelado", "Pedido cancelado");

    private final String descricao;
    private final String detalhe;

    StatusPedido(String descricao, String detalhe) {
        this.descricao = descricao;
        this.detalhe = detalhe;
    }

    // Getters
    public String getDescricao() {
        return descricao;
    }

    public String getDetalhe() {
        return detalhe;
    }

    // Método para verificar se o pedido está ativo
    public boolean isAtivo() {
        return this == ABERTO;
    }

    // Método para verificar se o pedido pode ser cancelado
    public boolean podeCancelar() {
        return this == ABERTO || this == FINALIZADO;
    }

    // Método para verificar se o pedido pode ser finalizado
    public boolean podeFinalizar() {
        return this == ABERTO;
    }

    // Método para verificar se o pedido está concluído
    public boolean isConcluido() {
        return this == FINALIZADO || this == CANCELADO;
    }

    // Método para obter enum a partir da string (case insensitive)
    public static StatusPedido fromString(String status) {
        if (status == null) {
            return null;
        }
        try {
            return StatusPedido.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // Método para obter todos os status ativos
    public static StatusPedido[] getStatusAtivos() {
        return new StatusPedido[]{ABERTO};
    }

    // Método para obter todos os status finalizados
    public static StatusPedido[] getStatusFinalizados() {
        return new StatusPedido[]{FINALIZADO, CANCELADO};
    }

    // Método para obter descrição formatada
    public String getDescricaoFormatada() {
        return this.name() + " - " + this.descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}