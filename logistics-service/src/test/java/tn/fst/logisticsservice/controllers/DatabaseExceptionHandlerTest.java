package tn.fst.logisticsservice.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionSystemException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseExceptionHandlerTest {

    private final DatabaseExceptionHandler handler =
            new DatabaseExceptionHandler();

    @Test
    void shouldHandleDataAccessException() {
        Exception exception =
                new DataAccessResourceFailureException("Database unavailable");

        ResponseEntity<Map<String, String>> response =
                handler.onDatabaseError(exception);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Base de donnees indisponible",
                response.getBody().get("error"));
        assertEquals("DataAccessResourceFailureException",
                response.getBody().get("detail"));
    }

    @Test
    void shouldHandleTransactionException() {
        Exception exception =
                new TransactionSystemException("Transaction failed");

        ResponseEntity<Map<String, String>> response =
                handler.onDatabaseError(exception);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Base de donnees indisponible",
                response.getBody().get("error"));
        assertEquals("TransactionSystemException",
                response.getBody().get("detail"));
    }
}