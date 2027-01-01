import XCTest

final class TimerSample: XCTestCase {
    func testStartPauseReset() {
        let app = XCUIApplication()
        app.launchArguments = ["-SkipNotificationPrompt", "-AppleLanguages", "(en)", "-AppleLocale", "en_US"]
        app.launch()
        let reset = app.buttons["Reset timer"]
        let start = app.buttons["Start"]
        let pause = app.buttons["Pause"]
        XCTAssertTrue(reset.waitForExistence(timeout: 20))
        for index in 0...5 {
            reset.tap()
            XCTAssertTrue(start.isHittable)
            let before = ProcessInfo.processInfo.systemUptime
            start.tap()
            XCTAssertTrue(pause.waitForExistence(timeout: 5))
            let ms = (ProcessInfo.processInfo.systemUptime - before) * 1000
            XCTContext.runActivity(named: "SAMPLE \(index) \(ms)") { _ in
                print("SAMPLE \(index) \(ms)")
            }
            pause.tap()
            XCTAssertTrue(start.waitForExistence(timeout: 5))
        }
        reset.tap()
    }
}
