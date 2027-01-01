import XCTest

/// Launches Ledger Lite and checks the main screen is on screen.
/// The process is forced to English so the navigation title does not follow the simulator locale.
final class LedgerLiteSmokeTests: XCTestCase {
    func testLaunchShowsLedger() {
        let app = XCUIApplication()
        app.launchArguments += ["-AppleLanguages", "(en)", "-AppleLocale", "en_US"]
        app.launch()

        XCTAssertTrue(app.descendants(matching: .any)["ledger-root"].waitForExistence(timeout: 20))
        XCTAssertTrue(app.navigationBars["Ledger Lite"].waitForExistence(timeout: 5))
    }

    func testAccessibility() throws {
        try checkAccessibility(arguments: [], primary: ["Add expense", "支出を追加"],
                               editor: ["Expense title", "支出のタイトル"])
    }
}
