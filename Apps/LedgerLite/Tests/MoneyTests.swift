import XCTest

final class MoneyTests: XCTestCase {
    func testPrecisionAndBounds() {
        XCTAssertEqual(Money.minor("1.15", currency: "USD"), 115)
        XCTAssertEqual(Money.major(10, currency: "USD") + Money.major(20, currency: "USD"), Decimal(30) / 100)
        XCTAssertEqual(Money.minor("1,234", currency: "JPY"), 1234)
        XCTAssertNil(Money.minor("1.0", currency: "JPY"))
        for input in ["0", "-1", "1.234", "2,34", "1e3", "1000000000", "."] {
            XCTAssertNil(Money.minor(input, currency: "USD"))
        }
    }
}
