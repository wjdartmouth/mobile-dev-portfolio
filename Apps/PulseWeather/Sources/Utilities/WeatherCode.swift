import Foundation
import SwiftUI

enum WeatherCode {
    static func symbol(for code: Int, isDay: Bool = true) -> String {
        switch code {
        case 0: return isDay ? "sun.max.fill" : "moon.stars.fill"
        case 1, 2: return isDay ? "cloud.sun.fill" : "cloud.moon.fill"
        case 3: return "cloud.fill"
        case 45, 48: return "cloud.fog.fill"
        case 51, 53, 55, 56, 57: return "cloud.drizzle.fill"
        case 61, 63, 65, 66, 67: return "cloud.rain.fill"
        case 71, 73, 75, 77: return "cloud.snow.fill"
        case 80, 81, 82: return "cloud.heavyrain.fill"
        case 85, 86: return "cloud.snow.fill"
        case 95, 96, 99: return "cloud.bolt.rain.fill"
        default: return "cloud.fill"
        }
    }

    /// English keys match the XCTest fixtures. `Localizable.xcstrings` supplies `ja`.
    /// The logic-test bundle does not embed the catalog, so a missing lookup returns the key.
    static func description(for code: Int) -> String {
        switch code {
        case 0: return String(localized: "Clear")
        case 1: return String(localized: "Mainly clear")
        case 2: return String(localized: "Partly cloudy")
        case 3: return String(localized: "Overcast")
        case 45, 48: return String(localized: "Fog")
        case 51, 53, 55: return String(localized: "Drizzle")
        case 56, 57: return String(localized: "Freezing drizzle")
        case 61, 63, 65: return String(localized: "Rain")
        case 66, 67: return String(localized: "Freezing rain")
        case 71, 73, 75: return String(localized: "Snow")
        case 77: return String(localized: "Snow grains")
        case 80, 81, 82: return String(localized: "Rain showers")
        case 85, 86: return String(localized: "Snow showers")
        case 95: return String(localized: "Thunderstorm")
        case 96, 99: return String(localized: "Thunderstorm with hail")
        default: return String(localized: "Unknown")
        }
    }

    static func tint(for code: Int) -> Color {
        switch code {
        case 0, 1: return .orange
        case 2, 3: return .gray
        case 45, 48: return .secondary
        case 51...67, 80...82: return .blue
        case 71...77, 85, 86: return .cyan
        case 95...99: return .purple
        default: return .accentColor
        }
    }
}
