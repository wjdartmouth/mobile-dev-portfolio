import ActivityKit
import WidgetKit
import SwiftUI

struct FocusLiveActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: FocusActivityAttributes.self) { context in
            HStack {
                Label(context.state.phase.displayName, systemImage: context.state.phase.systemImage)
                Spacer()
                if context.state.isRunning {
                    Text(timerInterval: context.state.endDate.addingTimeInterval(-Double(context.state.totalSeconds))...context.state.endDate, countsDown: true)
                        .monospacedDigit()
                        .font(.title2.weight(.semibold))
                } else {
                    Text("Paused")
                        .foregroundStyle(.secondary)
                }
            }
            .padding()
            .activityBackgroundTint(Color.accentColor.opacity(0.2))
        } dynamicIsland: { context in
            DynamicIsland {
                DynamicIslandExpandedRegion(.leading) {
                    Label(context.state.phase.displayName, systemImage: context.state.phase.systemImage)
                }
                DynamicIslandExpandedRegion(.trailing) {
                    Text(timerInterval: context.state.endDate.addingTimeInterval(-Double(context.state.totalSeconds))...context.state.endDate, countsDown: true)
                        .monospacedDigit()
                }
                DynamicIslandExpandedRegion(.bottom) {
                    Text(context.attributes.sessionLabel)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            } compactLeading: {
                Image(systemName: context.state.phase.systemImage)
            } compactTrailing: {
                Text(timerInterval: context.state.endDate.addingTimeInterval(-Double(context.state.totalSeconds))...context.state.endDate, countsDown: true)
                    .monospacedDigit()
                    .frame(minWidth: 48)
            } minimal: {
                Image(systemName: "timer")
            }
        }
    }
}
