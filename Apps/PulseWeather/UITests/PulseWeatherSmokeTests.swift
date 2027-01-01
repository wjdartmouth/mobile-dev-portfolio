import XCTest

/// Launches Pulse Weather and verifies the primary navigation and search affordance.
final class PulseWeatherSmokeTests: XCTestCase {
    func testLaunchShowsWeatherSearch() {
        let app = XCUIApplication()
        app.launchArguments += ["-UITestOffline", "-AppleLanguages", "(en)", "-AppleLocale", "en_US"]
        app.launch()

        XCTAssertTrue(app.navigationBars["Pulse Weather"].waitForExistence(timeout: 20))
        XCTAssertTrue(app.searchFields["Search city"].waitForExistence(timeout: 5))
        let retry = app.buttons["Try again"]
        XCTAssertTrue(retry.waitForExistence(timeout: 5))
        retry.tap()
        XCTAssertTrue(app.staticTexts["Check your internet connection and try again."].waitForExistence(timeout: 5))
    }

    func testAccessibility() throws {
        try checkAccessibility(arguments: ["-UITestOffline"], primary: ["Try again", "再試行"])
    }
}
