import XCTest

/// Launches Pulse Weather and verifies the primary navigation and search affordance.
final class PulseWeatherSmokeTests: XCTestCase {
    func testLaunchShowsWeatherSearch() {
        let app = XCUIApplication()
        app.launchArguments += ["-UITestOffline", "-AppleLanguages", "(en)", "-AppleLocale", "en_US"]
        app.launch()

        XCTAssertTrue(app.navigationBars["Pulse Weather"].waitForExistence(timeout: 20))
        XCTAssertTrue(app.searchFields["Search city"].waitForExistence(timeout: 5))
    }
}
