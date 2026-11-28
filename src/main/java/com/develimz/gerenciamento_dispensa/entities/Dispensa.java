package com.develimz.gerenciamento_dispensa.entities;

public class Dispensa {
	
	private String storageFile;
	private Item itemArray[];
	

	public Dispensa(String storageFile, Item[] itemArray) {
		super();
		this.storageFile = storageFile;
		this.itemArray = itemArray;
	}

	public String getStorageFile() {
		return storageFile;
	}

	public void setStorageFile(String storageFile) {
		this.storageFile = storageFile;
	}

	public Item[] getItemArray() {
		return itemArray;
	}
	
	
}
