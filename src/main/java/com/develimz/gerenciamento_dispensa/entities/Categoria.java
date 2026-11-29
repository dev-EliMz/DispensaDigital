package com.develimz.gerenciamento_dispensa.entities;

import java.util.Objects;

public class Categoria {
	
	private long id;
	private String nome;
	
	public Categoria(long id, String nome) {
		this.id = id;
		this.nome = nome;
	}

	public Categoria() {

	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	@Override
	public int hashCode() {
		return Objects.hash(Long.valueOf(id), nome);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Categoria other = (Categoria) obj;
		return id == other.id && Objects.equals(nome, other.nome);
	}
	
}
