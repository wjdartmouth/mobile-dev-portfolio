import SwiftUI
import SwiftData
import Network

struct NotesRootView: View {
    @Environment(NoteRepository.self) private var repository
    @Environment(\.modelContext) private var modelContext
    @Environment(\.scenePhase) private var scenePhase
    @State private var listVM = NotesListViewModel()
    @State private var path = NavigationPath()
    @State private var selected: Note?

    var body: some View {
        NavigationStack(path: $path) {
            Group {
                if listVM.notes.isEmpty {
                    ScrollView {
                        VStack(spacing: 16) {
                            Label("No notes yet", systemImage: "note.text")
                                .font(.title2.bold())
                                .accessibilityAddTraits(.isHeader)
                            Text("Create a note. It stays on-device and syncs when iCloud is available.")
                                .multilineTextAlignment(.center)
                                .fixedSize(horizontal: false, vertical: true)
                            accountBanner
                        }
                        .padding()
                    }
                } else {
                    List {
                        accountBanner
                        ForEach(listVM.notes, id: \.id) { note in
                            NavigationLink(value: note.id) {
                                NoteRow(note: note)
                            }
                            .swipeActions {
                                Button(role: .destructive) {
                                    Task {
                                        repository.softDelete(note)
                                        listVM.reload()
                                    }
                                } label: {
                                    Label("Delete", systemImage: "trash")
                                }
                                Button {
                                    note.isPinned.toggle()
                                    Task {
                                        repository.save(note)
                                        listVM.reload()
                                    }
                                } label: {
                                    Label(note.isPinned ? "Unpin" : "Pin", systemImage: note.isPinned ? "pin.slash" : "pin")
                                }
                                .tint(.orange)
                            }
                        }
                    }
                    .listStyle(.insetGrouped)
                }
            }
            .navigationTitle("Sync Notes")
            .searchable(text: $listVM.searchText, prompt: "Search")
            .onChange(of: listVM.searchText) { _, _ in listVM.reload() }
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button {
                        Task { await repository.syncNow(); listVM.reload() }
                    } label: {
                        Image(systemName: "arrow.triangle.2.circlepath")
                    }
                    .accessibilityLabel("Sync now")
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        guard let note = repository.create() else { return }
                        listVM.reload()
                        path.append(note.id)
                    } label: {
                        Image(systemName: "square.and.pencil")
                    }
                    .accessibilityLabel("New note")
                }
            }
            .navigationDestination(for: UUID.self) { id in
                NoteEditorView(noteID: id)
            }
        }
        .onChange(of: path.count) { _, _ in listVM.reload() }
        .onChange(of: repository.lastSyncAt) { _, _ in listVM.reload() }
        .onChange(of: scenePhase) { _, phase in
            if phase == .active { Task { await repository.syncNow(); listVM.reload() } }
        }
        .task {
            let monitor = NWPathMonitor()
            let updates = AsyncStream<Bool> { continuation in
                monitor.pathUpdateHandler = { path in continuation.yield(path.status == .satisfied) }
                monitor.start(queue: DispatchQueue(label: "notes.network"))
                continuation.onTermination = { _ in monitor.cancel() }
            }
            var offline = false
            for await online in updates {
                if offline && online { await repository.syncNow(); listVM.reload() }
                offline = !online
            }
        }
        .task {
            repository.attach(context: modelContext)
            listVM.attach(context: modelContext)
            await repository.syncNow()
            listVM.reload()
        }
    }

    private var accountBanner: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(alignment: .firstTextBaseline) {
                Image(systemName: repository.accountStatus.systemImage)
                    .accessibilityHidden(true)
                Text(repository.accountStatus.title)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .font(.subheadline.weight(.semibold))
            Text(modeCopy)
                .font(.footnote)
                .fixedSize(horizontal: false, vertical: true)
            if let message = repository.syncMessage {
                Text(message)
                    .font(.footnote)
                    .fixedSize(horizontal: false, vertical: true)
            }
            if let last = repository.lastSyncAt {
                Text(
                    String(
                        format: String(localized: "Last sync %@"),
                        locale: .current,
                        last.formatted(date: .abbreviated, time: .shortened)
                    )
                )
                    .font(.footnote)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(12)
        .background(RoundedRectangle(cornerRadius: 12).fill(Color(.secondarySystemBackground)))
        .accessibilityElement(children: .combine)
    }

    private var modeCopy: String {
        switch repository.activeMode {
        case .cloudKit:
            return String(localized: "Mode: CloudKit — private DB, last-writer-wins by revision.")
        case .localOnly:
            return String(localized: "Mode: Local fallback — identical API, no remote writes.")
        }
    }
}

struct NoteRow: View {
    let note: Note

    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            if note.isPinned {
                Image(systemName: "pin.fill")
                    .font(.caption)
                    .foregroundStyle(.orange)
                    .accessibilityLabel("Pinned")
            }
            VStack(alignment: .leading, spacing: 4) {
                Text(note.title.isEmpty ? String(localized: "Untitled") : note.title)
                    .font(.headline)
                    .fixedSize(horizontal: false, vertical: true)
                Text(note.preview)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .lineLimit(2)
                Text(note.updatedAt, format: .dateTime.month().day().hour().minute())
                    .font(.caption2)
                    .foregroundStyle(.secondary)
            }
        }
        .accessibilityElement(children: .combine)
    }
}
