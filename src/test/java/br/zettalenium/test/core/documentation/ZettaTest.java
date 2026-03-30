package br.zettalenium.test.core.documentation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotação necessária em todos os testes do framework a fim
 * de gerar uma documentação HTML que pode ser utilizada 
 * em auditorias de qualidade.
 * 
 * @author Terra
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ZettaTest {
	
	String qaAnalyst();
	
	String description();
	
	String createdAt();
	
	String lastRevisedAt() default "";
	
	int sprint() default -1;
	
	int[] cards() default {};
	
	String notes() default "";
	
}
