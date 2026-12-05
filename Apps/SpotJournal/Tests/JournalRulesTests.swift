import XCTest

final class JournalRulesTests: XCTestCase {
    func testTitleIsRequiredAfterTrimming() {
        XCTAssertFalse(JournalDraft.canSave(title: ""))
        XCTAssertFalse(JournalDraft.canSave(title: " \n\t "))
        XCTAssertTrue(JournalDraft.canSave(title: "  Shibuya crossing  "))
        XCTAssertEqual(JournalDraft.normalizedTitle("  Shibuya crossing  "), "Shibuya crossing")
        XCTAssertEqual(JournalDraft.normalizedNote("\n note \n"), "note")
    }

    func testBlankQueryKeepsEveryEntry() {
        let items = [entry("a", title: "Park"), entry("b", title: "Cafe")]
        let kept = items.filter { JournalQuery.matches(title: $0.title, note: $0.note, placeName: $0.placeName, query: "  \n") }
        XCTAssertEqual(kept.map(\.id), ["a", "b"])
    }

    func testSearchMatchesTitleNoteOrPlaceIgnoringCase() {
        let park = entry("park", title: "Morning", note: "Quiet", placeName: "Yoyogi Park")
        let cafe = entry("cafe", title: "COFFEE", note: "Espresso", placeName: nil)
        let other = entry("other", title: "Train", note: "Delay", placeName: "Shibuya")
        let items = [park, cafe, other]

        XCTAssertEqual(matching(items, "yoyogi").map(\.id), ["park"])
        XCTAssertEqual(matching(items, "ESPRESSO").map(\.id), ["cafe"])
        XCTAssertEqual(matching(items, "coffee").map(\.id), ["cafe"])
        XCTAssertTrue(matching(items, "kyoto").isEmpty)
        XCTAssertTrue(JournalQuery.matches(title: "A", note: "B", placeName: nil, query: "missing") == false)
    }

    func testNewestOldestAndTitleOrder() {
        let older = entry("old", title: "Zoo", createdAt: date(2026, 1, 2))
        let newer = entry("new", title: "apple", createdAt: date(2026, 3, 4))
        let mid = entry("mid", title: "Museum", createdAt: date(2026, 2, 2))
        let items = [mid, newer, older]

        XCTAssertEqual(
            JournalQuery.ordered(items, by: .newest, createdAt: \.createdAt, title: \.title).map(\.id),
            ["new", "mid", "old"]
        )
        XCTAssertEqual(
            JournalQuery.ordered(items, by: .oldest, createdAt: \.createdAt, title: \.title).map(\.id),
            ["old", "mid", "new"]
        )
        // Unicode scalar order: "Museum" < "Zoo" < "apple"
        XCTAssertEqual(
            JournalQuery.ordered(items, by: .title, createdAt: \.createdAt, title: \.title).map(\.id),
            ["mid", "old", "new"]
        )
    }

    func testPinRequiresBothCoordinatesAndKeepsZero() {
        XCTAssertFalse(JournalPin.hasCoordinate(latitude: nil, longitude: nil))
        XCTAssertFalse(JournalPin.hasCoordinate(latitude: 35.6, longitude: nil))
        XCTAssertFalse(JournalPin.hasCoordinate(latitude: nil, longitude: 139.7))
        XCTAssertTrue(JournalPin.hasCoordinate(latitude: 0, longitude: 0))
        XCTAssertTrue(JournalPin.hasCoordinate(latitude: 35.6, longitude: 139.7))
    }

    func testPhotoScaleShrinksTheLongestSideAndLeavesSmallImages() {
        let wide = PhotoScale.targetSize(width: 3200, height: 1600)
        XCTAssertEqual(wide.width, 1600, accuracy: 0.001)
        XCTAssertEqual(wide.height, 800, accuracy: 0.001)

        let small = PhotoScale.targetSize(width: 800, height: 600)
        XCTAssertEqual(small.width, 800, accuracy: 0.001)
        XCTAssertEqual(small.height, 600, accuracy: 0.001)

        let tall = PhotoScale.targetSize(width: 100, height: 4000)
        XCTAssertEqual(tall.width, 40, accuracy: 0.001)
        XCTAssertEqual(tall.height, 1600, accuracy: 0.001)

        let square = PhotoScale.targetSize(width: 2000, height: 2000)
        XCTAssertEqual(square.width, 1600, accuracy: 0.001)
        XCTAssertEqual(square.height, 1600, accuracy: 0.001)
    }

    private struct Sample {
        var id: String
        var title: String
        var note: String
        var placeName: String?
        var createdAt: Date
    }

    private func entry(
        _ id: String,
        title: String,
        note: String = "",
        placeName: String? = nil,
        createdAt: Date = Date(timeIntervalSince1970: 0)
    ) -> Sample {
        Sample(id: id, title: title, note: note, placeName: placeName, createdAt: createdAt)
    }

    private func matching(_ items: [Sample], _ query: String) -> [Sample] {
        items.filter { JournalQuery.matches(title: $0.title, note: $0.note, placeName: $0.placeName, query: query) }
    }

    private func date(_ year: Int, _ month: Int, _ day: Int) -> Date {
        var parts = DateComponents()
        parts.calendar = Calendar(identifier: .gregorian)
        parts.timeZone = TimeZone(secondsFromGMT: 0)
        parts.year = year
        parts.month = month
        parts.day = day
        return parts.date!
    }
}
