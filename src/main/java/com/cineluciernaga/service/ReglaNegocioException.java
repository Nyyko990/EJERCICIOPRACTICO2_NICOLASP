package com.cineluciernaga.service;

//Error de una regla del negocio; el mensaje es una clave de messages.properties
//que el controlador traduce y muestra en el toast
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Object[] argumentos;

    public ReglaNegocioException(String claveMensaje, Object... argumentos) {
        super(claveMensaje);
        this.argumentos = argumentos;
    }

    public String getClaveMensaje() {
        return getMessage();
    }

    public Object[] getArgumentos() {
        return argumentos;
    }
}
