package br.com.pratiqueanhembi.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexaoBanco {

    private static final String URL;
    private static final String USUARIO;
    private static final String SENHA;

    static {
        Properties props = new Properties();
        try (InputStream in = ConexaoBanco.class.getResourceAsStream("/banco.properties")) {
            if (in == null) {
                throw new ExceptionInInitializerError("banco.properties nao encontrado no classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Falha ao carregar banco.properties: " + e.getMessage());
        }
        URL = props.getProperty("db.url");
        USUARIO = props.getProperty("db.usuario");
        SENHA = props.getProperty("db.senha");
    }

    private ConexaoBanco() {
    }

    public static Connection obter() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
