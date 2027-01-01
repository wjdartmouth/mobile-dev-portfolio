import XCTest

final class JournalTests: XCTestCase {
    func testPhotoSurvivesDeniedLocationAndRelaunch() throws {
        let title = "Lake" + String(UUID().uuidString.prefix(8))
        let app = XCUIApplication()
        app.launchArguments = ["-UITestDeniedLocation", "-AppleLanguages", "(en)", "-AppleLocale", "en_US"]
        let fixture = try XCTUnwrap(Bundle(for: Self.self).url(forResource: "JournalPhoto", withExtension: "png"))
        app.launchEnvironment["UITEST_PHOTO"] = try Data(contentsOf: fixture).base64EncodedString()
        app.launch()
        let create = app.buttons["New entry"]
        XCTAssertTrue(create.waitForExistence(timeout: 20))
        create.tap()
        let photo = app.images["Selected photo"]
        XCTAssertTrue(photo.waitForExistence(timeout: 5))
        let locate = app.buttons["Use Current Location"]
        if !locate.isHittable { app.swipeUp() }
        locate.tap()
        let error = app.staticTexts["Location access is denied. Enable it in Settings."]
        if !error.waitForExistence(timeout: 2) { app.swipeUp() }
        XCTAssertTrue(error.waitForExistence(timeout: 5))
        let field = app.textFields["Entry title"]
        if !field.isHittable { app.swipeDown() }
        XCTAssertTrue(field.isHittable)
        app.buttons["Save"].tap()
        let validation = app.alerts.firstMatch
        XCTAssertTrue(validation.waitForExistence(timeout: 5))
        XCTAssertTrue(validation.staticTexts["Title is required."].exists)
        validation.buttons["OK"].tap()
        field.tap()
        field.typeText(title)
        app.buttons["Save"].tap()
        let saved = app.buttons.matching(NSPredicate(format: "label CONTAINS %@", title)).firstMatch
        XCTAssertTrue(saved.waitForExistence(timeout: 10))
        app.terminate()
        app.launchEnvironment.removeValue(forKey: "UITEST_PHOTO")
        app.launch()
        XCTAssertTrue(saved.waitForExistence(timeout: 20))
        saved.tap()
        XCTAssertTrue(photo.waitForExistence(timeout: 5))
        XCTAssertEqual(field.value as? String, title)
    }

    func testAccessibility() throws {
        try checkAccessibility(arguments: ["-UITestDeniedLocation"], primary: ["New entry", "新しい記録"],
                               editor: ["Entry title", "タイトル"])
    }
}
