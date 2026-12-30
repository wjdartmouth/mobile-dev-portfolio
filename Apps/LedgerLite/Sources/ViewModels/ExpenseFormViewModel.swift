import Foundation
import SwiftData

@MainActor
@Observable
final class ExpenseFormViewModel {
    var title = ""
    var currency = "USD"
    var amountText = ""
    var date = Date()
    var note = ""
    var selectedCategory: ExpenseCategory?
    var validationMessage: String?

    private var existing: Expense?

    var isEditing: Bool { existing != nil }

    init(expense: Expense? = nil, defaultCategory: ExpenseCategory? = nil) {
        existing = expense
        if let expense {
            title = expense.title
            currency = expense.currency ?? ""
            amountText = Money.text(expense.exactAmount, currency: currency)
            date = expense.date
            note = expense.note
            selectedCategory = expense.category
        } else {
            selectedCategory = defaultCategory
        }
    }

    func validate() -> Int64? {
        validationMessage = nil
        let trimmed = title.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else {
            validationMessage = String(localized: "Title is required.")
            return nil
        }
        guard let amount = Money.minor(amountText, currency: currency) else {
            validationMessage = String(localized: "Enter a valid amount greater than 0.")
            return nil
        }
        return amount
    }

    func save(into context: ModelContext) -> Bool {
        guard let amount = validate() else { return false }
        let trimmedTitle = title.trimmingCharacters(in: .whitespacesAndNewlines)
        let trimmedNote = note.trimmingCharacters(in: .whitespacesAndNewlines)

        if let existing {
            existing.title = trimmedTitle
            existing.minorUnits = amount
            existing.currency = currency
            existing.date = date
            existing.note = trimmedNote
            existing.category = selectedCategory
        } else {
            context.insert(
                Expense(
                    title: trimmedTitle,
                    minorUnits: amount,
                    currency: currency,
                    date: date,
                    note: trimmedNote,
                    category: selectedCategory
                )
            )
        }
        do {
            try context.save()
            return true
        } catch {
            validationMessage = String(
                format: String(localized: "Couldn't save: %@"),
                locale: .current,
                error.localizedDescription
            )
            return false
        }
    }
}
