import Foundation

extension Expense {
    func ledgerEntry() -> LedgerEntry {
        LedgerEntry(
            id: id.uuidString,
            title: title,
            amount: exactAmount,
            date: date,
            note: note,
            categoryID: category?.id.uuidString,
            categoryName: category?.name,
            categorySymbol: category?.symbol,
            categoryColorHex: category?.colorHex,
            currency: currency ?? ""
        )
    }
}
