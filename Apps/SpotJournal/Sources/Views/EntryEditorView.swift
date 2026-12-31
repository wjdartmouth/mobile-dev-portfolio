import SwiftUI
import UIKit
import PhotosUI
import SwiftData

struct EntryEditorView: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.modelContext) private var modelContext
    @State private var viewModel: EntryEditorViewModel
    @FocusState private var titleFocused: Bool
    @State private var triedSaving = false

    init(locationService: LocationService, entry: JournalEntry?) {
        _viewModel = State(initialValue: EntryEditorViewModel(entry: entry, locationService: locationService))
    }

    var body: some View {
        NavigationStack {
            Form {
                photoSection
                Section("Details") {
                    TextField("Title", text: $viewModel.title)
                        .focused($titleFocused)
                        .accessibilityLabel("Entry title")
                    if triedSaving && !viewModel.canSave {
                        Text("Title is required.")
                            .foregroundStyle(.primary)
                            .font(.footnote.bold())
                    }
                    TextField("Short note", text: $viewModel.note, axis: .vertical)
                        .lineLimit(3...8)
                }
                locationSection
                if let error = viewModel.errorMessage {
                    Section {
                        Text(error).foregroundStyle(.red).font(.footnote)
                    }
                }
            }
            .navigationTitle(viewModel.isEditing ? "Edit Spot" : "New Spot")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") {
                        triedSaving = true
                        guard viewModel.canSave else {
                            titleFocused = true
                            UIAccessibility.post(notification: .announcement, argument: String(localized: "Title is required."))
                            return
                        }
                        do {
                            try viewModel.save(into: modelContext)
                            dismiss()
                        } catch {
                            viewModel.errorMessage = error.localizedDescription
                        }
                    }
                    .disabled(viewModel.isSaving)
                }
            }
            .sheet(isPresented: $viewModel.showCamera) {
                CameraPicker { image in
                    if let image { viewModel.setCameraImage(image) }
                }
                .ignoresSafeArea()
            }
            .onChange(of: viewModel.selectedItem) { _, _ in
                Task { await viewModel.loadPhoto() }
            }
        }
    }

    private var photoSection: some View {
        Section("Photo") {
            if let image = ImageStore.image(from: viewModel.photoData) {
                    Image(uiImage: image)
                    .resizable()
                    .scaledToFill()
                    .frame(maxHeight: 220)
                    .clipped()
                    .accessibilityLabel(String(localized: "Selected photo"))
                    .listRowInsets(EdgeInsets())
                Button("Remove photo", role: .destructive, action: viewModel.clearPhoto)
            }
            PhotosPicker(selection: $viewModel.selectedItem, matching: .images) {
                Label("Library", systemImage: "photo.on.rectangle")
                    .fixedSize(horizontal: false, vertical: true)
            }
            .accessibilityLabel("Choose from Library")
            Button {
                viewModel.showCamera = true
            } label: {
                Label("Take Photo", systemImage: "camera")
            }
        }
    }

    private var locationSection: some View {
        Section("Location") {
            if let place = viewModel.placeName {
                Label(place, systemImage: "mappin.circle.fill")
                if let lat = viewModel.latitude, let lon = viewModel.longitude {
                    Text(String(format: "%.5f, %.5f", locale: .current, lat, lon))
                        .font(.caption.monospacedDigit())
                        .foregroundStyle(.secondary)
                }
                Button("Clear location", role: .destructive, action: viewModel.clearLocation)
            } else {
                Text("No pin yet")
                    .foregroundStyle(.secondary)
            }
            Button {
                Task { await viewModel.captureLocation() }
            } label: {
                if viewModel.isLocating {
                    ProgressView()
                } else {
                    Label("Use Current Location", systemImage: "location.fill")
                }
            }
            .disabled(viewModel.isLocating)
        }
    }
}
