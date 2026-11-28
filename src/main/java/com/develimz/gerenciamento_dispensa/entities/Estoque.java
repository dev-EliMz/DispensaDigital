package com.develimz.gerenciamento_dispensa.entities;

public class Estoque {

	private int quantidadeMinima;
	private int quantidadeAtual;
	
	public Estoque() {
		super();
	}

	public Estoque(int quantidadeMinima, int quantidadeAtual) {
		super();
		this.quantidadeMinima = quantidadeMinima;
		this.quantidadeAtual = quantidadeAtual;
	}

	public int getQuantidadeMinima() {
		return quantidadeMinima;
	}

	public void setQuantidadeMinima(int quantidadeMinima) {
		this.quantidadeMinima = quantidadeMinima;
	}

	public int getQuantidadeAtual() {
		return quantidadeAtual;
	}

	public void setQuantidadeAtual(int quantidadeAtual) {
		this.quantidadeAtual = quantidadeAtual;
	} 
	
	public void adicionarUnidades(int quantidade) {
		if (quantidade <= 0) throw new IllegalArgumentException("A quantidade adicionada ao estoque não pode ser zero ou negativa.");
		
		quantidadeAtual += quantidade;
	}
	
	public void removerUnidades(int quantidade) {
		if (quantidade <= 0) 
			throw new IllegalArgumentException("A quantidade retirada do estoque não pode ser zero ou negativa.");
		if (quantidade > quantidadeAtual) 
			throw new IllegalArgumentException("A quantidade informada para retirada é maior do que a quantidade em estoque.");
		
		quantidadeAtual -= quantidade;
	}
}
