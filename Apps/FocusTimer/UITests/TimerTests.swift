import XCTest

final class TimerTests: XCTestCase {
    func testPausedCountdownSurvivesRelaunch() {
        let app = XCUIApplication()
        app.launchArguments = ["-SkipNotificationPrompt", "-AppleLanguages", "(en)", "-AppleLocale", "en_US"]
        app.launch()
        let reset = app.buttons["Reset timer"]
        XCTAssertTrue(reset.waitForExistence(timeout: 20))
        reset.tap()
        let remaining = app.staticTexts.matching(NSPredicate(format: "label BEGINSWITH 'Time remaining'")).firstMatch
        let initial = remaining.label
        app.buttons["Start"].tap()
        let changed = NSPredicate(format: "label != %@", initial)
        let tick = expectation(for: changed, evaluatedWith: remaining)
        wait(for: [tick], timeout: 10)
        app.buttons["Pause"].tap()
        let paused = remaining.label
        XCTAssertNotEqual(initial, paused)
        app.terminate()
        app.launch()
        XCTAssertTrue(app.buttons["Start"].waitForExistence(timeout: 20))
        XCTAssertTrue(app.staticTexts[paused].waitForExistence(timeout: 5))
        reset.tap()
        XCTAssertTrue(app.staticTexts[initial].waitForExistence(timeout: 5))
    }

    func testAccessibility() throws {
        try checkAccessibility(arguments: ["-SkipNotificationPrompt"], primary: ["Start", "開始"])
    }
}
