package co.edu.udistrital.abstractfactory;

import co.edu.udistrital.abstractfactory.controller.Client;
import co.edu.udistrital.abstractfactory.model.IDisplay;
import co.edu.udistrital.abstractfactory.model.ITopUpMachine;
import co.edu.udistrital.abstractfactory.model.ITourniquet;
import co.edu.udistrital.abstractfactory.model.MechanismFactory;
import co.edu.udistrital.abstractfactory.model.domain.StationConfig;
import co.edu.udistrital.abstractfactory.model.nfc.NfcDisplay;
import co.edu.udistrital.abstractfactory.model.nfc.NfcStationFactory;
import co.edu.udistrital.abstractfactory.model.nfc.NfcTopUpMachine;
import co.edu.udistrital.abstractfactory.model.nfc.NfcTourniquet;
import co.edu.udistrital.abstractfactory.model.qr.QrDisplay;
import co.edu.udistrital.abstractfactory.model.qr.QrStationFactory;
import co.edu.udistrital.abstractfactory.model.qr.QrTopUpMachine;
import co.edu.udistrital.abstractfactory.model.qr.QrTourniquet;
import co.edu.udistrital.io.view.IOut;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Suite de pruebas JUnit 5 para validar coherencia de familias, operación caja negra, invariantes y OCP.
 */
class AbstractFactoryJUnitTest {

    private static class StubOut implements IOut {
        private final List<String> messages = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override
        public void show(String message) {
            messages.add(message);
        }

        @Override
        public void showLine(String message) {
            messages.add(message);
        }

        @Override
        public void showError(String errorMessage) {
            errors.add(errorMessage);
        }
    }

    @Test
    void nfcFactoryProducesCoherentNfcFamily() {
        MechanismFactory factory = new NfcStationFactory();

        assertInstanceOf(NfcTourniquet.class, factory.createTourniquet());
        assertInstanceOf(NfcDisplay.class, factory.createDisplay());
        assertInstanceOf(NfcTopUpMachine.class, factory.createTopUpMachine());
    }

    @Test
    void qrFactoryProducesCoherentQrFamily() {
        MechanismFactory factory = new QrStationFactory();

        assertInstanceOf(QrTourniquet.class, factory.createTourniquet());
        assertInstanceOf(QrDisplay.class, factory.createDisplay());
        assertInstanceOf(QrTopUpMachine.class, factory.createTopUpMachine());
    }

    @Test
    void clientOperatesAsBlackBoxThroughTopUpAndEntryFlow() {
        StationConfig config = StationConfig.loadDefault();
        StubOut out = new StubOut();
        Client client = new Client(new NfcStationFactory(), out);

        assertTrue(client.topUpCredential("NFC-900123", config.nfcFare() + 1000.0));
        assertEquals(config.nfcFare() + 1000.0, client.consultBalance("NFC-900123"));
        assertTrue(out.messages.stream().anyMatch(m -> m.contains("****0123") && !m.contains("NFC-900123")));

        assertTrue(client.processPassengerEntry("NFC-900123"));
        assertEquals(1000.0, client.consultBalance("NFC-900123"));
        assertFalse(client.processPassengerEntry("NFC-900123"));
    }

    @Test
    void rejectsNullFactoryNonPositiveOrNonFiniteAmountsAndInvalidCredentials() {
        StubOut out = new StubOut();

        assertThrows(IllegalArgumentException.class, () -> new Client(null, out));
        assertThrows(IllegalArgumentException.class, () -> new Client(new QrStationFactory(), null));

        Client client = new Client(new QrStationFactory(), out);
        assertThrows(IllegalArgumentException.class, () -> client.topUpCredential("QR-100", 0.0));
        assertThrows(IllegalArgumentException.class, () -> client.topUpCredential("QR-100", -1500.0));
        assertThrows(IllegalArgumentException.class, () -> client.topUpCredential("QR-100", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> client.topUpCredential("QR-100", Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> client.topUpCredential("   ", 3000.0));
        assertThrows(IllegalArgumentException.class, () -> client.processPassengerEntry(null));
    }

    @Test
    void openClosedPrincipleAllowsAddingThirdStubFactoryWithoutModifyingClient() {
        double globalFare = StationConfig.loadDefault().globalFare();

        MechanismFactory biometricStubFactory = new MechanismFactory() {
            private double balance = 0.0;

            @Override
            public ITourniquet createTourniquet() {
                return new ITourniquet() {
                    private boolean unlocked = false;
                    private String status = "";

                    @Override
                    public boolean validateAccess(String credential) {
                        if (balance >= globalFare) {
                            balance -= globalFare;
                            unlocked = true;
                            status = "Acceso biométrico aprobado";
                            return true;
                        }
                        unlocked = false;
                        status = "Saldo biométrico insuficiente";
                        return false;
                    }

                    @Override
                    public void unlock() {
                        unlocked = true;
                    }

                    @Override
                    public void lock() {
                        unlocked = false;
                    }

                    @Override
                    public void showStatus(String message) {
                        status = message;
                    }

                    @Override
                    public boolean isUnlocked() {
                        return unlocked;
                    }

                    @Override
                    public String getLastStatus() {
                        return status;
                    }
                };
            }

            @Override
            public IDisplay createDisplay() {
                return new IDisplay() {
                    private String lastMessage = "";

                    @Override
                    public void showMessage(String message) {
                        lastMessage = message;
                    }

                    @Override
                    public void showValidationResult(boolean granted, String detail) {
                        lastMessage = (granted ? "OK: " : "FAIL: ") + detail;
                    }

                    @Override
                    public String getLastDisplayedMessage() {
                        return lastMessage;
                    }
                };
            }

            @Override
            public ITopUpMachine createTopUpMachine() {
                return new ITopUpMachine() {
                    private String receipt = "";

                    @Override
                    public boolean topUp(String credential, double amount) {
                        if (!Double.isFinite(amount) || amount <= 0) {
                            throw new IllegalArgumentException("Monto inválido");
                        }
                        balance += amount;
                        receipt = "Recibo BIOMETRIC: $" + balance;
                        return true;
                    }

                    @Override
                    public double checkBalance(String credential) {
                        return balance;
                    }

                    @Override
                    public void printReceipt() {
                    }

                    @Override
                    public String getLastReceipt() {
                        return receipt;
                    }
                };
            }
        };

        Client client = new Client(biometricStubFactory, new StubOut());
        assertTrue(client.topUpCredential("BIO-01", globalFare + 500.0));
        assertTrue(client.processPassengerEntry("BIO-01"));
        assertEquals(500.0, client.consultBalance("BIO-01"));
    }
}
