import XCTest

final class LocalNoteTests: XCTestCase {
    func testLocalNoteSurvivesRelaunch() {
        let title = "Memo" + String(UUID().uuidString.prefix(8))
        let app = XCUIApplication()
        app.launchArguments = ["-UITestLocalOnly", "-AppleLanguages", "(en)", "-AppleLocale", "en_US"]
        app.launch()
        let create = app.buttons["New note"]
        XCTAssertTrue(create.waitForExistence(timeout: 20))
        create.tap()
        let field = app.textFields["Note title"]
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        field.tap()
        field.typeText(title)
        app.buttons["Save note"].tap()
        app.terminate()
        app.launch()
        let saved = app.buttons.matching(NSPredicate(format: "label CONTAINS %@", title)).firstMatch
        XCTAssertTrue(saved.waitForExistence(timeout: 20))
        saved.tap()
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        XCTAssertEqual(field.value as? String, title)
    }

    func testAccessibility() throws {
        try checkAccessibility(arguments: ["-UITestLocalOnly"], primary: ["New note", "新しいメモ"],
                               editor: ["Note title", "メモのタイトル"])
    }
}
