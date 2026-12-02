import Foundation

enum Formatters {
    static func shortDate() -> DateFormatter { styled(date: .medium, time: .none) }

    static func time() -> DateFormatter { styled(date: .none, time: .short) }

    private static func styled(date: DateFormatter.Style, time: DateFormatter.Style) -> DateFormatter {
        let f = DateFormatter()
        f.locale = .autoupdatingCurrent
        f.calendar = .autoupdatingCurrent
        f.dateStyle = date
        f.timeStyle = time
        return f
    }

    static func duration(seconds: Int) -> String {
        TimerMath.duration(seconds: seconds)
    }
}
