import SwiftUI
import SwiftData

@main
struct FocusTimerApp: App {
    private let container: ModelContainer

    init() {
        let schema = Schema([FocusSession.self, ActiveTimer.self])
        let config = ModelConfiguration(schema: schema, isStoredInMemoryOnly: false)
        do {
            container = try ModelContainer(for: schema, configurations: [config])
        } catch {
            fatalError("Failed to create ModelContainer: \(error)")
        }

        // Screenshot captures pass this so the system alert does not cover the timer.
        if !ProcessInfo.processInfo.arguments.contains("-SkipNotificationPrompt") {
            Task { @MainActor in
                _ = await NotificationService.shared.requestAuthorization()
            }
        }
    }

    var body: some Scene {
        WindowGroup {
            RootTabView()
                .modelContainer(container)
        }
    }
}
