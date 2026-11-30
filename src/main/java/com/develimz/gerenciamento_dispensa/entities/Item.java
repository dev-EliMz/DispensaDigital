package com.develimz.gerenciamento_dispensa.entities;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Item {
	
	private long id;
	private String name;
	private LocalDate prazoValidade;
	private String unidadeMedida;
	private Estoque estoque;
	private Categoria categoria;


	public Item(long id, String name, LocalDate prazoValidade,
				String unidadeMedida, int quantidadeMin,
				int quantidade, Categoria categoria) {

		this(id, name, prazoValidade, unidadeMedida,
				quantidadeMin, quantidade, categoria, true);

		if (diasParaData(prazoValidade) < 0) {
			throw new IllegalArgumentException(
					"O prazo de validade informado já expirou."
			);
		}
	}

	// Construtor utilizado pelo repositório para recuperar dados do banco.
	public static Item recuperarDoBanco(long id, String name,
										LocalDate prazoValidade, String unidadeMedida,
										int quantidadeMin, int quantidade, Categoria categoria) {

		return new Item(id, name, prazoValidade, unidadeMedida,
				quantidadeMin, quantidade, categoria, false);
	}

	// Construtor auxiliar responsável pela inicialização.
	private Item(long id, String name, LocalDate prazoValidade,
				 String unidadeMedida, int quantidadeMin,
				 int quantidade, Categoria categoria,
				 boolean validarValidade) {

		if (quantidadeMin < 0) {
			throw new IllegalArgumentException(
					"A quantidade mínima não pode ser negativa."
			);
		}

		if (quantidade < 0 || (validarValidade && quantidade == 0)) {
			throw new IllegalArgumentException(
					"A quantidade do produto é inválida."
			);
		}
		this.id = id;
		this.name = name;
		this.prazoValidade = prazoValidade;
		this.unidadeMedida = unidadeMedida;
		this.estoque = new Estoque(quantidadeMin, quantidade);
		this.categoria = categoria;
	}


	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public LocalDate getPrazoValidade() {
		return prazoValidade;
	}

	public void setPrazoValidade(LocalDate prazoValidade) {
		this.prazoValidade = prazoValidade;
	}

	public long getId() {
		return id;
	}

	public String getUnidadeMedida() {
		return unidadeMedida;
	}
	
	public long getDiasParaExpirar() {
		return diasParaData(prazoValidade);
	}
	
	public boolean estaExpirado() {
	    return prazoValidade.isBefore(LocalDate.now());
	}
	
	public boolean estaAcabando() {
	    return estoque.getQuantidadeAtual()
	        <= estoque.getQuantidadeMinima();
	}
	
	public int getQuantidade() {
		return estoque.getQuantidadeAtual();
	}
	
	public int getQuantidadeMinima() {
		return estoque.getQuantidadeMinima();
	}
	
	public void adicionarUnidades(int quantidade) {
		estoque.adicionarUnidades(quantidade);
	}
	
	public void removerUnidades(int quantidade) {
		estoque.removerUnidades(quantidade);
	}
	
	public Categoria getCategoria() {
		return categoria;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}
	
	private long diasParaData(LocalDate data) {
		LocalDate today = LocalDate.now();
		return ChronoUnit.DAYS.between(today, data);
	}
	
}
