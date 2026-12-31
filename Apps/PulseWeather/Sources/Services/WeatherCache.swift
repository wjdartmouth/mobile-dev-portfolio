import Foundation

struct ForecastPlace: Sendable {
    let latitude: Double
    let longitude: Double
    let name: String
    var key: String {
        "\(Int((latitude * 10000).rounded()))_\(Int((longitude * 10000).rounded()))"
    }

    init(_ latitude: Double, _ longitude: Double, _ name: String) {
        self.latitude = latitude
        self.longitude = longitude
        self.name = name
    }

    init(_ bundle: WeatherBundle) { self.init(bundle.latitude, bundle.longitude, bundle.placeName) }
}

actor WeatherCache {
    static let shared = WeatherCache()
    private let directory: URL
    private var latest: URL { directory.appendingPathComponent("pulse_weather_cache.json") }

    init(directory: URL = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0]) {
        self.directory = directory
    }

    private func file(_ place: ForecastPlace) -> URL {
        directory.appendingPathComponent("pulse_\(place.key).json")
    }

    func save(_ bundle: WeatherBundle) throws {
        try Task.checkCancellation()
        let encoder = JSONEncoder()
        encoder.dateEncodingStrategy = .iso8601
        let data = try encoder.encode(bundle)
        try data.write(to: file(ForecastPlace(bundle)), options: .atomic)
        try Task.checkCancellation()
        try data.write(to: latest, options: .atomic)
    }

    func load(_ place: ForecastPlace? = nil) -> WeatherBundle? {
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        guard let data = try? Data(contentsOf: place.map(file) ?? latest),
              var value = try? decoder.decode(WeatherBundle.self, from: data),
              (-90...90).contains(value.latitude), (-180...180).contains(value.longitude) else { return nil }
        if let place {
            guard ForecastPlace(value).key == place.key else { return nil }
            value.placeName = place.name
        }
        return value
    }
}
