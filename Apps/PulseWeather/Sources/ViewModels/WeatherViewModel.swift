import Foundation
import Observation

enum WeatherLoadState: Equatable {
    case idle
    case loading
    case loaded
    case failed(String)
}

@MainActor
@Observable
final class WeatherViewModel {
    private(set) var bundle: WeatherBundle?
    private(set) var state: WeatherLoadState = .idle
    private(set) var isOfflineCache = false
    private(set) var searchResults: [GeoResult] = []
    var searchQuery = ""
    var useCelsius = true

    private let api: any WeatherServing
    private let cache: WeatherCache
    private let locate: () async throws -> ForecastPlace
    private var target: ForecastPlace?
    private var forecastTask: Task<Void, Never>?
    private var searchTask: Task<Void, Never>?
    private var retrySearch = false

    init(api: any WeatherServing = OpenMeteoClient(), cache: WeatherCache = .shared,
         locate: (() async throws -> ForecastPlace)? = nil) {
        self.api = api
        self.cache = cache
        let provider = LocationProvider()
        self.locate = locate ?? {
            let coord = try await provider.coordinate()
            return ForecastPlace(coord.latitude, coord.longitude, String(localized: "Current Location"))
        }
    }

    func bootstrap() async {
        let last = await cache.load()
        guard forecastTask == nil, !Task.isCancelled else { return }
        await request(last.map { ForecastPlace($0) })
    }

    func select(_ place: GeoResult) async {
        searchQuery = ""
        searchResults = []
        searchTask?.cancel()
        await request(ForecastPlace(place.latitude, place.longitude, place.displayName))
    }

    func search() async {
        searchTask?.cancel()
        searchResults = []
        let query = searchQuery.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !query.isEmpty else { return }
        let task = Task {
            do {
                let results = try await api.searchCities(query: query)
                guard !Task.isCancelled else { return }
                searchResults = results
                if retrySearch {
                    retrySearch = false
                    state = bundle == nil ? .failed(String(localized: "Choose a city")) : .loaded
                }
            } catch {
                guard !Task.isCancelled else { return }
                retrySearch = true
                state = .failed(String(localized: "City search failed."))
            }
        }
        searchTask = task
        await task.value
    }

    func refresh() async {
        if retrySearch { await search() }
        else { await request(target) }
    }

    func refreshUsingLocation() async { await request(nil) }

    private func request(_ requested: ForecastPlace?) async {
        forecastTask?.cancel()
        retrySearch = false
        target = requested
        state = .loading
        bundle = nil
        isOfflineCache = false
        let task = Task {
            do {
                #if DEBUG
                if ProcessInfo.processInfo.arguments.contains("-UITestOffline") {
                    throw URLError(.notConnectedToInternet)
                }
                #endif
                let place: ForecastPlace
                if let requested { place = requested }
                else { place = try await locate() }
                try Task.checkCancellation()
                target = place
                let cached = await cache.load(place)
                try Task.checkCancellation()
                if let cached {
                    bundle = cached
                    isOfflineCache = true
                }
                var fresh = try await api.forecast(latitude: place.latitude,
                    longitude: place.longitude, placeName: place.name)
                try Task.checkCancellation()
                // Open-Meteo returns grid coordinates. Keep the requested city as the cache key.
                fresh.latitude = place.latitude
                fresh.longitude = place.longitude
                fresh.placeName = place.name
                bundle = fresh
                isOfflineCache = false
                state = .loaded
                try? await cache.save(fresh)
            } catch {
                guard !Task.isCancelled else { return }
                if (error as? URLError)?.code == .notConnectedToInternet && target == nil {
                    state = .failed(String(localized: "Check your internet connection and try again."))
                    return
                }
                let message = target.map { String(format: String(localized: "Could not update %@."), $0.name) }
                state = .failed(message ?? error.localizedDescription)
            }
        }
        forecastTask = task
        await task.value
    }

    func displayTemp(_ value: Double) -> String {
        let v = useCelsius ? value : (value * 9 / 5 + 32)
        let number = v.formatted(.number.precision(.fractionLength(0)).locale(.autoupdatingCurrent))
        return number + (useCelsius ? "°C" : "°F")
    }
}
