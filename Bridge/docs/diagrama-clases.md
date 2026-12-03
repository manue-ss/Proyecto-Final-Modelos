```mermaid
classDiagram
    direction TB

    class Main {
        +main(args: String[]) void$
    }

    class Client {
        -output: IAlertOutput
        -channels: List~IBroadcastChannel~
        -activeAlert: TravelerAlert
        +getAvailableChannelNames() List~String~
        +hasActiveAlert() boolean
        +dispatchDelayAlert(channelIndex: int, routeCode: String, message: String, delayMinutes: int) void
        +dispatchDetourAlert(channelIndex: int, routeCode: String, message: String, alternateCorridor: String) void
        +dispatchArrivalAlert(channelIndex: int, routeCode: String, message: String, etaMinutes: int, platform: String) void
        +switchChannelAndRedispatch(channelIndex: int) void
        -resolveChannel(channelIndex: int) IBroadcastChannel
        -dispatchAndStore(alert: TravelerAlert) void
        -execute(action: Runnable) void
    }

    class TravelerAlert {
        <<abstract>>
        #channel: IBroadcastChannel
        #routeCode: String
        #message: String
        +send() AlertDispatchResult
        #getAlertType() String*
        #buildDetailMessage() String*
        #requireNonBlank(value: String, errorMessage: String) String$
        -validateChannel(channel: IBroadcastChannel) void$
    }

    class IBroadcastChannel {
        <<Interface>>
        +getChannelName() String
        +transmit(alertType: String, routeCode: String, detailMessage: String) String
    }

    class AbstractBroadcastChannel {
        <<abstract>>
        +getChannelName() String
        +transmit(alertType: String, routeCode: String, detailMessage: String) String
        #formatTransmission(alertType: String, routeCode: String, detailMessage: String) String*
        -requireNotEmpty(value: String, errorMessage: String) void$
    }

    class IAlertOutput {
        <<Interface>>
        +displayDispatchResult(alertType: String, channelName: String, routeCode: String, formattedOutput: String) void
        +displayError(errorMessage: String) void
    }

    class IIn {
        <<Interface>>
        <<co.edu.udistrital.io.view>>
    }

    class IOut {
        <<Interface>>
        <<co.edu.udistrital.io.view>>
    }

    class BridgeConsoleView {
        -OPTION_DELAY: int$
        -OPTION_DETOUR: int$
        -OPTION_ARRIVAL: int$
        -OPTION_SWITCH_CHANNEL: int$
        -OPTION_EXIT: int$
        -client: Client
        -in: IIn
        -out: IOut
        +start() void
        -printMenu() void
        -handleDelayAlert() void
        -handleDetourAlert() void
        -handleArrivalAlert() void
        -handleSwitchChannel() void
        -selectChannelIndex() Integer
        -readText(prompt: String) String
        -readInt(prompt: String) Integer
    }

    class AlertConsolePresenter {
        -out: IOut
        +displayDispatchResult(alertType: String, channelName: String, routeCode: String, formattedOutput: String) void
        +displayError(errorMessage: String) void
    }

    class AlertDispatchResult {
        <<record>>
        -alertType: String
        -channelName: String
        -routeCode: String
        -formattedOutput: String
    }

    class DelayAlert {
        -delayMinutes: int
        #getAlertType() String
        #buildDetailMessage() String
    }

    class DetourAlert {
        -alternateCorridor: String
        #getAlertType() String
        #buildDetailMessage() String
    }

    class ArrivalAlert {
        -etaMinutes: int
        -platform: String
        #getAlertType() String
        #buildDetailMessage() String
    }

    class Audio {
        #formatTransmission(alertType: String, routeCode: String, detailMessage: String) String
    }

    class LedDisplay {
        #formatTransmission(alertType: String, routeCode: String, detailMessage: String) String
    }

    class MobilePush {
        #formatTransmission(alertType: String, routeCode: String, detailMessage: String) String
    }

    Main ..> Client
    Main ..> BridgeConsoleView
    Main ..> AlertConsolePresenter

    BridgeConsoleView "1" o-- "1" Client
    BridgeConsoleView "1" o-- "1" IIn
    BridgeConsoleView "1" o-- "1" IOut

    Client "1" o-- "1" IAlertOutput
    Client "1" o-- "*" IBroadcastChannel
    Client "1" *-- "0..1" TravelerAlert
    Client ..> AlertDispatchResult
    Client ..> DelayAlert
    Client ..> DetourAlert
    Client ..> ArrivalAlert

    IAlertOutput <|.. AlertConsolePresenter
    AlertConsolePresenter "1" o-- "1" IOut

    TravelerAlert "1" o-- "1" IBroadcastChannel
    TravelerAlert ..> AlertDispatchResult
    TravelerAlert <|-- DelayAlert
    TravelerAlert <|-- DetourAlert
    TravelerAlert <|-- ArrivalAlert

    IBroadcastChannel <|.. AbstractBroadcastChannel
    AbstractBroadcastChannel <|-- Audio
    AbstractBroadcastChannel <|-- LedDisplay
    AbstractBroadcastChannel <|-- MobilePush
```
