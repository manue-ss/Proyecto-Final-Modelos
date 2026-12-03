```mermaid
classDiagram
    direction TB

    class Main {
        +main(args: String[]) void$
    }

    class ConfigLoader {
        -DEFAULT_RESOURCE_PATH: String$
        +loadDefault() FareConfig$
        +loadFromResource(resourcePath: String) FareConfig$
        -parseDoubleProperty(properties: Properties, key: String) double$
    }

    class Client {
        -fareConfig: FareConfig
        -output: ITripOutput
        -activeAddons: Set~TripAddon~
        -currentRouteName: String
        -currentBaseFare: double
        -currentSummary: TripSummary
        +startDefaultTrip(routeName: String) void
        +startTrip(routeName: String, baseFare: double) void
        +toggleTransfer() void
        +toggleLuggage() void
        +toggleNightService() void
        +clearAddons() void
        +showCurrentBreakdown() void
        +showTariffRates() void
        -toggleAddon(addon: TripAddon) void
        -applyAddons(nextAddons: Set~TripAddon~) void
        -ensureTripInitialized() boolean
        -buildDecoratedTrip(addons: Set~TripAddon~) UrbanTrip
        -buildSummary(trip: UrbanTrip, addons: Set~TripAddon~) TripSummary
    }

    class UrbanTrip {
        <<Interface>>
        +getCost() double
        +getDescription() String
    }

    class TripDecorator {
        <<abstract>>
        #wrappedTrip: UrbanTrip
        #validateSurcharge(surcharge: double, label: String) double$
        +getCost() double
        +getDescription() String
    }

    class ITripOutput {
        <<Interface>>
        +showFareRates(rates: FareRates) void
        +showTripSummary(summary: TripSummary) void
        +showError(errorMessage: String) void
    }

    class IIn {
        <<Interface>>
        <<co.edu.udistrital.io.view>>
    }

    class IOut {
        <<Interface>>
        <<co.edu.udistrital.io.view>>
    }

    class TripConsoleMenu {
        -client: Client
        -in: IIn
        -out: IOut
        -options: Map~Integer, MenuOption~
        -running: boolean
        +start() void
        -dispatchOption(option: int) void
        -createOptions() Map~Integer, MenuOption~
        -staticOption(label: String, action: Runnable) MenuOption
        -toggleOption(addonLabel: String, action: Runnable) MenuOption
        -printMenu() void
        -toggleLabel(current: Optional~TripSummary~, label: String) String
        -handleStartDefaultTrip() void
        -handleStartCustomTrip() void
        -handleExit() void
        -readIntOption(prompt: String) int
        -readDoubleValue(prompt: String) double
    }

    class TripConsoleView {
        -out: IOut
        +showFareRates(rates: FareRates) void
        +showTripSummary(summary: TripSummary) void
        +showError(errorMessage: String) void
    }

    class MenuOption {
        <<record>>
        -label: Function~Optional, String~
        -action: Runnable
    }

    class FareConfig {
        <<record>>
        -defaultBaseFare: double
        -transferSurcharge: double
        -luggageSurcharge: double
        -nightServiceSurcharge: double
        -validateAmount(amount: double, field: String) void$
    }

    class FareRates {
        <<record>>
        -defaultBaseFare: double
        -surcharges: List~AddonRate~
        -validateAmount(amount: double, field: String) void$
    }

    class AddonRate {
        <<record>>
        -label: String
        -amount: double
    }

    class TripSummary {
        <<record>>
        -routeName: String
        -baseFare: double
        -activeAddonNames: List~String~
        -description: String
        -totalCost: double
        +hasAddon(addonName: String) boolean
        -validateAmount(amount: double, field: String) void$
    }

    class TripAddon {
        <<enumeration>>
        TRANSFER
        LUGGAGE
        NIGHT_SERVICE
        -displayName: String
    }

    class BasicTrip {
        -routeName: String
        -baseFare: double
        +getCost() double
        +getDescription() String
    }

    class TransferDecorator {
        -surcharge: double
        +getCost() double
        +getDescription() String
    }

    class LuggageDecorator {
        -surcharge: double
        +getCost() double
        +getDescription() String
    }

    class NightServiceDecorator {
        -surcharge: double
        +getCost() double
        +getDescription() String
    }

    Main ..> ConfigLoader
    Main ..> Client
    Main ..> TripConsoleMenu
    Main ..> TripConsoleView
    ConfigLoader ..> FareConfig

    Client --> FareConfig
    Client --> ITripOutput
    Client "1" o-- "*" TripAddon
    Client "1" *-- "0..1" TripSummary
    Client ..> UrbanTrip
    Client ..> BasicTrip
    Client ..> TransferDecorator
    Client ..> LuggageDecorator
    Client ..> NightServiceDecorator
    Client ..> FareRates

    ITripOutput <|.. TripConsoleView
    TripConsoleMenu --> Client
    TripConsoleMenu --> IIn
    TripConsoleMenu --> IOut
    TripConsoleMenu "1" *-- "*" MenuOption
    TripConsoleView --> IOut
    FareRates "1" *-- "*" AddonRate

    UrbanTrip <|.. BasicTrip
    UrbanTrip <|.. TripDecorator
    TripDecorator o-- UrbanTrip
    TripDecorator <|-- TransferDecorator
    TripDecorator <|-- LuggageDecorator
    TripDecorator <|-- NightServiceDecorator
    TransferDecorator ..> TripAddon
    LuggageDecorator ..> TripAddon
    NightServiceDecorator ..> TripAddon
```
