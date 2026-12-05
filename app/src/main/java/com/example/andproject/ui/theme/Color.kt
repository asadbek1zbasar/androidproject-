package com.example.andproject.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/*
 * Qoyma palette — a stockroom, not a template.
 *
 * Cool grey-teal neutrals (concrete floor, shelf steel), one deep "shelf ink" teal as the
 * brand colour, and three signal colours borrowed from warehouse markings:
 * green tag = in stock, pallet-tape amber = low, crate red = out.
 */

// Light
val ShelfInk = Color(0xFF0B6377)
val ShelfInkContainer = Color(0xFFCDEBF2)
val OnShelfInkContainer = Color(0xFF04303A)
val SteelGrey = Color(0xFF4B6368)
val SteelGreyContainer = Color(0xFFDCE9EC)
val OnSteelGreyContainer = Color(0xFF14292E)
val TapeAmberInk = Color(0xFF7A5900)
val TapeAmberContainer = Color(0xFFFFE9B0)
val OnTapeAmberContainer = Color(0xFF2A1E00)
val ConcreteBackground = Color(0xFFEEF3F3)
val ConcreteSurface = Color(0xFFF7FAFA)
val ConcreteInk = Color(0xFF101A1B)
val ConcreteInkVariant = Color(0xFF4A5C5F)
val ConcreteOutline = Color(0xFF7A8D90)
val ConcreteOutlineVariant = Color(0xFFC6D3D5)
val LabelWhite = Color(0xFFFFFFFF)
val ConcreteLow = Color(0xFFF1F6F6)
val ConcreteMid = Color(0xFFE9F0F0)
val ConcreteHigh = Color(0xFFE1EAEA)
val ConcreteHighest = Color(0xFFD9E4E4)
val CrateRedInk = Color(0xFFBA2B21)
val CrateRedContainer = Color(0xFFFFDAD5)
val OnCrateRedContainer = Color(0xFF410002)

// Dark
val ShelfInkDark = Color(0xFF62C6DB)
val OnShelfInkDark = Color(0xFF00363F)
val ShelfInkContainerDark = Color(0xFF0E4D5C)
val OnShelfInkContainerDark = Color(0xFFBFEAF3)
val SteelGreyDark = Color(0xFFB2C9CE)
val OnSteelGreyDark = Color(0xFF1D3338)
val SteelGreyContainerDark = Color(0xFF334B50)
val OnSteelGreyContainerDark = Color(0xFFCEE5EA)
val TapeAmberDark = Color(0xFFF2C24B)
val OnTapeAmberDark = Color(0xFF402D00)
val TapeAmberContainerDark = Color(0xFF5C4200)
val OnTapeAmberContainerDark = Color(0xFFFFE0A0)
val NightBackground = Color(0xFF0B1416)
val NightSurface = Color(0xFF0E181A)
val NightInk = Color(0xFFDDE8E9)
val NightInkVariant = Color(0xFFA3B6B9)
val NightLowest = Color(0xFF121F22)
val NightLow = Color(0xFF152428)
val NightMid = Color(0xFF192B2F)
val NightHigh = Color(0xFF203338)
val NightHighest = Color(0xFF283D42)
val NightOutline = Color(0xFF6E8286)
val NightOutlineVariant = Color(0xFF2C4044)
val CrateRedDark = Color(0xFFFFB4A9)
val OnCrateRedDark = Color(0xFF690005)
val CrateRedContainerDark = Color(0xFF93000A)

/** Colours that carry stock meaning. They are not part of Material's scheme, so they live here. */
@Immutable
data class StockColors(
    val inStock: Color,
    val low: Color,
    val out: Color,
    // The home "shelf" card is dark ink in both themes so the bar colours stay legible.
    val heroBackground: Color,
    val heroContent: Color,
    val heroInStock: Color,
    val heroLow: Color,
    val heroOut: Color
)

val LightStockColors = StockColors(
    inStock = Color(0xFF2E7D52),
    low = Color(0xFFE0A100),
    out = Color(0xFFC23B2E),
    heroBackground = Color(0xFF0B3F4B),
    heroContent = Color(0xFFF1FAFC),
    heroInStock = Color(0xFF5FD08D),
    heroLow = Color(0xFFF2C24B),
    heroOut = Color(0xFFFF7F6E)
)

val DarkStockColors = StockColors(
    inStock = Color(0xFF6FCF97),
    low = Color(0xFFF2C24B),
    out = Color(0xFFFF8A7A),
    heroBackground = Color(0xFF123840),
    heroContent = Color(0xFFE6F5F8),
    heroInStock = Color(0xFF5FD08D),
    heroLow = Color(0xFFF2C24B),
    heroOut = Color(0xFFFF7F6E)
)
