package br.ima.test.web;

public enum Botao {
	/* Manter em ordem alfabética */
	ADICIONAR("adicionar-button"),
	ADICIONAR_ESTABELECIMENTO("adicionar-estabelecimento-button"),
	ADICIONAR_NOVO("adicionar-novo-button"),
	AVALIAR("avaliar-button"),
	CAMPO_COMPLEMENTAR("campos-complementares-button"),
	CANCELAR("cancelar-button"),
	CONFIRMAR("confirmar-button"),
	EDITAR("editar-button"),
	ENTRAR("entrar-button"),
	FECHAR("fechar-button"),
	FILTRAR("filter-button"),
	INATIVAR("inativar-button"),
	PESQUISAR("search-button"),
	SALVAR("salvar-button"),
	VISUALIZAR("visualizar-button"),
	VOLTAR("voltar-button");

	private final String id;

	Botao(String id) {
		this.id = id;
	}

	public String getId() {
		return this.id;
	}

}
