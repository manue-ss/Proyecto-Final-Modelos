```mermaid
classDiagram
direction TB

class Main {
    +main(args: String[]) void$
    -runInteractiveMenu(view: BuilderConsoleView, client: Client) void$
    -buildRoute(view: BuilderConsoleView, client: Client) void$
}

class Client {
    -director: RouteDirector
    -out: IOut
    -builders: Map~String, RouteBuilder~
    -builtRoutes: List~ExpressRoute~
    +getAvailableProfiles() List~String~
    +getAvailableTransferPolicies() List~TransferPolicy~
    +buildExpressRoute(profileName: String, request: DispatchRequest) Optional~ExpressRoute~
    +getBuiltRoutes() List~ExpressRoute~
}

class RouteDirector {
    +constructRoute(builder: RouteBuilder, request: DispatchRequest) ExpressRoute
}

class RouteBuilder {
    <<Interface>>
    +reset() RouteBuilder
    +setOrigin(origin: String) RouteBuilder
    +addStop(stop: String) RouteBuilder
    +setDestination(destination: String) RouteBuilder
    +setSchedule(departureTime: LocalTime, frequencyMinutes: int) RouteBuilder
    +setTransferPolicy(transferPolicy: TransferPolicy) RouteBuilder
    +build() ExpressRoute
    +getProfileName() String
}

class AbstractRouteBuilder {
    #origin: String
    #stops: List~String~
    #destination: String
    #departureTime: LocalTime
    #frequencyMinutes: int
    #transferPolicy: TransferPolicy
    +reset() RouteBuilder
    +setOrigin(origin: String) RouteBuilder
    +setDestination(destination: String) RouteBuilder
    +setSchedule(departureTime: LocalTime, frequencyMinutes: int) RouteBuilder
    +setTransferPolicy(transferPolicy: TransferPolicy) RouteBuilder
    +build() ExpressRoute
    #defaultTransferPolicy() TransferPolicy*
}

class BuilderConsoleView {
    +OPTION_BUILD: String$
    +OPTION_HISTORY: String$
    +OPTION_EXIT: String$
    -in: IIn
    -out: IOut
    -formatter: RouteFormatter
    +readMainMenuOption() String
    +captureRouteSelection(profiles: List~String~, policies: List~TransferPolicy~) Optional~RouteSelection~
    +showItinerary(route: ExpressRoute) void
    +showRouteHistory(routes: List~ExpressRoute~) void
    +showExitMessage() void
    +showInvalidOption() void
    -promptProfile(profiles: List~String~) String
    -promptStops() List~String~
    -promptDepartureTime() LocalTime
    -promptFrequency() Integer
    -promptTransferPolicy(policies: List~TransferPolicy~) TransferPolicy
    -readPositiveIndex(size: int) int
}

class RouteFormatter {
    -TIME_FORMATTER: DateTimeFormatter$
    -out: IOut
    +showMainMenu() void
    +showItinerary(route: ExpressRoute) void
    +showRouteHistory(routes: List~ExpressRoute~) void
    +showExitMessage() void
    +showInvalidOption() void
}

class DispatchRequest {
    -origin: String
    -stops: List~String~
    -destination: String
    -departureTime: LocalTime
    -frequencyMinutes: int
    -transferPolicy: TransferPolicy
}

class ExpressRoute {
    -serviceProfile: String
    -origin: String
    -stops: List~String~
    -destination: String
    -departureTime: LocalTime
    -frequencyMinutes: int
    -transferPolicy: TransferPolicy
    -requireNonBlank(value: String, message: String) String$
    -sanitizeStops(rawStops: List~String~) List~String~$
    +isDirect() boolean
    +equals(o: Object) boolean
    +hashCode() int
}

class TransferPolicy {
    <<enumeration>>
    MULTIPLE_TRANSFERS
    TERMINAL_ONLY
    DIRECT_NO_TRANSFER
    -description: String
}

class DaytimeExpressBuilder {
    +PROFILE_NAME: String$
    +addStop(stop: String) RouteBuilder
    #defaultTransferPolicy() TransferPolicy
    +getProfileName() String
}

class NightTrunkBuilder {
    +PROFILE_NAME: String$
    +MINIMUM_NIGHT_FREQUENCY_MINUTES: int$
    +addStop(stop: String) RouteBuilder
    +setSchedule(departureTime: LocalTime, frequencyMinutes: int) RouteBuilder
    +setTransferPolicy(transferPolicy: TransferPolicy) RouteBuilder
    #defaultTransferPolicy() TransferPolicy
    +getProfileName() String
}

Main ..> Client
Main ..> BuilderConsoleView
Main ..> RouteDirector
Main ..> DaytimeExpressBuilder
Main ..> NightTrunkBuilder
BuilderConsoleView --> RouteFormatter
BuilderConsoleView ..> DispatchRequest
BuilderConsoleView ..> ExpressRoute
BuilderConsoleView ..> TransferPolicy
RouteFormatter ..> ExpressRoute
Client --> RouteDirector
Client "1" --> "*" RouteBuilder
Client "1" --> "*" ExpressRoute
Client ..> DispatchRequest
Client ..> TransferPolicy
RouteDirector ..> RouteBuilder
RouteDirector ..> DispatchRequest
RouteDirector ..> ExpressRoute
RouteBuilder <|.. AbstractRouteBuilder
RouteBuilder ..> ExpressRoute
RouteBuilder ..> TransferPolicy
AbstractRouteBuilder --> TransferPolicy
AbstractRouteBuilder ..> ExpressRoute
AbstractRouteBuilder <|-- DaytimeExpressBuilder
AbstractRouteBuilder <|-- NightTrunkBuilder
DispatchRequest --> TransferPolicy
ExpressRoute --> TransferPolicy
```
