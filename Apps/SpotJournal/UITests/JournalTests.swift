import XCTest

final class JournalTests: XCTestCase {
    private func openPhotoDraftWithDeniedLocation() throws -> XCUIApplication {
        continueAfterFailure = false
        let app = XCUIApplication()
        app.launchArguments = ["-UITestDeniedLocation", "-AppleLanguages", "(en)", "-AppleLocale", "en_US"]
        let fixture = try XCTUnwrap(Bundle(for: Self.self).url(forResource: "JournalPhoto", withExtension: "png"))
        app.launchEnvironment["UITEST_PHOTO"] = try Data(contentsOf: fixture).base64EncodedString()
        app.launch()
        let create = app.buttons["New entry"]
        XCTAssertTrue(create.waitForExistence(timeout: 20))
        create.tap()
        XCTAssertTrue(app.images["Selected photo"].waitForExistence(timeout: 5))
        let locate = app.buttons["Use Current Location"]
        if !locate.isHittable { app.swipeUp() }
        locate.tap()
        let error = app.staticTexts["Location access is denied. Enable it in Settings."]
        if !error.waitForExistence(timeout: 2) { app.swipeUp() }
        XCTAssertTrue(error.waitForExistence(timeout: 5))
        return app
    }

    func testPhotoDraftRequiresTitle() throws {
        let app = try openPhotoDraftWithDeniedLocation()
        app.buttons["Save"].tap()
        let validation = app.alerts.firstMatch
        XCTAssertTrue(validation.waitForExistence(timeout: 5))
        XCTAssertTrue(validation.staticTexts["Title is required."].exists)
        validation.buttons["OK"].tap()
        XCTAssertTrue(validation.waitForNonExistence(timeout: 5))
        XCTAssertTrue(app.images["Selected photo"].exists)
    }

    func testPhotoSurvivesDeniedLocationAndRelaunch() throws {
        // Start a fresh editor so keyboard focus never races an alert dismissal.
        let app = try openPhotoDraftWithDeniedLocation()
        let title = "Lake" + String(UUID().uuidString.prefix(8))
        let field = app.textFields["Entry title"]
        if !field.isHittable { app.swipeDown() }
        XCTAssertTrue(field.isHittable)
        field.tap()
        field.typeText(title)
        XCTAssertEqual(field.value as? String, title)
        app.buttons["Save"].tap()
        let saved = app.buttons.matching(NSPredicate(format: "label CONTAINS %@", title)).firstMatch
        XCTAssertTrue(saved.waitForExistence(timeout: 10))
        app.terminate()
        app.launchEnvironment.removeValue(forKey: "UITEST_PHOTO")
        app.launch()
        XCTAssertTrue(saved.waitForExistence(timeout: 20))
        saved.tap()
        XCTAssertTrue(app.images["Selected photo"].waitForExistence(timeout: 5))
        XCTAssertEqual(field.value as? String, title)
    }

    func testAccessibility() throws {
        try checkAccessibility(arguments: ["-UITestDeniedLocation"], primary: ["New entry", "新しい記録"],
                               editor: ["Entry title", "タイトル"])
    }
}
