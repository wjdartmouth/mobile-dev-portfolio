import CoreGraphics

/// Longest-side fit used before a journal photo is stored as JPEG.
/// Images that already fit stay at their original size.
enum PhotoScale {
    static func targetSize(width: CGFloat, height: CGFloat, maxDimension: CGFloat = 1600) -> CGSize {
        let longest = max(width, height)
        let scale: CGFloat = longest > 0 ? min(1, maxDimension / longest) : 1
        return CGSize(width: width * scale, height: height * scale)
    }
}
