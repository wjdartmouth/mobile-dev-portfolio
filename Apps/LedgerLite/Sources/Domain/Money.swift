import Foundation

enum Money {
    static func minor(_ text: String, currency: String) -> Int64? {
        let clean = text.trimmingCharacters(in: .whitespacesAndNewlines)
        let pattern = #"^(?:[0-9]{1,9}|[0-9]{1,3}(?:,[0-9]{3}){1,2})(?:[.][0-9]{1,2})?$"#
        guard ["USD", "JPY"].contains(currency),
              clean.range(of: pattern, options: .regularExpression) != nil else { return nil }
        let parts = clean.replacingOccurrences(of: ",", with: "").split(separator: ".")
        guard let units = Int64(parts[0]) else { return nil }
        if currency == "JPY" { return parts.count == 1 && units > 0 ? units : nil }
        let fraction = parts.count == 2 ? String(parts[1]) : ""
        let cents = units * 100 + (Int64((fraction + "00").prefix(2)) ?? 0)
        return cents > 0 ? cents : nil
    }

    static func major(_ minor: Int64, currency: String) -> Decimal {
        Decimal(minor) / (currency == "JPY" ? 1 : 100)
    }

    static func text(_ amount: Decimal, currency: String) -> String {
        let raw = NSDecimalNumber(decimal: amount).stringValue
        guard currency == "USD" else { return raw }
        let parts = raw.split(separator: ".")
        return String(parts[0]) + "." + ((parts.count == 2 ? String(parts[1]) : "") + "00").prefix(2)
    }
}
