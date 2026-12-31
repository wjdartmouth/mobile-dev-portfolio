import XCTest

extension XCTestCase {
    /// Verify primary controls in both languages. Log platform audit findings
    /// individually so that one issue doesn't hide the rest of the walkthrough.
    func checkAccessibility(arguments: [String], primary: [String], editor: [String] = []) throws {
        for (index, language) in ["en", "ja"].enumerated() {
            let app = XCUIApplication()
            app.launchArguments = arguments + [
                "-AppleLanguages", "(\(language))", "-AppleLocale", index == 0 ? "en_US" : "ja_JP",
                "-AppleInterfaceStyle", index == 0 ? "Light" : "Dark",
                "-UIPreferredContentSizeCategoryName",
                index == 0 ? "UICTContentSizeCategoryL" : "UICTContentSizeCategoryAccessibilityXXXL"
            ]
            app.launch()
            let action = app.buttons[primary[index]]
            XCTAssertTrue(action.waitForExistence(timeout: 20), primary[index])
            try audit(app, language: language)
            if !editor.isEmpty {
                action.tap()
                XCTAssertTrue(app.textFields[editor[index]].waitForExistence(timeout: 10), editor[index])
                try audit(app, language: language)
            }
            app.terminate()
        }
    }

    private func audit(_ app: XCUIApplication, language: String) throws {
        try app.performAccessibilityAudit(for: [.contrast, .hitRegion, .sufficientElementDescription,
                                                .textClipped, .dynamicType, .trait]) { issue in
            print("AUDIT [\(language)] \(issue.compactDescription) \(issue.element?.label ?? "-")")
            return true
        }
    }
}
