package co.edu.udistrital.abstractfactory.model.base;

import co.edu.udistrital.abstractfactory.model.ITourniquet;
import co.edu.udistrital.abstractfactory.model.domain.TransitAccount;
import co.edu.udistrital.abstractfactory.model.domain.TransitAccountRepository;

/**
 * Implementación base para torniquetes que centraliza validación de saldo, cobro y bloqueo.
 */
public abstract class AbstractTourniquet implements ITourniquet {

    private final TransitAccountRepository repository;
    private final double fare;
    private boolean unlocked;
    private String lastStatus;

    /**
     * Inicializa el torniquete con su repositorio de cuentas y tarifa.
     *
     * @param repository repositorio de cuentas de la tecnología correspondiente
     * @param fare       tarifa finita mayor que cero aplicada al ingreso
     * @param deviceTag  etiqueta identificadora del dispositivo
     * @throws IllegalArgumentException si algún argumento es nulo, vacío o no positivo
     */
    protected AbstractTourniquet(TransitAccountRepository repository, double fare, String deviceTag) {
        if (repository == null) {
            throw new IllegalArgumentException("El repositorio de cuentas no puede ser nulo.");
        }
        if (!Double.isFinite(fare) || fare <= 0) {
            throw new IllegalArgumentException("La tarifa del torniquete debe ser un número finito mayor que cero.");
        }
        if (deviceTag == null || deviceTag.isBlank()) {
            throw new IllegalArgumentException("La etiqueta del dispositivo no puede ser nula o vacía.");
        }
        this.repository = repository;
        this.fare = fare;
        this.unlocked = false;
        this.lastStatus = "Torniquete bloqueado. Presente su credencial.";
    }

    @Override
    public boolean validateAccess(String credential) {
        TransitAccount.validateCredential(credential);
        TransitAccount account = repository.find(credential);
        if (account == null) {
            lock();
            showStatus("Credencial no registrada en esta tecnología.");
            return false;
        }
        if (!account.deductFare(fare)) {
            lock();
            showStatus("Saldo insuficiente ($" + account.getBalance() + "). Tarifa: $" + fare + ".");
            return false;
        }
        unlock();
        showStatus("Tarifa cobrada: $" + fare + ". Saldo restante: $" + account.getBalance());
        return true;
    }

    @Override
    public void unlock() {
        this.unlocked = true;
    }

    @Override
    public void lock() {
        this.unlocked = false;
    }

    @Override
    public void showStatus(String message) {
        this.lastStatus = message == null ? "" : message;
    }

    @Override
    public boolean isUnlocked() {
        return unlocked;
    }

    @Override
    public String getLastStatus() {
        return lastStatus;
    }
}
