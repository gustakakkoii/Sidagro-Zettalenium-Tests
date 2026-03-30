package br.ima.test.web;

import lombok.Getter;

@Getter
public enum Menu {
	/*Manter em ordem dos menus*/
    //Dados Básicos
	APROVACAO_ESTABELECIMENTO_AGROPECUARIO("Analise Estabelecimento Agropecuario", "aprovacao-estabelecimento-button"),
	APROVACAO_EXPLORACAO_PECUARIA("Exploração Pecuária", "aprovacao-exploracao-button"),
	APROVACACAO_PRODUTOR_PROPRIETARIO("Analise Produtor Proprietario", "aprovacao-produtor-button"),
	CERTIFICADORA_SISBOV("Certificadora SISBOV", "router-link-certificadora-sisbov"),
	CULTURA("Cultura", "router-link-cultura"),
	DIVISAO_MUNICIPAL("Divisão Municipal", "router-link-divisao-municipal"),
	ESPECIE("Especie", "router-link-especie"),
	ESTABELECIMENTO_AGROINDUSTRIAL_POV("Estabelecimento Agroindustrial POV", "router-link-estabelecimento-agroindustrial-pov"),
	ESTABELECIMENTO_AGROPECUARIO("Estabelecimento Agropecuario", "router-link-estabelecimento-agropecuario"),
	EVENTO_PECUARIO("Evento Pecuário", "router-link-evento-pecuario"),
	EXPLORACAO_PECUARIA("Exploração Pecuária", "router-link-exploracao-pecuaria"),
	FORMULARIO_SOLICITACAO_SERVICO("Formulário Solicitação Serviço", "router-link-formulario-solicitacao"),
	INTEGRADORA_COOPERATIVA("Integradora Cooperativa", "router-link-integradora-cooperativa"),
	NOTIFICACAO("Notificação", "router-link-notificacoes"),
	PAPEL("Papel", "router-link-papeis"),
	PESSOA_FISICA ("Pessoa Física", "router-link-pessoafisica"),
	PESSOA_JURIDICA("Pessoa Jurídica", "router-link-pessoajuridica"),
	PRAGA("Praga", "router-link-praga"),
	PRODUTO("Produto", "router-link-produto"),
	PRODUTOR_PROPRIETARIO("Produtor Proprietario","router-link-produtor-proprietario"),
	PROMOTORA_EVENTOS_PECUARIOS("Promotora de Eventos Pecuários", "router-link-promotora-eventos-pecuarios"),
	PROFISSIONAL_AREA_ANIMAL("Profissional Área Animal", "router-link-profissional-area-animal"),
	PROFISSIONAL_AREA_VEGETAL("Profissional Área Vegetal", "router-link-profissional-area-vegetal"),
	PROFISSIONAL_SERVICO_OFICIAL("Profissional de Serviço Oficial", "router-link-profissional-oficial"),
	RECINTO_EVENTOS_PECUARIOS("Estabelecimento/Recinto de Eventos Pecuários", "router-link-estabelecimento-recinto-evento-pecuario"),
	SOLICITACAO_SERVICO("Solicitações de Serviço", "router-link-gerenciar-solicitacao"),
	UNIDADE_ADMINISTRATIVA("Unidade Administrativa","router-link-unidade-administrativa"),
	UNIDADE_MEDIDA("Unidade de Medida", "router-link-unidademedida"),
	USUARIO("Usuários", "router-link-usuario");

	private final String title;
	private final String id;

	Menu(String title, String id) {
		this.title = title;
		this.id = id;
	}
}
