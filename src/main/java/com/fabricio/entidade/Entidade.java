package com.fabricio.entidade;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.FilterDef;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PreRemove;

@MappedSuperclass
@FilterDef(
	    name = "itemNaoExcluidoFilter", 
	    defaultCondition = "deleted_at IS NULL"
	)
public class Entidade extends PanacheEntityBase {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	public UUID id;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	public LocalDateTime createdAt;

	@Column(name = "deleted_at")
	public LocalDateTime deletedAt;

	@PreRemove
	public void preRemove() {
		this.deletedAt = LocalDateTime.now();
	}

}
