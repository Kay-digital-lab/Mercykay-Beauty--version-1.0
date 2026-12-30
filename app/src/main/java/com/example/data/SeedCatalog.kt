package com.example.data

import kotlin.math.roundToLong

data class CartonInfo(
    val cartonPrice: Double,
    val unitsPerCarton: Int,
)

private val cartonInfoBacking = mutableMapOf<String, CartonInfo>()

fun cartonInfoForSku(sku: String): CartonInfo? {
    if (cartonInfoBacking.isEmpty()) PriceListSeedProducts
    return cartonInfoBacking[sku]
}

fun formatCartonCount(count: Int): String = if (count == 1) "1 carton" else "$count cartons"

private fun unitPrice(ctn: Long, ctns: Int): Double = (ctn.toDouble() / ctns.toDouble()).roundToLong().toDouble()

private fun pricedItem(
    sku: String,
    name: String,
    category: ProductCategory,
    inch: String,
    gramm: String,
    ctns: Int,
    ctn: Long,
    imageKey: String,
    variants: String = "Color 1|Color 1B|Color 2|Color 4|Color 27|Color 30|Color 99J",
    featured: Boolean = false,
): ProductEntity {
    cartonInfoBacking[sku] = CartonInfo(
        cartonPrice = ctn.toDouble(),
        unitsPerCarton = ctns,
    )
    val unit = unitPrice(ctn, ctns)
    val specParts = buildList {
        if (inch.isNotBlank()) add(inch)
        if (gramm.isNotBlank()) add("${gramm}g")
        add("$ctns/ctn")
    }.joinToString(" · ")
    return ProductEntity(
        sku = sku,
        name = name,
        subtitle = specParts,
        description = "$name — Length: ${inch.ifBlank { "Standard" }}, Weight: ${if (gramm.isNotBlank()) "${gramm}g" else "Standard"}. Price calculated from ₦$ctn ÷ $ctns. Available in popular shades.",
        category = category.name,
        price = unit,
        rating = 4.9f,
        reviewCount = 85 + (sku.hashCode().and(0x7F)),
        imageKey = imageKey,
        variantsCsv = variants,
        inStock = true,
        isFeatured = featured,
    )
}

