package com.develimz.gerenciamento_dispensa.exceptions;

public class CategoriaNaoEncontradaException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	public CategoriaNaoEncontradaException(String message) {
		super(message);
	}
	
}
