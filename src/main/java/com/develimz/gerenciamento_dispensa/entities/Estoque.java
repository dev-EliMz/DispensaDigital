package com.develimz.gerenciamento_dispensa.entities;

public class Estoque {

	private int quantidadeMinima;
	private int quantidadeAtual;

	public Estoque(int quantidadeMinima, int quantidadeAtual) {
		if (quantidadeMinima < 0)
			throw new IllegalArgumentException("A quantidade mínima não pode ser menor que zero.");
		if (quantidadeAtual < 0)
			throw new IllegalArgumentException("A quantidade inicial do item não pode ser menor zero.");
		
		this.quantidadeMinima = quantidadeMinima;
		this.quantidadeAtual = quantidadeAtual;
	}

	public int getQuantidadeMinima() {
		return quantidadeMinima;
	}

	public void setQuantidadeMinima(int quantidadeMinima) {
		if (quantidadeMinima < 0)
			throw new IllegalArgumentException("A quantidade mínima não pode ser menor que zero.");
		this.quantidadeMinima = quantidadeMinima;
	}

	public int getQuantidadeAtual() {
		return quantidadeAtual;
	}
	
	public void adicionarUnidades(int quantidade) {
		if (quantidade <= 0) throw new IllegalArgumentException("A quantidade adicionada ao estoque não pode ser zero ou negativa.");
		
		quantidadeAtual += quantidade;
	}
	
	public void removerUnidades(int quantidade) {
		if (quantidade <0)
			throw new IllegalArgumentException("A quantidade retirada do estoque não pode ser menor que zero ou negativa.");
		if (quantidade > quantidadeAtual) 
			throw new IllegalArgumentException("A quantidade informada para retirada é maior do que a quantidade em estoque.");
		
		quantidadeAtual -= quantidade;
	}
}
