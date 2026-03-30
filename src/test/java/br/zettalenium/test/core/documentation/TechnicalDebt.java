package br.zettalenium.test.core.documentation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * Anotação para marcar métodos que possuem dívida técnica.
 * * Permite documentar o motivo da dívida, quem a identificou e
 * a data em que foi registrada.
 *
 * @author Joao
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface TechnicalDebt {
	/**
	 * @return Descrição do problema.
	 */
	String description();

	String author() default "Não informado";

	String date();
}