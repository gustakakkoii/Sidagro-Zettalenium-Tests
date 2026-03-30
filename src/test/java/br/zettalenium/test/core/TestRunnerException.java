package br.zettalenium.test.core;

import java.io.PrintStream;
import java.io.PrintWriter;

/**
 * Classe que engloba qualquer exceção que não seja Runtime.
 * 
 * @author Terra
 *
 */
public class TestRunnerException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final Throwable e;

    public TestRunnerException(Throwable e) {
        this.e = e;
    }

    @Override
    public String getMessage() {
        return e.getMessage();
    }

    @Override
    public StackTraceElement[] getStackTrace() {
        return e.getStackTrace();
    }

    @Override
    public void printStackTrace() {
        e.printStackTrace();
    }
    
    @Override
    public void printStackTrace(PrintStream s) {
        e.printStackTrace(s);
    }

    @Override
    public void printStackTrace(PrintWriter s) {
        e.printStackTrace(s);
    }

    @Override
    public String getLocalizedMessage() {
        return e.getLocalizedMessage();
    }
    
    @Override
    public synchronized Throwable getCause() {
        return e.getCause();
    }

}
