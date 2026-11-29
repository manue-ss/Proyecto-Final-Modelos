// Archivo: ClientControllerTest.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.LineBreakFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clase de pruebas unitarias segregada para validar la única fachada pública del módulo
 * (ClientInterpreter), la ocultación a nivel de paquete de las clases internas y el retorno
 * de cadenas crudas con delimitador para la interfaz gráfica común.
 */
public class ClientControllerTest {

    private final IOFactory ioFactory = new IOFactory();
    private ClientInterpreter facade;

    @BeforeEach
    public void setUp() {
        facade = new ClientInterpreter(ioFactory.consoleOut());
    }

    @Test
    public void testClientInterpreterIsOnlyPublicClassInModule() {
        assertTrue(Modifier.isPublic(ClientInterpreter.class.getModifiers()));
        assertFalse(Modifier.isPublic(IAccessExpression.class.getModifiers()));
        assertFalse(Modifier.isPublic(TerminalTokenExpression.class.getModifiers()));
        assertFalse(Modifier.isPublic(AndExpression.class.getModifiers()));
        assertFalse(Modifier.isPublic(OrExpression.class.getModifiers()));
        assertFalse(Modifier.isPublic(NotExpression.class.getModifiers()));
        assertFalse(Modifier.isPublic(TravelContext.class.getModifiers()));
        assertFalse(Modifier.isPublic(IRuleParser.class.getModifiers()));
        assertFalse(Modifier.isPublic(BooleanRuleParser.class.getModifiers()));
        assertFalse(Modifier.isPublic(IStationValidator.class.getModifiers()));
        assertFalse(Modifier.isPublic(StationValidator.class.getModifiers()));
        assertFalse(Modifier.isPublic(Main.class.getModifiers()));
    }

    @Test
    public void testFacadeObjectCreationAndPatternExecutionReturnRawDelimitedStrings() {
        assertFalse(facade.hasRegisteredTrips());

        String trip1Raw = facade.createTravelContext(
                "TULLAVE-801", "Portal Norte", "ZONA_NORTE", "HORA_PICO", "DIA_HABIL"
        );
        String trip2Raw = facade.createTravelContext(
                "TULLAVE-802", "Portal Norte", "ZONA_NORTE", "HORA_PICO", "DIA_FESTIVO"
        );

        assertTrue(facade.hasRegisteredTrips());
        assertTrue(trip1Raw.contains(facade.getLineDelimiter()));
        assertTrue(trip2Raw.contains("Tarjeta: TULLAVE-802"));

        String policyRaw = facade.updatePolicy(
                "Política Norte Días Hábiles",
                "ZONA_NORTE AND NOT DIA_FESTIVO"
        );
        assertTrue(policyRaw.contains("(ZONA_NORTE AND (NOT DIA_FESTIVO))"));

        String report1 = facade.validateRegisteredTrip("TULLAVE-801");
        String report2 = facade.validateRegisteredTrip("TULLAVE-802");

        assertTrue(report1.contains(StationValidator.DECISION_AUTHORIZED));
        assertTrue(report2.contains(StationValidator.DECISION_DENIED));

        List<String> bulkReports = facade.validateAllRegisteredTrips();
        assertEquals(2, bulkReports.size());

        String customRuleReport = facade.interpretCustomRule(
                "HORA_NOCTURNA OR DIA_FESTIVO",
                "TULLAVE-803",
                "Banderas",
                "ZONA_OCCIDENTE",
                "HORA_PICO",
                "DIA_FESTIVO"
        );
        assertTrue(customRuleReport.contains(StationValidator.DECISION_AUTHORIZED));
        assertTrue(facade.getActivePolicy().contains("(ZONA_NORTE AND (NOT DIA_FESTIVO))"));
    }

    @Test
    public void testExternalLineBreakFormatterTransformsFacadeRawStringsForGui() {
        String rawReport = facade.validateTrip(
                "TULLAVE-901", "Museo Nacional", "ZONA_CENTRO", "HORA_VALLE", "DIA_HABIL"
        );
        String formattedText = LineBreakFormatter.format(rawReport, facade.getLineDelimiter());

        assertTrue(rawReport.contains(facade.getLineDelimiter()));
        assertFalse(rawReport.contains(System.lineSeparator()));
        assertTrue(formattedText.contains(System.lineSeparator()));
        assertFalse(formattedText.contains(facade.getLineDelimiter()));
    }

    @Test
    public void testFacadeNullDependenciesAndInvalidQueriesThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new ClientInterpreter(null));
        assertThrows(IllegalArgumentException.class, () -> facade.validateRegisteredTrip("NO-EXISTE"));
        assertThrows(IllegalArgumentException.class, () -> facade.validateAllRegisteredTrips());
    }
}
