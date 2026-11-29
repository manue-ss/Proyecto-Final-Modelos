// Archivo: ClientInterpreter.java | Paquete: co.edu.udistrital.interpreter
package co.edu.udistrital.interpreter;

import co.edu.udistrital.io.view.IOFactory;
import co.edu.udistrital.io.view.IOut;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Única clase pública del módulo Interpreter que actúa como Fachada (ClientInterpreter).
 * Oculta a nivel de paquete todas las clases del dominio (expresiones AST, contexto, parser y validador),
 * expone métodos de creación y ejecución que retornan cadenas crudas con delimitador para la GUI común,
 * y utiliza la salida de consola únicamente para mensajes de control y depuración.
 */
public class ClientInterpreter {

    private static final String DEFAULT_VALIDATOR_ID = "VAL-EST-01";
    private static final String DEFAULT_POLICY_NAME = "Política Base Zona Norte / No Festivo";
    private static final String DEFAULT_POLICY_RULE = "(ZONA_NORTE AND HORA_VALLE) OR NOT DIA_FESTIVO";

    private final IRuleParser parser;
    private IStationValidator validator;
    private final Map<String, TravelContext> registeredTrips;
    private final IOut debugOut;

    /**
     * Construye la fachada ClientInterpreter inicializando sus componentes internos
     * y conectando la salida de consola para mensajes de control y depuración.
     */
    public ClientInterpreter() {
        this(new IOFactory().consoleOut());
    }

    /**
     * Construye la fachada ClientInterpreter inyectando la salida de control por consola.
     *
     * @param debugOut abstracción de salida para mensajes de control/depuración
     */
    public ClientInterpreter(IOut debugOut) {
        this(
                createDefaultValidator(),
                new BooleanRuleParser(),
                debugOut
        );
    }

    /**
     * Constructor de paquete (package-private) para inyección de dependencias en pruebas unitarias.
     */
    ClientInterpreter(IStationValidator validator, IRuleParser parser, IOut debugOut) {
        if (validator == null || parser == null || debugOut == null) {
            throw new IllegalArgumentException("Las dependencias internas de ClientInterpreter no pueden ser nulas.");
        }
        this.validator = validator;
        this.parser = parser;
        this.registeredTrips = new LinkedHashMap<>();
        this.debugOut = debugOut;
        this.debugOut.showLine("[INTERPRETER-DEBUG] Fachada ClientInterpreter inicializada.");
    }

    private static IStationValidator createDefaultValidator() {
        IRuleParser defaultParser = new BooleanRuleParser();
        IAccessExpression initialTree = defaultParser.parse(DEFAULT_POLICY_RULE);
        return new StationValidator(DEFAULT_VALIDATOR_ID, DEFAULT_POLICY_NAME, initialTree);
    }

    /**
     * Crea y reconfigura el validador de estación con un nuevo identificador, política y regla booleana.
     *
     * @param validatorId identificador del validador
     * @param policyName  nombre de la política tarifaria
     * @param ruleText    expresión booleana en texto
     * @return cadena cruda con delimitador que describe el validador configurado
     */
    public String configureValidator(String validatorId, String policyName, String ruleText) {
        IAccessExpression tree = parser.parse(ruleText);
        this.validator = new StationValidator(validatorId, policyName, tree);
        debugOut.showLine("[INTERPRETER-DEBUG] Método configureValidator ejecutado -> ID: "
                + validatorId + " | AST: " + tree.toGrammarString());
        return validator.toString();
    }

    /**
     * Construye el árbol de expresiones (AST) desde texto y actualiza la política activa del validador.
     *
     * @param policyName nombre descriptivo de la política
     * @param ruleText   expresión booleana en texto
     * @return cadena cruda con delimitador que representa la nueva política activa para la GUI
     */
    public String updatePolicy(String policyName, String ruleText) {
        IAccessExpression parsedTree = parser.parse(ruleText);
        validator.updatePolicy(policyName, parsedTree);
        debugOut.showLine("[INTERPRETER-DEBUG] Método updatePolicy ejecutado -> Política: "
                + validator.getActivePolicyName() + " | AST: " + parsedTree.toGrammarString());
        return validator.toString();
    }

