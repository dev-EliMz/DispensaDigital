package com.develimz.gerenciamento_dispensa.services;

import com.develimz.gerenciamento_dispensa.entities.Categoria;
import com.develimz.gerenciamento_dispensa.entities.Item;

public interface DispensaService {

	Item cadastrarItem(Item item);
	Item[] listarItens();
	Item buscarItem(String id);
	Item atualizarItem(Item item);
	void removerItem(String id);
	Item[] listarExpirados();
	Item[] listarProximosAExpirar(int prazo);
	Categoria cadastrarCategoria(Categoria categoria);
	Categoria removerCategoria(String categoriaId);
	Categoria[] listarCategorias();
	Item[] listarPorCategoria(Categoria categoria);
	Item registrarEntrada(String id, int quantidade);
	Item registrarSaida(String id, int quantidade);
	
}
