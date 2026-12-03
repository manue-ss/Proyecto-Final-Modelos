```mermaid
classDiagram
direction TB

class Main {
    +main(args: String[]) void$
}

class ClockConfigLoader {
    -DEFAULT_RESOURCE_PATH: String$
    -KEY_INITIAL_TIME: String$
    -KEY_OPEN_TIME: String$
    -KEY_CLOSE_TIME: String$
    -KEY_TICK_INTERVAL_MS: String$
    -KEY_TICK_MINUTES: String$
    -resourcePath: String
    +load() ClockConfig
    -parseTime(properties: Properties, key: String) LocalTime$
    -parsePositiveLong(properties: Properties, key: String) long$
    -requireProperty(properties: Properties, key: String) String$
}

class Client {
    -clock: IOperationalClock
    -view: IClockView
    +showClockStatus(consumerName: String) void
    +advanceMinutes(consumerName: String, minutes: int) void
    +openShift(consumerName: String) void
    +closeShift(consumerName: String) void
    +registerEvent(consumerName: String, description: String) void
    +showEventHistory() void
    -validateConsumer(consumerName: String) String$
}

class IOperationalClock {
    <<Interface>>
    +configure(config: ClockConfig) void
    +startAutoAdvance() void
    +stopAutoAdvance() void
    +isAutoAdvanceRunning() boolean
    +getOfficialTime() LocalTime
    +isShiftOpen() boolean
    +getShiftState() ShiftState
    +getEvents() List~DispatchEvent~
    +getSnapshot() ClockSnapshot
    +advanceMinutes(minutes: int, subsystem: String) void
    +openShift(subsystem: String) void
    +closeShift(subsystem: String) void
    +recordEvent(subsystem: String, description: String) void
}

class IClockView {
    <<Interface>>
    +showStatus(snapshot: ClockSnapshot, activeConsumer: String) void
    +showMinutesAdvanced(consumerName: String, minutes: int, snapshot: ClockSnapshot) void
    +showShiftOpened(consumerName: String, snapshot: ClockSnapshot) void
    +showShiftClosed(consumerName: String, snapshot: ClockSnapshot) void
    +showEventRecorded(consumerName: String, description: String, snapshot: ClockSnapshot) void
    +showEventHistory(snapshot: ClockSnapshot) void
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

class ConsoleClockView {
    -TIME_FORMAT: DateTimeFormatter$
    -out: IOut
    +showStatus(snapshot: ClockSnapshot, activeConsumer: String) void
    +showMinutesAdvanced(consumerName: String, minutes: int, snapshot: ClockSnapshot) void
    +showShiftOpened(consumerName: String, snapshot: ClockSnapshot) void
    +showShiftClosed(consumerName: String, snapshot: ClockSnapshot) void
    +showEventRecorded(consumerName: String, description: String, snapshot: ClockSnapshot) void
    +showEventHistory(snapshot: ClockSnapshot) void
    +showError(errorMessage: String) void
    -showOperationResult(actionSummary: String, consumerName: String, snapshot: ClockSnapshot) void
    -formatShiftState(state: ShiftState) String$
}

class ConsoleMenu {
    ~CONSUMER_YARD: String$
    ~CONSUMER_BOARD: String$
    -in: IIn
    -out: IOut
    -client: Client
    -activeConsumer: String
    +start() void
    -printMenu() void
    -toggleActiveConsumer() void
    -handleAdvanceMinutes() void
    -handleRegisterEvent() void
    -readIntOption() int
}

class ClockConfig {
    -initialTime: LocalTime
    -openTime: LocalTime
    -closeTime: LocalTime
    -tickIntervalMillis: long
    -minutesPerTick: int
}

class ClockSnapshot {
    -officialTime: LocalTime
    -shiftState: ShiftState
    -events: List~DispatchEvent~
}

class DispatchEvent {
    -timestamp: LocalTime
    -subsystem: String
    -description: String
}

class ShiftState {
    <<enumeration>>
    OPEN
    CLOSED
}

class OperationalClock {
    -AUTO_SUBSYSTEM: String$
    -SHUTDOWN_TIMEOUT_SECONDS: long$
    -schedulerLock: Object
    -events: List~DispatchEvent~
    -config: ClockConfig
    -officialTime: LocalTime
    -shiftState: ShiftState
    -scheduler: ScheduledExecutorService
    -instance: OperationalClock$
    +getInstance() OperationalClock$
    +configure(config: ClockConfig) void
    +startAutoAdvance() void
    +stopAutoAdvance() void
    +advanceMinutes(minutes: int, subsystem: String) void
    +openShift(subsystem: String) void
    +closeShift(subsystem: String) void
    +recordEvent(subsystem: String, description: String) void
    ~advanceAutomaticTick() void
    -evaluateAutomaticShiftTransition() void
    -isWithinOpenWindow(time: LocalTime, openTime: LocalTime, closeTime: LocalTime) boolean$
    -validateText(value: String, errorMessage: String) String$
}

class DispatchConsumer {
    -subsystemName: String
    -clock: IOperationalClock
    +consultOfficialTime() LocalTime
    +advanceMinutes(minutes: int) void
    +openShift() void
    +closeShift() void
    +logEvent(description: String) void
}

Main ..> ClockConfigLoader
Main ..> OperationalClock
Main ..> Client
Main ..> ConsoleMenu
ClockConfigLoader ..> ClockConfig
ConsoleMenu --> Client
ConsoleMenu --> IIn
ConsoleMenu --> IOut
Client --> IOperationalClock
Client --> IClockView
IClockView <|.. ConsoleClockView
ConsoleClockView --> IOut
ConsoleClockView ..> ClockSnapshot
IOperationalClock <|.. OperationalClock
OperationalClock --> OperationalClock
OperationalClock --> ClockConfig
OperationalClock --> ShiftState
OperationalClock "1" --> "*" DispatchEvent
OperationalClock ..> ClockSnapshot
DispatchConsumer --> IOperationalClock
ClockSnapshot --> ShiftState
ClockSnapshot "1" --> "*" DispatchEvent
```
