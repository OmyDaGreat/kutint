package xyz.malefic.kutint

/**
 * Old name of [SeedPalette], renamed so it isn't mistaken for (or clash with) Compose Material.
 */
@Deprecated(
    "Renamed to SeedPalette.",
    ReplaceWith("SeedPalette", "xyz.malefic.kutint.SeedPalette"),
)
typealias MaterialPalette = SeedPalette

/**
 * Old name of [SeedTheme], renamed so it no longer clashes with Compose Material's `MaterialTheme`.
 *
 * Calls like `MaterialTheme.colors` keep working; uses of `MaterialTheme` as a type need to change to [SeedTheme].
 */
@Deprecated(
    "Renamed to SeedTheme.",
    ReplaceWith("SeedTheme", "xyz.malefic.kutint.SeedTheme"),
)
val MaterialTheme: SeedTheme get() = SeedTheme
