package co.edu.udistrital.visitor;

import co.edu.udistrital.visitor.model.GasStationVisitor;
import co.edu.udistrital.visitor.model.MechanicWorkshopVisitor;
import co.edu.udistrital.visitor.model.ServiceCenterFleet;
import co.edu.udistrital.visitor.model.WheelRegistry;
import co.edu.udistrital.visitor.model.WheelSpec;

import java.util.List;

/**
 * Fábrica auxiliar de datos en memoria para aislar las pruebas unitarias del
 * sistema de archivos.
 */
final class TestFixtures {

    static final double EPSILON = 0.0001;
    static final int STANDARD_BUS_WHEELS = 6;
    static final int ARTICULATED_BUS_WHEELS = 10;
    static final int UBER_WHEELS = 4;
    static final int MOTORCYCLE_WHEELS = 2;
    static final int HIGH_DISPLACEMENT_CC = 250;

    static final double DIESEL_PRICE = 11000.0;
    static final double EURO_DIESEL_PRICE = 12800.0;
    static final double REGULAR_GASOLINE_PRICE = 15500.0;
    static final double EXTRA_GASOLINE_PRICE = 19500.0;

    static final double BUS_STD_FEE = 120000.0;
    static final double BUS_ART_FEE = 210000.0;
    static final double UBER_URBAN_FEE = 85000.0;
    static final double UBER_HYBRID_FEE = 135000.0;
    static final double MOTO_CHAIN_FEE = 45000.0;
    static final double MOTO_SPORT_FEE = 75000.0;

    private TestFixtures() {
    }

    static WheelRegistry defaultCatalog() {
        return new WheelRegistry(List.of(
                new WheelSpec(
                        "Bus",
                        "Rueda Radial de Carga (Rin 22.5)",
                        1400000.0),
                new WheelSpec(
                        "Bus",
                        "Rueda Artillera Reforzada (Rin 22.5)",
                        1650000.0),
                new WheelSpec(
                        "Uber",
                        "Rueda Urbana Automovil (Rin 15)",
                        350000.0),
                new WheelSpec(
                        "Uber",
                        "Rueda Todo Clima Baja Friccion (Rin 16)",
                        420000.0),
                new WheelSpec(
                        "Motorcycle",
                        "Rueda Pistera de Motocicleta (Rin 17)",
                        220000.0),
                new WheelSpec(
                        "Motorcycle",
                        "Rueda Touring Tubeless (Rin 18)",
                        260000.0)
        ));
    }

    static ServiceCenterFleet defaultFleet(WheelRegistry catalog) {
        return new ServiceCenterFleet(
                catalog,
                EPSILON,
                STANDARD_BUS_WHEELS,
                ARTICULATED_BUS_WHEELS,
                UBER_WHEELS,
                MOTORCYCLE_WHEELS
        );
    }

    static GasStationVisitor defaultGasStation() {
        return new GasStationVisitor(
                DIESEL_PRICE,
                EURO_DIESEL_PRICE,
                REGULAR_GASOLINE_PRICE,
                EXTRA_GASOLINE_PRICE,
                HIGH_DISPLACEMENT_CC
        );
    }

    static MechanicWorkshopVisitor defaultWorkshop() {
        return new MechanicWorkshopVisitor(
                BUS_STD_FEE,
                BUS_ART_FEE,
                UBER_URBAN_FEE,
                UBER_HYBRID_FEE,
                MOTO_CHAIN_FEE,
                MOTO_SPORT_FEE,
                HIGH_DISPLACEMENT_CC
        );
    }
}
