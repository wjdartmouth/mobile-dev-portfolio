import UIKit
import XCTest

final class JournalThumbnailTests: XCTestCase {
    func testBoundsDecodeAndKeepsAspectRatio() throws {
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        let size = CGSize(width: 1024, height: 512)
        let data = UIGraphicsImageRenderer(size: size, format: format).jpegData(withCompressionQuality: 0.8) {
            UIColor.blue.setFill()
            $0.fill(CGRect(origin: .zero, size: size))
        }
        for side in [44, 64] {
            let bound = side * 3
            let thumb = try XCTUnwrap(JournalThumbnail.decode(data, maxPixels: bound)?.cgImage)
            XCTAssertEqual(thumb.width, bound)
            XCTAssertEqual(thumb.height, bound / 2)
        }
    }

    func testInvalidPhotoFallsBackToPlaceholder() {
        XCTAssertNil(JournalThumbnail.decode(Data([0, 1, 2]), maxPixels: 192))
    }
}
