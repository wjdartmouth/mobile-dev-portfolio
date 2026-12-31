import XCTest

final class NoteSyncCycleTests: XCTestCase {
    @MainActor
    func testFailedPageThenDuplicateDeliveryAndConflict() async throws {
        let now = Date()
        var local = CloudNotePayload(id: UUID(), title: "edit", body: "", createdAt: now,
            updatedAt: now, isPinned: false, revision: 3, isDeleted: false, recordName: "note")
        var other = local
        other.revision = 5
        other.isDeleted = true
        var fail = true
        var pushes = 0
        func sync() async throws {
            try await NoteSyncCycle.run(fetch: {
                if fail { throw URLError(.networkConnectionLost) }
                return [other, other]
            }, pending: { local.isDeleted ? [] : [local] }, push: {
                pushes += 1
                return $0
            }, merge: {
                if NoteConflictPolicy.shouldPreferRemote($0.version, over: local.version) { local = $0 }
            })
        }
        do { try await sync(); XCTFail("incomplete fetch") } catch {}
        XCTAssertFalse(local.isDeleted)
        fail = false
        try await sync()
        XCTAssertTrue(local.isDeleted)
        XCTAssertEqual(pushes, 0)
    }

    func testMutationBreaksExactTie() {
        let a = NoteVersion(revision: 2, updatedAt: Date(), isDeleted: false, mutationID: "a")
        var b = a
        b.mutationID = "b"
        XCTAssertTrue(NoteConflictPolicy.shouldPreferRemote(b, over: a))
        XCTAssertFalse(NoteConflictPolicy.shouldPreferRemote(a, over: b))
    }
}
