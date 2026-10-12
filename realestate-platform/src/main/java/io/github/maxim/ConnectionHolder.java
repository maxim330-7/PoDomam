package io.github.maxim;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConnectionHolder {
    private final DataSource dataSource;
    private final Set<Connection> allConnections = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final ThreadLocal<Connection> threadConnection = new ThreadLocal<>();
    private final ThreadLocal<Boolean> inTransaction = ThreadLocal.withInitial(() -> false);

    public ConnectionHolder(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Connection getConnection() {
        if (Boolean.TRUE.equals(inTransaction.get())) {
            Connection tx = threadConnection.get();
            if (tx == null || isClosed(tx)) {
                throw new IllegalStateException(
                        "Transactional connection is closed; cannot reopen in the same transaction");
            }
            return tx;
        }

        Connection current = threadConnection.get();
        if (current != null && !isClosed(current)) {
            return current;
        }

        Connection fresh = openConnection();
        threadConnection.set(fresh);
        return fresh;
    }

    private boolean isClosed(Connection c) {
        try {
            return c.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }

    private Connection openConnection() {
        try {
            Connection c = dataSource.getConnection();
            allConnections.add(c);
            return c;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to open connection", e);
        }
    }

    public void startTransaction() {
        try {
            Connection c = openConnection();
            c.setAutoCommit(false);
            threadConnection.set(c);
            inTransaction.set(true);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to start transaction", e);
        }
    }

    public void commit() {
        Connection c = threadConnection.get();
        if (c == null) throw new IllegalStateException("No transaction to commit");
        try {
            c.commit();
            c.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException("Commit failed", e);
        } finally {
            inTransaction.set(false);
        }
    }

    public void rollback() {
        Connection c = threadConnection.get();
        if (c == null) throw new IllegalStateException("No transaction to rollback");
        try {
            c.rollback();
            c.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException("Rollback failed", e);
        } finally {
            inTransaction.set(false);
        }
    }

    @PreDestroy
    public void closeAll() {
        for (Connection c : allConnections) {
            try {
                if (!c.isClosed()) c.close();
            } catch (SQLException ignored) {
            }
        }
        allConnections.clear();
        threadConnection.remove();
        inTransaction.remove();
    }


}