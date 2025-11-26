package com.fabricio.entidade;

import jakarta.persistence.Entity;

@Entity
public class Teste extends Entidade {


//	@Id
//	@GeneratedValue(strategy = GenerationType.UUID)
//	public UUID id;

	public Teste() {
		this.teste="padra";
		System.out.println("padrao2");
	}
//
//	public Teste(UUID id, String nome) {
//		this.id =id;
//		this.nome = nome;
//		this.teste = "teste0";
//		
//		this.teste = "teste1";
//		System.out.println("Teste1: "+teste);
//		}
//	
//
//	public Teste(UUID id, String nome, String teste) {
//		this.id =id;
//		this.nome = nome;
//		
//		this.teste = "teste2: "+teste;
//		System.out.println("Teste2: "+teste);
//		}
//
//	
//
//	public Teste(String nome, String teste) {
////		this.id =id;
//		this.nome = nome;
//		
//		this.teste = "teste3: "+teste;
//		System.out.println("Teste3: "+teste);
//		}

	

	
	public String nome;
	public String teste="iniciox";
}