    /**
     * Analiza una regla booleana en texto, construye su árbol sintáctico (AST) y retorna
     * la gramática canónica resultante sin modificar la política del validador.
     *
     * @param ruleText regla booleana en texto
     * @return representación canónica del árbol AST construido
     */
    public String buildCanonicalGrammar(String ruleText) {
        IAccessExpression parsedTree = parser.parse(ruleText);
        String canonical = parsedTree.toGrammarString();
        debugOut.showLine("[INTERPRETER-DEBUG] Árbol AST construido -> " + canonical);
        return canonical;
    }

    /**
     * Crea y registra un objeto de contexto de viaje (TravelContext) para ser evaluado por la GUI.
     *
     * @param cardCode    código de la tarjeta del pasajero
     * @param stationName nombre de la estación
     * @param fareZone    token de zona tarifaria (ej. ZONA_NORTE)
     * @param timeSlot    token de franja horaria (ej. HORA_VALLE)
     * @param dayType     token de tipo de día (ej. DIA_FESTIVO)
     * @return cadena cruda con delimitador que representa el contexto del viaje creado
     */
    public String createTravelContext(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        TravelContext context = new TravelContext(cardCode, stationName, fareZone, timeSlot, dayType);
        registeredTrips.put(context.getCardCode(), context);
        debugOut.showLine("[INTERPRETER-DEBUG] Objeto TravelContext creado y registrado -> Tarjeta: "
                + context.getCardCode());
        return context.toString();
    }

    /**
     * Crea un contexto de viaje, activa el patrón Interpreter evaluando la política activa del validador
     * y retorna la cadena cruda con delimitador para ser formateada o descompuesta por la GUI.
     *
     * @param cardCode    código de la tarjeta del pasajero
     * @param stationName nombre de la estación
     * @param fareZone    token de zona tarifaria
     * @param timeSlot    token de franja horaria
     * @param dayType     token de tipo de día
     * @return cadena cruda con delimitador que integra el contexto y el dictamen del validador
     */
    public String validateTrip(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        TravelContext context = new TravelContext(cardCode, stationName, fareZone, timeSlot, dayType);
        registeredTrips.put(context.getCardCode(), context);
        debugOut.showLine("[INTERPRETER-DEBUG] Patrón Interpreter activado: validateTrip -> Tarjeta: "
                + context.getCardCode() + " | AST: " + validator.getActiveExpression().toGrammarString());
        return context.toString() + TravelContext.LINE_DELIMITER + validator.evaluateWithReport(context);
    }

    /**
     * Activa el patrón Interpreter sobre un viaje previamente creado y registrado por su código de tarjeta.
     *
     * @param cardCode código de la tarjeta registrada
     * @return cadena cruda con delimitador con el contexto y el resultado de la interpretación
     */
    public String validateRegisteredTrip(String cardCode) {
        TravelContext context = findRegisteredTrip(cardCode);
        debugOut.showLine("[INTERPRETER-DEBUG] Patrón Interpreter activado: validateRegisteredTrip -> Tarjeta: "
                + context.getCardCode());
        return context.toString() + TravelContext.LINE_DELIMITER + validator.evaluateWithReport(context);
    }

    /**
     * Activa el patrón Interpreter evaluando la política activa sobre todos los viajes registrados.
     *
     * @return lista inmutable de cadenas crudas con delimitador para la GUI
     */
    public List<String> validateAllRegisteredTrips() {
        if (registeredTrips.isEmpty()) {
            throw new IllegalArgumentException("No hay contextos de viaje registrados para validar.");
        }
        debugOut.showLine("[INTERPRETER-DEBUG] Patrón Interpreter activado masivamente sobre "
                + registeredTrips.size() + " viajes registrados.");
        List<String> reports = new ArrayList<>(registeredTrips.size());
        for (TravelContext context : registeredTrips.values()) {
            reports.add(context.toString() + TravelContext.LINE_DELIMITER + validator.evaluateWithReport(context));
        }
        return Collections.unmodifiableList(reports);
    }

