package com.inmobiliaria.config;

import java.sql.Connection;
import java.sql.SQLException;
import org.hibernate.engine.jdbc.connections.spi.ConnectionProvider;
import org.hibernate.service.UnknownUnwrapTypeException;

/** El ORM usa las mismas credenciales y la misma protección de la base de pruebas que los DAO JDBC. */
public final class ConexionHibernate implements ConnectionProvider {

    @Override
    public Connection getConnection() throws SQLException {
        return Conexion.getConnection();
    }

    @Override
    public void closeConnection(Connection conexion) throws SQLException {
        conexion.close();
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class<?> tipo) {
        return tipo.isInstance(this);
    }

    @Override
    public <T> T unwrap(Class<T> tipo) {
        if (!isUnwrappableAs(tipo)) {
            throw new UnknownUnwrapTypeException(tipo);
        }
        return tipo.cast(this);
    }
}
