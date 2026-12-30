import Foundation
import SwiftData
import SwiftUI
import WidgetKit

@MainActor
@Observable
final class TimerViewModel {
    private static let snapshotKey = "focus.activeSession.v1"
    private let clock: () -> TimerInstant
    private var session: TimerSession
    var phase: TimerPhase { session.phase }
    var totalSeconds: Int { session.totalSeconds }
    var isRunning: Bool { session.running }
    private(set) var remainingSeconds: Int
    private(set) var completedFocusCount = 0

    var settings: TimerSettings
    private var tickTask: Task<Void, Never>?
    private var modelContext: ModelContext?
    private(set) var saveError: String?

    var progress: Double {
        guard totalSeconds > 0 else { return 0 }
        return 1 - (Double(remainingSeconds) / Double(totalSeconds))
    }

    var timeDisplay: String {
        let m = remainingSeconds / 60
        let s = remainingSeconds % 60
        return String(format: "%02d:%02d", m, s)
    }

    init(settings: TimerSettings = TimerSettings(), clock: @escaping () -> TimerInstant = TimerInstant.now) {
        self.clock = clock
        self.settings = settings
        let seconds = settings.seconds(for: .focus)
        session = TimerSession(phase: .focus, seconds: seconds)
        remainingSeconds = seconds
    }

    func attach(context: ModelContext) {
        let first = modelContext == nil
        modelContext = context
        refreshTodayCount()
        let now = clock()
        if first {
            let active = try? context.fetch(FetchDescriptor<ActiveTimer>()).first
            if let data = active?.data ?? UserDefaults.standard.data(forKey: Self.snapshotKey),
               let saved = try? JSONDecoder().decode(TimerSnapshot.self, from: data) {
                session = TimerSession(saved, at: now)
            } else {
                session = TimerSession(phase: .focus, seconds: settings.seconds(for: .focus),
                                       count: completedFocusCount)
            }
        }
        reconcile(at: now, recovering: true)
    }

    func setActive(_ active: Bool) {
        guard modelContext != nil else { return }
        let now = clock()
        if active {
            refreshTodayCount()
            reconcile(at: now, recovering: true)
        } else {
            tickTask?.cancel()
            save(at: now)
        }
    }

    func toggle() {
        let now = clock()
        if isRunning {
            guard session.secondsLeft(at: now) > 0 else {
                finish(at: now, recovering: true)
                return
            }
            session.pause(at: now)
        } else {
            session.start(at: now)
            if settings.hapticsEnabled { HapticsService.impact(.light) }
        }
        commit(at: now)
    }

    private func announceStart(at now: TimerInstant) {
        let seconds = session.secondsLeft(at: now)
        NotificationService.shared.scheduleSessionEnd(phase: phase, after: seconds)
        LiveActivityService.shared.start(phase: phase, totalSeconds: totalSeconds,
                                         endDate: Date().addingTimeInterval(Double(seconds)))
    }

    func reset() {
        let now = clock()
        if isRunning && session.secondsLeft(at: now) == 0 {
            finish(at: now, recovering: true)
            return
        }
        session.reset(seconds: settings.seconds(for: phase))
        commit(at: now)
    }

    func skip() {
        let now = clock()
        finish(at: now, recovering: isRunning && session.secondsLeft(at: now) == 0)
    }

    private func reconcile(at now: TimerInstant, recovering: Bool) {
        remainingSeconds = session.secondsLeft(at: now)
        if isRunning && remainingSeconds == 0 {
            finish(at: now, recovering: recovering)
        } else if recovering {
            commit(at: now)
        } else {
            publishWidget()
        }
    }

    private func save(at now: TimerInstant) {
        guard let modelContext else { return }
        do {
            let data = try JSONEncoder().encode(session.snapshot(at: now))
            if let active = try modelContext.fetch(FetchDescriptor<ActiveTimer>()).first {
                active.data = data
            } else {
                modelContext.insert(ActiveTimer(data))
            }
            try modelContext.save()
            UserDefaults.standard.removeObject(forKey: Self.snapshotKey)
            saveError = nil
        } catch {
            saveError = error.localizedDescription
        }
    }

    private func commit(at now: TimerInstant) {
        tickTask?.cancel()
        remainingSeconds = session.secondsLeft(at: now)
        save(at: now)
        refreshTodayCount()
        publishWidget()
        WidgetCenter.shared.reloadAllTimelines()
        guard isRunning else {
            NotificationService.shared.cancelPending()
            LiveActivityService.shared.end()
            return
        }
        announceStart(at: now)
        tickTask = Task { [weak self] in
            while !Task.isCancelled {
                guard let wait = self?.nextTickMillis() else { return }
                do { try await Task.sleep(nanoseconds: wait * 1_000_000) }
                catch { return }
                guard let self, !Task.isCancelled else { return }
                self.reconcile(at: self.clock(), recovering: false)
            }
        }
    }

    private func nextTickMillis() -> UInt64 {
        session.delayMillis(at: clock(), displayedSeconds: remainingSeconds)
    }

    private func finish(at now: TimerInstant, recovering: Bool) {
        let left = session.secondsLeft(at: now)
        let completed = isRunning && left == 0
        persistSession(completed: completed, actualSeconds: totalSeconds - left, at: now)
        if completed && !recovering && settings.hapticsEnabled { HapticsService.notify(.success) }
        let auto = phase == .focus ? settings.autoStartBreaks : settings.autoStartFocus
        session.advance(at: now, cadence: settings.sessionsUntilLongBreak,
                        duration: settings.seconds(for:), autoStart: auto, recovering: recovering)
        commit(at: now)
    }

    func reloadDurationsFromSettings() {
        guard session.idle else { return }
        session.reset(seconds: settings.seconds(for: phase))
        commit(at: clock())
    }

    private func persistSession(completed: Bool, actualSeconds: Int, at now: TimerInstant) {
        guard let modelContext else { return }
        let record = FocusSession(
            phase: phase,
            plannedSeconds: totalSeconds,
            actualSeconds: actualSeconds,
            completedAt: Date(timeIntervalSince1970: Double(session.completionMillis(at: now)) / 1000),
            wasCompleted: completed,
            note: ""
        )
        record.id = session.id
        modelContext.insert(record)

    }

    private func refreshTodayCount() {
        guard let modelContext else { return }
        let start = Calendar.current.startOfDay(for: .now)
        let focusRaw = TimerPhase.focus.rawValue
        var descriptor = FetchDescriptor<FocusSession>(
            predicate: #Predicate {
                $0.completedAt >= start && $0.phaseRaw == focusRaw && $0.wasCompleted == true
            }
        )
        descriptor.fetchLimit = 500
        completedFocusCount = (try? modelContext.fetch(descriptor).count) ?? completedFocusCount
    }

    private func publishWidget() {
        WidgetSnapshot(
            phase: phase,
            remainingSeconds: remainingSeconds,
            isRunning: isRunning,
            totalSeconds: totalSeconds,
            completedFocusToday: completedFocusCount,
            updatedAt: .now
        ).save()
    }
}
