package co.edu.udistrital.abstractfactory.model.domain;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repositorio concurrente en memoria para almacenar y recuperar cuentas de
 * tránsito por credencial.
 */
public class TransitAccountRepository {

    private final Map<String, TransitAccount> accounts;

    /**
     * Inicializa un repositorio vacío respaldado por {@link ConcurrentHashMap}.
     */
    public TransitAccountRepository() {
        this.accounts = new ConcurrentHashMap<>();
    }

    /**
     * Obtiene la cuenta asociada a la credencial o la crea con saldo cero si no
     * existe.
     *
     * @param credentialId identificador de la credencial
     *
     * @return cuenta existente o recién creada
     *
     * @throws IllegalArgumentException si la credencial es inválida
     */
    public TransitAccount findOrCreate(String credentialId) {
        TransitAccount.validateCredential(credentialId);

        String normalized = credentialId.trim();
        return accounts.computeIfAbsent(normalized,
                id -> new TransitAccount(id, 0.0));
    }

    /**
     * Busca una cuenta registrada sin crearla.
     *
     * @param credentialId identificador de la credencial
     *
     * @return cuenta asociada, o {@code null} si no existe
     *
     * @throws IllegalArgumentException si la credencial es inválida
     */
    public TransitAccount find(String credentialId) {
        TransitAccount.validateCredential(credentialId);

        return accounts.get(credentialId.trim());
    }
}
