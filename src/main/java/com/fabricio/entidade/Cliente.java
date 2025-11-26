package com.fabricio.entidade;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.Filter;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.criteria.JoinType;

@Entity
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Cliente extends Entidade {

	public Cliente() {
	}

	public String nome;
	public String email;

	@OneToMany(orphanRemoval = true, mappedBy = "cliente", cascade = CascadeType.ALL, targetEntity = Pedido.class)
	@Filter(name = "itemNaoExcluidoFilter")
//	@JsonManagedReference	
	public List<Pedido> listaPedido = new ArrayList<Pedido>();


	  public void adicionarPedido(Pedido pedido) {
	        pedido.cliente = this;
	        this.listaPedido.add(pedido);
	    }

	    public static List<Cliente> buscarPorNome(String nome) {
	        return list("LOWER(nome) LIKE LOWER(?1)", "%" + nome + "%");
	    }

	    public static Cliente buscarPorEmail(String email) {
	        return find("email", email).firstResult();
	    }

	    public static List<Cliente> buscarAtivos() {
	        return list("deletedAt is null");
	    }

	    public static Cliente buscarPorIdComPedidos(UUID id) {
	        var em = getEntityManager();
	        var cb = em.getCriteriaBuilder();

	        var cq = cb.createQuery(Cliente.class);
	        var root = cq.from(Cliente.class);

	        // JOIN FETCH (não existe "fetch" no CriteriaBuilder puro)
	        // mas Hibernate trata root.fetch("listaPedido") como JOIN FETCH
//	        root.fetch("listaPedido", javax.persistence.criteria.JoinType.LEFT);
	        root.fetch("listaPedido", JoinType.LEFT);


	        // WHERE id = :id
	        cq.select(root).where(cb.equal(root.get("id"), id));

	        // DISTINCT para evitar duplicações
	        cq.distinct(true);

	        Cliente singleResult = em.createQuery(cq).getSingleResult();
			return singleResult;
	    }
	    
}
