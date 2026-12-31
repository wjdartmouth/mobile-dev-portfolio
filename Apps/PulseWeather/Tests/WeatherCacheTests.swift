import XCTest

final class WeatherCacheTests: XCTestCase {
    func testIsolationTimestampAndCorruptCache() async throws {
        let folder = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
        defer { try? FileManager.default.removeItem(at: folder) }
        let cache = WeatherCache(directory: folder)
        let tokyo = try OpenMeteoDecoding.forecast(from: Fixtures.data("forecast"), placeName: "Tokyo",
                                                   fetchedAt: Date(timeIntervalSince1970: 500))
        try await cache.save(tokyo)
        let missing = await cache.load(ForecastPlace(34.69, 135.5, "Osaka"))
        XCTAssertNil(missing)
        let hit = await cache.load(ForecastPlace(tokyo))
        XCTAssertEqual(hit?.fetchedAt, tokyo.fetchedAt)
        try Data("bad".utf8).write(to: folder.appendingPathComponent("pulse_weather_cache.json"))
        let corrupt = await cache.load()
        XCTAssertNil(corrupt)
    }
}
