import Foundation

enum MoneyFormat {
    static func string(from value: Decimal, currency: String) -> String {
        guard !currency.isEmpty else {
            return Money.text(value, currency: "") + " " + String(localized: "Unassigned")
        }
        let formatter = NumberFormatter()
        formatter.locale = .autoupdatingCurrent
        formatter.numberStyle = .currency
        formatter.currencyCode = currency
        formatter.minimumFractionDigits = currency == "JPY" ? 0 : 2
        formatter.maximumFractionDigits = formatter.minimumFractionDigits
        return formatter.string(from: NSDecimalNumber(decimal: value)) ?? Money.text(value, currency: currency)
    }
}

enum CategoryCopy {
    /// Seed names are English keys in `Localizable.xcstrings`. Unknown names pass through.
    static func name(_ stored: String?) -> String {
        let key = stored ?? "Uncategorized"
        return Bundle.main.localizedString(forKey: key, value: key, table: nil)
    }
}
