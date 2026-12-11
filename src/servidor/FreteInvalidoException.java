package servidor;

public class FreteInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    public FreteInvalidoException(String mensagem) {
        super(mensagem);
    }
}
