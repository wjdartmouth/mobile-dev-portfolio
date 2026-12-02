import Foundation

enum MoneyFormat {
    /// Device currency and grouping. Amounts are major units with no stored currency code.
    static func string(from value: Double) -> String {
        let formatter = NumberFormatter()
        formatter.numberStyle = .currency
        formatter.locale = .autoupdatingCurrent
        formatter.currencyCode = Locale.autoupdatingCurrent.currency?.identifier ?? "USD"
        return formatter.string(from: NSNumber(value: value))
            ?? String(format: "%.2f", locale: .autoupdatingCurrent, value)
    }
}

enum CategoryCopy {
    /// Seed names are English keys in `Localizable.xcstrings`. Unknown names pass through.
    static func name(_ stored: String?) -> String {
        let key = stored ?? "Uncategorized"
        return Bundle.main.localizedString(forKey: key, value: key, table: nil)
    }
}