val PriceListSeedProducts: List<ProductEntity> = listOf(
    // ========================
    // REGULAR (1–13)
    // ========================
    pricedItem("REG-01", "Biggie (Naomi)", ProductCategory.REGULAR, "75\"", "300", 40, 126_000, "super_braid"),
    pricedItem("REG-02", "Etobi (Naomi)", ProductCategory.REGULAR, "100\"", "480", 25, 121_250, "ultra_braid"),
    pricedItem("REG-03", "Rich Braid", ProductCategory.REGULAR, "82\"", "230", 25, 97_500, "wow_braid", featured = true),
    pricedItem("REG-04", "Lux Braid", ProductCategory.REGULAR, "85\"", "250", 25, 93_750, "lagos_braid"),
    pricedItem("REG-05", "Ruwa Braid Rich", ProductCategory.REGULAR, "82\"", "230", 25, 90_000, "wow_braid"),
    pricedItem("REG-06", "Super Braid", ProductCategory.REGULAR, "100\"", "330", 15, 82_500, "super_braid", featured = true),
    pricedItem("REG-07", "Ultra Braid", ProductCategory.REGULAR, "82\"", "165", 70, 199_500, "ultra_braid", featured = true),
    pricedItem("REG-08", "Glossy Braid", ProductCategory.REGULAR, "82\"", "230", 25, 67_500, "lagos_braid"),
    pricedItem("REG-09", "Gem Braid", ProductCategory.REGULAR, "82\"", "230", 25, 87_500, "super_braid"),
    pricedItem("REG-10", "Triple Braid", ProductCategory.REGULAR, "75\"", "360", 20, 98_000, "ultra_braid"),
    pricedItem("REG-11", "4X Happy Braid", ProductCategory.REGULAR, "50\"", "360", 15, 67_500, "wow_braid"),
    pricedItem("REG-12", "X-Pop", ProductCategory.REGULAR, "82\"", "400", 20, 63_000, "super_braid"),
    pricedItem("REG-13", "Zuma Braid", ProductCategory.REGULAR, "100\"", "200", 50, 137_500, "lagos_braid"),

    // ========================
    // PRE-STRETCHED (14–32)
    // ========================
    pricedItem("PRE-14", "2X Pre-Stretched Braid 50\"", ProductCategory.PRE_STRETCHED, "50\"", "160", 60, 135_000, "ultra_braid"),
    pricedItem("PRE-15", "2X Pre-Stretched Braid 40\"", ProductCategory.PRE_STRETCHED, "40\"", "160", 50, 107_500, "ultra_braid"),
    pricedItem("PRE-16", "2X Pre-Stretched Braid 60\"", ProductCategory.PRE_STRETCHED, "60\"", "160", 70, 172_500, "ultra_braid"),
    pricedItem("PRE-17", "2X Pre-Stretched Braid 46\"", ProductCategory.PRE_STRETCHED, "46\"", "160", 60, 171_000, "ultra_braid"),
    pricedItem("PRE-18", "3X Cozy Braid", ProductCategory.PRE_STRETCHED, "48\"", "180", 50, 160_000, "lagos_braid"),
    pricedItem("PRE-19", "3X Pre-Stretched Braid 40\"", ProductCategory.PRE_STRETCHED, "40\"", "240", 40, 130_000, "ultra_braid"),
    pricedItem("PRE-20", "3X Pre-Stretched Braid 50\"", ProductCategory.PRE_STRETCHED, "50\"", "240", 40, 136_000, "ultra_braid"),
    pricedItem("PRE-21", "3X Pre-Stretched Braid 60\"", ProductCategory.PRE_STRETCHED, "60\"", "240", 50, 167_500, "ultra_braid"),
    pricedItem("PRE-22", "7X Pre-Stretched Braid 52\"", ProductCategory.PRE_STRETCHED, "52\"", "455", 20, 126_000, "ultra_braid", featured = true),
    pricedItem("PRE-23", "7X Pre-Stretched Braid 64\"", ProductCategory.PRE_STRETCHED, "64\"", "455", 20, 128_000, "ultra_braid", featured = true),
    pricedItem("PRE-24", "7X Pre-Stretched Braid 72\"", ProductCategory.PRE_STRETCHED, "72\"", "455", 15, 102_000, "ultra_braid", featured = true),
    pricedItem("PRE-25", "8X Multi Stretched 52\"58\"64\"", ProductCategory.PRE_STRETCHED, "52\"-58\"-64\"", "460", 20, 95_000, "wow_braid"),
    pricedItem("PRE-26", "10X Pre-Stretched Braid 68\"", ProductCategory.PRE_STRETCHED, "68\"", "460", 15, 90_000, "ultra_braid", featured = true),
    pricedItem("PRE-27", "Double (Naomi)", ProductCategory.PRE_STRETCHED, "50\"", "300", 20, 50_000, "super_braid"),
    pricedItem("PRE-28", "EZ Knotless Braid", ProductCategory.PRE_STRETCHED, "65\"", "200", 40, 126_000, "lagos_braid", featured = true),
    pricedItem("PRE-29", "3x Ruwa Pre-Stretched Braid", ProductCategory.PRE_STRETCHED, "60\"", "240", 30, 124_500, "wow_braid"),
    pricedItem("PRE-30", "Agege Braid", ProductCategory.PRE_STRETCHED, "48\"", "170", 30, 58_500, "super_braid"),
    pricedItem("PRE-31", "Lagos Braid", ProductCategory.PRE_STRETCHED, "42\",46\"", "170", 30, 67_500, "lagos_braid", featured = true),
    pricedItem("PRE-32", "Lagos Mega Braid 60\"", ProductCategory.PRE_STRETCHED, "60\"", "360", 20, 101_000, "lagos_braid", featured = true),

    // ========================
    // SPECIAL BRAID (32–67)
    // ========================
    pricedItem("SPC-32", "Amanda", ProductCategory.SPECIAL_BRAID, "30\"", "210", 20, 70_000, "french_curl"),
    pricedItem("SPC-33", "Bouncy Kinky", ProductCategory.SPECIAL_BRAID, "60\"", "180", 20, 87_000, "kinky_twist"),
    pricedItem("SPC-34", "Bahama Locs", ProductCategory.SPECIAL_BRAID, "60\"", "240", 25, 125_000, "butterfly_locs"),
    pricedItem("SPC-35", "Bahama Curls", ProductCategory.SPECIAL_BRAID, "72\"", "345", 20, 134_000, "water_curl"),
    pricedItem("SPC-36", "Caribbean Locs", ProductCategory.SPECIAL_BRAID, "80\"", "400", 20, 135_000, "butterfly_locs"),
    pricedItem("SPC-37", "Ceres", ProductCategory.SPECIAL_BRAID, "60\"", "100", 30, 96_000, "water_curl"),
    pricedItem("SPC-38", "Ceres Extra", ProductCategory.SPECIAL_BRAID, "60\"", "180", 20, 80_000, "water_curl"),
    pricedItem("SPC-39", "Soft Twist", ProductCategory.SPECIAL_BRAID, "70\"", "120", 25, 90_000, "kinky_twist"),
    pricedItem("SPC-40", "Soft Locs", ProductCategory.SPECIAL_BRAID, "48\"", "400", 20, 164_000, "butterfly_locs", featured = true),
    pricedItem("SPC-41", "Classic Locs", ProductCategory.SPECIAL_BRAID, "60\"", "400", 20, 151_000, "butterfly_locs"),
    pricedItem("SPC-42", "Curly", ProductCategory.SPECIAL_BRAID, "40\"", "150", 40, 118_000, "funky_curl"),
    pricedItem("SPC-43", "Curly Piece", ProductCategory.SPECIAL_BRAID, "18\"", "75", 60, 72_000, "funky_curl"),
    pricedItem("SPC-44", "4X Passion Twist", ProductCategory.SPECIAL_BRAID, "64\"", "240", 30, 76_800, "water_curl"),
    pricedItem("SPC-45", "12X Curly Body", ProductCategory.SPECIAL_BRAID, "54\"", "300", 15, 91_500, "body_wave"),
    pricedItem("SPC-46", "8X Curly Braid", ProductCategory.SPECIAL_BRAID, "60\"", "320", 20, 133_000, "french_curl"),
    pricedItem("SPC-47", "Jamaican Locs", ProductCategory.SPECIAL_BRAID, "48\"", "400", 20, 80_000, "butterfly_locs"),
    pricedItem("SPC-48", "Juno", ProductCategory.SPECIAL_BRAID, "40\"", "90", 40, 82_000, "french_curl"),
    pricedItem("SPC-49", "Kingky", ProductCategory.SPECIAL_BRAID, "53\"", "100", 20, 75_000, "kinky_twist"),
    pricedItem("SPC-50", "Macaroni", ProductCategory.SPECIAL_BRAID, "18\"", "360", 20, 111_000, "funky_curl"),
    pricedItem("SPC-51", "Mento", ProductCategory.SPECIAL_BRAID, "48\"", "300", 20, 95_000, "water_curl"),
    pricedItem("SPC-52", "Mini Reggae", ProductCategory.SPECIAL_BRAID, "24\"", "140", 25, 19_000, "kinky_twist"),
    pricedItem("SPC-53", "Multi", ProductCategory.SPECIAL_BRAID, "55\"", "85", 20, 36_000, "wow_braid"),
    pricedItem("SPC-54", "Boom", ProductCategory.SPECIAL_BRAID, "36\"", "150", 30, 60_000, "super_braid"),
    pricedItem("SPC-55", "Reggae", ProductCategory.SPECIAL_BRAID, "36\"", "200", 30, 33_300, "kinky_twist"),
    pricedItem("SPC-56", "Reggae Max", ProductCategory.SPECIAL_BRAID, "48\"", "350", 20, 80_000, "kinky_twist"),
    pricedItem("SPC-57", "Nike", ProductCategory.SPECIAL_BRAID, "45\",55\"", "165", 50, 140_000, "lagos_braid"),
    pricedItem("SPC-58", "Luna", ProductCategory.SPECIAL_BRAID, "50\",57\"", "150", 40, 50_000, "wow_braid"),
    pricedItem("SPC-59", "Tike", ProductCategory.SPECIAL_BRAID, "52\"", "150", 40, 108_000, "water_curl"),
    pricedItem("SPC-60", "Goddess Locs", ProductCategory.SPECIAL_BRAID, "50\"", "230", 25, 70_750, "butterfly_locs"),
    pricedItem("SPC-61", "Double Ponytail", ProductCategory.SPECIAL_BRAID, "40\",44\"", "90", 40, 96_000, "bone_straight"),
    pricedItem("SPC-62", "Boho Curl", ProductCategory.SPECIAL_BRAID, "50\"", "240", 40, 138_800, "french_curl"),
    pricedItem("SPC-63", "Boho Water Curl", ProductCategory.SPECIAL_BRAID, "40\"", "120", 30, 124_500, "water_curl", featured = true),
    pricedItem("SPC-64", "Boho Deep Waves", ProductCategory.SPECIAL_BRAID, "60\"", "120", 20, 83_000, "water_curl"),
    pricedItem("SPC-65", "X-Passion Twist", ProductCategory.SPECIAL_BRAID, "60\"", "240", 20, 132_000, "water_curl"),
    pricedItem("SPC-66", "Locstar", ProductCategory.SPECIAL_BRAID, "60\"", "400", 20, 138_000, "butterfly_locs"),
    pricedItem("SPC-67", "Peal Locs", ProductCategory.SPECIAL_BRAID, "40\"", "120", 40, 86_800, "butterfly_locs"),

    // ========================
    // PIPE (1–17)
    // ========================
    pricedItem("PIP-01", "4 Flowers", ProductCategory.PIPE, "4 1/2\", 5 1/2\", 6 1/2\"", "148", 30, 94_500, "body_wave"),
    pricedItem("PIP-02", "Bounce", ProductCategory.PIPE, "20\"", "160", 30, 100_500, "body_wave"),
    pricedItem("PIP-03", "Daniela", ProductCategory.PIPE, "15\"", "150", 30, 94_500, "body_wave"),
    pricedItem("PIP-04", "Daniela 2X", ProductCategory.PIPE, "15\"", "240", 15, 69_750, "body_wave"),
    pricedItem("PIP-05", "Diamond", ProductCategory.PIPE, "8\",14\",16\",18\"", "170", 25, 67_500, "bone_straight"),
    pricedItem("PIP-06", "Mini Mireille", ProductCategory.PIPE, "12\"", "140", 35, 91_000, "bone_straight"),
    pricedItem("PIP-07", "Natural", ProductCategory.PIPE, "11\"", "150", 35, 115_500, "bone_straight"),
    pricedItem("PIP-08", "Natural Yaki", ProductCategory.PIPE, "22\"", "275", 25, 117_500, "bone_straight"),
    pricedItem("PIP-09", "Razor Cut", ProductCategory.PIPE, "2 1/2\",3\",5\"", "100", 35, 80_500, "bone_straight"),
    pricedItem("PIP-10", "Ring Bob", ProductCategory.PIPE, "8\",10\",12\"", "", 15, 69_000, "bone_straight"),
    pricedItem("PIP-11", "Schary", ProductCategory.PIPE, "7\", 7 1/2\"", "150", 30, 97_000, "body_wave"),
    pricedItem("PIP-12", "Super Mireille", ProductCategory.PIPE, "16\"", "160", 25, 85_500, "bone_straight"),
    pricedItem("PIP-13", "Yaki Flip", ProductCategory.PIPE, "16\"", "120", 50, 123_000, "body_wave"),
    pricedItem("PIP-14", "Annie Curl", ProductCategory.PIPE, "12\"", "120", 20, 57_000, "french_curl"),
    pricedItem("PIP-15", "Active", ProductCategory.PIPE, "20 1/2\"", "210", 20, 95_000, "body_wave"),
    pricedItem("PIP-16", "Bohemian Wave", ProductCategory.PIPE, "18\"", "210", 25, 67_250, "water_curl"),
    pricedItem("PIP-17", "Cha Cha", ProductCategory.PIPE, "16\"", "100", 20, 65_000, "funky_curl"),

    // ========================
    // WET (18–23)
    // ========================
    pricedItem("WET-18", "Diva", ProductCategory.WET, "7 1/2\"", "120", 30, 118_500, "water_curl"),
    pricedItem("WET-19", "Forever", ProductCategory.WET, "17\"", "140", 30, 102_000, "water_curl"),
    pricedItem("WET-20", "Funky", ProductCategory.WET, "8 1/2\"", "75", 20, 58_000, "funky_curl", featured = true),
    pricedItem("WET-21", "Generous", ProductCategory.WET, "11 1/2\"", "140", 30, 99_000, "body_wave"),
    pricedItem("WET-22", "Rose Deep", ProductCategory.WET, "16\"", "120", 40, 110_000, "water_curl"),
    pricedItem("WET-23", "Vogue Curl", ProductCategory.WET, "11\"", "120", 25, 80_000, "french_curl"),
)
