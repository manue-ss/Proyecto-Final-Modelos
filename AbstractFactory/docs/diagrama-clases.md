# Diagrama de Clases — Abstract Factory

```mermaid
%%{init: {'theme': 'default', 'themeVariables': {'background': 'transparent'}}}%%
classDiagram
direction TB

class AppLauncher {
    +main(args: String[]) void$
}

class StationSelectorApp {
    +start(primaryStage: Stage) void
    +main(args: String[]) void$
}

class Client {
    -tourniquet: ITourniquet
    -display: IDisplay
    -topUpMachine: ITopUpMachine
    +topUpCredential(credential: String, amount: double) boolean
    +processPassengerEntry(credential: String) boolean
    +consultBalance(credential: String) double
}

class MechanismFactory {
    <<Interface>>
    +createTourniquet() ITourniquet
    +createDisplay() IDisplay
    +createTopUpMachine() ITopUpMachine
}

class ITourniquet {
    <<Interface>>
    +validateAccess(credential: String) boolean
    +unlock() void
    +lock() void
    +showStatus(message: String) void
    +isUnlocked() boolean
    +getLastStatus() String
}

class IDisplay {
    <<Interface>>
    +showMessage(message: String) void
    +showValidationResult(granted: boolean, detail: String) void
    +getLastDisplayedMessage() String
}

class ITopUpMachine {
    <<Interface>>
    +topUp(credential: String, amount: double) boolean
    +checkBalance(credential: String) double
    +printReceipt() void
    +getLastReceipt() String
}

class AbstractTourniquet {
    <<abstract>>
    -repository: TransitAccountRepository
    -fare: double
    -unlocked: boolean
    -lastStatus: String
    +validateAccess(credential: String) boolean
    +unlock() void
    +lock() void
    +showStatus(message: String) void
    +isUnlocked() boolean
    +getLastStatus() String
}

class AbstractDisplay {
    <<abstract>>
    -grantedLabel: String
    -deniedLabel: String
    -lastDisplayedMessage: String
    +showMessage(message: String) void
    +showValidationResult(granted: boolean, detail: String) void
    +getLastDisplayedMessage() String
}

class AbstractTopUpMachine {
    <<abstract>>
    -repository: TransitAccountRepository
    -receiptTag: String
    -lastReceipt: String
    +topUp(credential: String, amount: double) boolean
    +checkBalance(credential: String) double
    +printReceipt() void
    +getLastReceipt() String
}

class StationConfig {
    -globalFare: double
    -nfcFare: double
    -qrFare: double
    +loadDefault() StationConfig$
    +loadFromExternalFile(externalFilePath: Path) StationConfig$
}

class TransitAccountRepository {
    -accounts: Map~String, TransitAccount~
    +findOrCreate(credentialId: String) TransitAccount
    +find(credentialId: String) TransitAccount
}

class TransitAccount {
    +MAX_CREDENTIAL_LENGTH: int$
    -credentialId: String
    -balance: double
    +validateCredential(credentialId: String) void$
    +credit(amount: double) void
    +deductFare(fare: double) boolean
    +getMaskedCredentialId() String
}

class NfcStationFactory {
    -repository: TransitAccountRepository
    -config: StationConfig
    +createTourniquet() ITourniquet
    +createDisplay() IDisplay
    +createTopUpMachine() ITopUpMachine
}

class QrStationFactory {
    -repository: TransitAccountRepository
    -config: StationConfig
    +createTourniquet() ITourniquet
    +createDisplay() IDisplay
    +createTopUpMachine() ITopUpMachine
}

class NfcTourniquet
class NfcDisplay
class NfcTopUpMachine
class QrTourniquet
class QrDisplay
class QrTopUpMachine

AppLauncher ..> StationSelectorApp
StationSelectorApp ..> Client
StationSelectorApp ..> MechanismFactory
Client ..> MechanismFactory
Client --> ITourniquet
Client --> IDisplay
Client --> ITopUpMachine

MechanismFactory <|.. NfcStationFactory
MechanismFactory <|.. QrStationFactory
NfcStationFactory --> TransitAccountRepository
NfcStationFactory --> StationConfig
QrStationFactory --> TransitAccountRepository
QrStationFactory --> StationConfig

ITourniquet <|.. AbstractTourniquet
IDisplay <|.. AbstractDisplay
ITopUpMachine <|.. AbstractTopUpMachine

AbstractTourniquet --> TransitAccountRepository
AbstractTopUpMachine --> TransitAccountRepository
TransitAccountRepository "1" --> "*" TransitAccount

AbstractTourniquet <|-- NfcTourniquet
AbstractTourniquet <|-- QrTourniquet
AbstractDisplay <|-- NfcDisplay
AbstractDisplay <|-- QrDisplay
AbstractTopUpMachine <|-- NfcTopUpMachine
AbstractTopUpMachine <|-- QrTopUpMachine

NfcStationFactory ..> NfcTourniquet
NfcStationFactory ..> NfcDisplay
NfcStationFactory ..> NfcTopUpMachine
QrStationFactory ..> QrTourniquet
QrStationFactory ..> QrDisplay
QrStationFactory ..> QrTopUpMachine
```
