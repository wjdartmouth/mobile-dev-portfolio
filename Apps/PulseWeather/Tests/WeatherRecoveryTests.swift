import XCTest

private actor FakeWeather: WeatherServing {
    var offline = true
    var delayed: CheckedContinuation<Void, Never>?
    func setOffline(_ value: Bool) { offline = value }
    func waiting() -> Bool { delayed != nil }
    func resumeTokyo() { delayed?.resume(); delayed = nil }
    func searchCities(query: String) async throws -> [GeoResult] { [] }

    func forecast(latitude: Double, longitude: Double, placeName: String) async throws -> WeatherBundle {
        if offline { throw URLError(.notConnectedToInternet) }
        if placeName == "Tokyo" {
            await withCheckedContinuation { delayed = $0 }
        }
        return try OpenMeteoDecoding.forecast(from: Fixtures.data("forecast"), placeName: placeName,
                                             fetchedAt: Date(timeIntervalSince1970: 500))
    }
}

final class WeatherRecoveryTests: XCTestCase {
    private func city(_ name: String, _ lat: Double) -> GeoResult {
        GeoResult(id: 1, name: name, latitude: lat, longitude: 135.5, countryCode: nil, admin1: nil, timezone: nil)
    }

    @MainActor
    func testDeniedLocationStaleCityAndRetry() async throws {
        let dir = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        try FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        defer { try? FileManager.default.removeItem(at: dir) }
        let cache = WeatherCache(directory: dir)
        let api = FakeWeather()
        let vm = WeatherViewModel(api: api, cache: cache, locate: { throw URLError(.noPermissionsToReadFile) })
        await vm.bootstrap()
        guard case .failed = vm.state else { return XCTFail("denied location must be retryable") }
        let osaka = city("Osaka", 34.69)
        await vm.select(osaka)
        XCTAssertNil(vm.bundle)
        await api.setOffline(false)
        await vm.refresh()
        XCTAssertEqual(vm.bundle?.placeName, "Osaka")
        await api.setOffline(true)
        await vm.select(city("Tokyo", 35.68))
        XCTAssertNil(vm.bundle)
        await vm.select(osaka)
        XCTAssertTrue(vm.isOfflineCache)
        XCTAssertEqual(vm.bundle?.fetchedAt, Date(timeIntervalSince1970: 500))
        await api.setOffline(false)
        await vm.refresh()
        XCTAssertFalse(vm.isOfflineCache)
        XCTAssertEqual(vm.state, .loaded)
        vm.useCelsius = false
        XCTAssertTrue(vm.displayTemp(0).contains("32"))
    }

    @MainActor
    func testLateTokyoDoesNotReplaceOsaka() async {
        let api = FakeWeather()
        await api.setOffline(false)
        let dir = FileManager.default.temporaryDirectory.appendingPathComponent(UUID().uuidString)
        let vm = WeatherViewModel(api: api, cache: WeatherCache(directory: dir))
        let tokyo = city("Tokyo", 35.68)
        let old = Task { await vm.select(tokyo) }
        for _ in 0..<1000 {
            if await api.waiting() { break }
            try? await Task.sleep(nanoseconds: 1_000_000)
        }
        guard await api.waiting() else { return XCTFail("Tokyo request did not start") }
        await vm.select(city("Osaka", 34.69))
        await api.resumeTokyo()
        await old.value
        XCTAssertEqual(vm.bundle?.placeName, "Osaka")
    }
}