    /**
     * Activa el patrón Interpreter evaluando una regla booleana libre sobre los datos de un viaje
     * sin modificar la política activa del validador.
     *
     * @param ruleText    expresión booleana libre a interpretar
     * @param cardCode    código de la tarjeta
     * @param stationName nombre de la estación
     * @param fareZone    token de zona tarifaria
     * @param timeSlot    token de franja horaria
     * @param dayType     token de tipo de día
     * @return cadena cruda con delimitador con el contexto, el árbol AST evaluado y el dictamen final
     */
    public String interpretCustomRule(
            String ruleText,
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        IAccessExpression customExpression = parser.parse(ruleText);
        TravelContext context = new TravelContext(cardCode, stationName, fareZone, timeSlot, dayType);
        boolean authorized = customExpression.interpret(context);
        String decision = authorized ? StationValidator.DECISION_AUTHORIZED : StationValidator.DECISION_DENIED;

        debugOut.showLine("[INTERPRETER-DEBUG] Patrón Interpreter activado: interpretCustomRule -> AST: "
                + customExpression.toGrammarString() + " | Resultado: " + authorized);

        return context.toString()
                + TravelContext.LINE_DELIMITER + "Árbol AST Evaluado: " + customExpression.toGrammarString()
                + TravelContext.LINE_DELIMITER + "Dictamen Final: " + decision;
    }

    /**
     * Evalúa directamente si un viaje tiene acceso autorizado con la política activa.
     *
     * @param cardCode    código de la tarjeta
     * @param stationName nombre de la estación
     * @param fareZone    token de zona tarifaria
     * @param timeSlot    token de franja horaria
     * @param dayType     token de tipo de día
     * @return true si el paso es autorizado; false si es denegado
     */
    public boolean evaluateAccess(
            String cardCode,
            String stationName,
            String fareZone,
            String timeSlot,
            String dayType) {

        TravelContext context = new TravelContext(cardCode, stationName, fareZone, timeSlot, dayType);
        boolean authorized = validator.validateAccess(context);
        debugOut.showLine("[INTERPRETER-DEBUG] Método evaluateAccess ejecutado -> Tarjeta: "
                + context.getCardCode() + " | Autorizado: " + authorized);
        return authorized;
    }

    /**
     * Obtiene la cadena cruda con delimitador que describe la política tarifaria activa en el validador.
     *
     * @return cadena cruda de la política activa para la GUI
     */
    public String getActivePolicy() {
        debugOut.showLine("[INTERPRETER-DEBUG] Consulta getActivePolicy ejecutada.");
        return validator.toString();
    }

    /**
     * Obtiene la cadena cruda de estado (toString con delimitador) de un viaje registrado.
     *
     * @param cardCode código de la tarjeta
     * @return cadena cruda del contexto de viaje para la GUI
     */
    public String getTripContextState(String cardCode) {
        debugOut.showLine("[INTERPRETER-DEBUG] Consulta getTripContextState -> Tarjeta: " + cardCode);
        return findRegisteredTrip(cardCode).toString();
    }

    /**
     * Obtiene las cadenas crudas de todos los contextos de viaje registrados.
     *
     * @return lista inmutable de cadenas crudas con delimitador para la GUI
     */
    public List<String> getAllRegisteredTripsState() {
        debugOut.showLine("[INTERPRETER-DEBUG] Consulta getAllRegisteredTripsState ejecutada.");
        List<String> states = new ArrayList<>(registeredTrips.size());
        for (TravelContext context : registeredTrips.values()) {
            states.add(context.toString());
        }
        return Collections.unmodifiableList(states);
    }

    /**
     * Obtiene el carácter de corte de línea utilizado en las cadenas crudas de retorno.
     *
     * @return carácter delimitador de corte de línea
     */
    public String getLineDelimiter() {
        return TravelContext.LINE_DELIMITER;
    }

    /**
     * Verifica en O(1) si existen viajes registrados en la fachada.
     *
     * @return true si hay al menos un viaje registrado
     */
    public boolean hasRegisteredTrips() {
        return !registeredTrips.isEmpty();
    }

    private TravelContext findRegisteredTrip(String cardCode) {
        if (cardCode == null || cardCode.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de tarjeta a consultar no puede ser nulo ni vacío.");
        }
        String normalizedCode = cardCode.trim().toUpperCase(Locale.ROOT);
        TravelContext context = registeredTrips.get(normalizedCode);
        if (context == null) {
            throw new IllegalArgumentException("No existe un viaje registrado con la tarjeta: " + normalizedCode);
        }
        return context;
    }
}
