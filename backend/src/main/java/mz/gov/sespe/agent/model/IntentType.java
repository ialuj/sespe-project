package mz.gov.sespe.agent.model;

public enum IntentType {
    SELECT, INSERT, UPDATE, DELETE, DDL, OTHER, AMBIGUOUS;

	public static IntentType classify(String question) {
	    String q = question.toLowerCase();
	    if (q.matches(".*\\b(criar|create|alterar|alter|drop|adicionar coluna|create view|create index|create sequence|create function|create procedure|create trigger|grant|revoke)\\b.*"))
	        return DDL;
	    if (q.matches(".*\\b(apagar|eliminar|remover|deletar|delete|limpar)\\b.*")) return DELETE;
	    if (q.matches(".*\\b(atualizar|actualizar|alterar|modificar|corrigir|update|mudar estado)\\b.*")) return UPDATE;
	    if (q.matches(".*\\b(inserir|adicionar|registar|registrar|criar registo|insert|novo registo)\\b.*")) return INSERT;
	    if (q.matches(".*\\b(lista|listar|mostrar|mostra|consultar|consulta|quantos|quais|ver|relat[oó]rio|selecionar|select|obter|buscar|procurar|total|soma|m[eé]dia|contar|agrupar|estat[ií]stica)\\b.*"))
	        return SELECT;
	    return OTHER;
	}
}