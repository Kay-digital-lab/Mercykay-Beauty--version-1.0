package com.example.data

private fun quoteOnlyItem(
    sku: String,
    name: String,
    subtitle: String,
    description: String,
    category: ProductCategory,
    imageKey: String,
    variants: String = "Color 1|Color 1B|Color 2|Color 4|Color 27|Color 30",
): ProductEntity = ProductEntity(
    sku = sku,
    name = name,
    subtitle = subtitle,
    description = description,
    category = category.name,
    price = 0.0,
    rating = 4.9f,
    reviewCount = 140 + (sku.hashCode().and(0x3F)),
    imageKey = imageKey,
    variantsCsv = variants,
    inStock = true,
    isFeatured = false,
)

val LushAndBeautyExtraProducts: List<ProductEntity> = listOf(
    quoteOnlyItem("LSH-SUP", "Lush Hair Super Braid", "Lush Hair · Tangle-free hot-water set", "Original Lush Hair Super Braid crafted for neat, itch-free, long-lasting braids. Ask for current price on WhatsApp.", ProductCategory.LUSH, "super_braid"),
    quoteOnlyItem("LSH-LGS", "Lush Hair Lasgidi Braid", "Lush Hair · Pre-stretched silky pack", "Soft, pre-stretched Lush Lasgidi Braid for neat knotless and sleek all-back styles. Ask for current price on WhatsApp.", ProductCategory.LUSH, "lagos_braid"),
    quoteOnlyItem("LSH-10X", "Lush Supreme Braid 10X", "Lush Hair · Giant 10-bundle pack", "Ultra-value 10X mega braiding bundle from Lush Hair. Ask for current price on WhatsApp.", ProductCategory.LUSH, "ultra_braid"),
    quoteOnlyItem("LSH-WOW", "Lush Hair Wow Braid", "Lush Hair · Heavy full-volume braid", "Full-volume Lush Wow Braid with smooth glossy sheen. Ask for current price on WhatsApp.", ProductCategory.LUSH, "wow_braid"),
    quoteOnlyItem("LSH-NJB", "Lush Hair Naija Braid", "Lush Hair · Everyday salon pack", "Everyday Naija Braid loved for Ghana weaving, cornrows, and kids styles. Ask for current price on WhatsApp.", ProductCategory.LUSH, "super_braid"),
    quoteOnlyItem("LSH-ZRI", "Lush Hair Zari Braid (86\")", "Lush Hair · Extra-long 86-inch", "Dramatic extra-long 86-inch Zari braiding pack. Ask for current price on WhatsApp.", ProductCategory.LUSH, "ultra_braid"),
    quoteOnlyItem("LSH-BTF", "Lush Hair Butterfly Locs", "Lush Hair · Pre-looped distressed locs", "Lightweight pre-looped bohemian Butterfly Locs. Ask for current price on WhatsApp.", ProductCategory.LUSH, "butterfly_locs"),
    quoteOnlyItem("LSH-KNK", "Lush Crochet Kinky Twist", "Lush Hair · Pre-looped afro twist", "Soft crochet kinky twist extension for fast protective installs. Ask for current price on WhatsApp.", ProductCategory.LUSH, "kinky_twist"),
    quoteOnlyItem("LSH-FRC", "Lush Nova French Curls", "Lush Nova · Glossy spiral curls", "Silky, tangle-free Lush Nova French Curls. Ask for current price on WhatsApp.", ProductCategory.LUSH, "french_curl"),
    quoteOnlyItem("LSH-BST", "Lush Nova Bone Straight", "Lush Nova · Mirror-sleek bundle", "Sleek bone-straight weave bundle with soft glossy finish. Ask for current price on WhatsApp.", ProductCategory.LUSH, "bone_straight", "16 inch (1B)|20 inch (1B)|24 inch (1B)"),
    quoteOnlyItem("LSH-MNS", "Lush Mentholated Shampoo", "Lush Care · Cooling scalp wash", "Refreshing menthol scalp wash that cools tight braids. Ask for current price on WhatsApp.", ProductCategory.LUSH, "shampoo", "250ml|500ml"),
    quoteOnlyItem("LSH-IHO", "Lush Indian Herb Growth Oil", "Lush Care · Herbal edge & scalp oil", "Botanical oil blend for follicles, edges, and glossy sheen. Ask for current price on WhatsApp.", ProductCategory.LUSH, "hair_oil", "60ml|120ml"),
    quoteOnlyItem("BTY-DRY", "Ionic Matte Hair Dryer", "1800W salon dryer · Champagne", "Lightweight negative-ion fast dryer. Ask for current price on WhatsApp.", ProductCategory.BEAUTY, "dryer", "Champagne|Warm Ivory"),
    quoteOnlyItem("BTY-BRS", "Beechwood Brush & Silk Set", "Paddle brush + silk scrunchie", "Gentle detangling wooden pin brush and silk scrunchie set. Ask for current price on WhatsApp.", ProductCategory.BEAUTY, "brush", "Blush Pink|Cream|Sage"),
    quoteOnlyItem("BTY-LIP", "Velvet Satin Lipstick", "Hydrating rose pigment · Shea & jojoba", "Creamy matte-satin lipstick with rich buildable color. Ask for current price on WhatsApp.", ProductCategory.BEAUTY, "lipstick", "Terracotta Rose|Nude Fig|Berry Wine"),
    quoteOnlyItem("BTY-FND", "Luminous Silk Foundation", "Medium breathable glow · SPF 20", "Serum-infused natural finish foundation. Ask for current price on WhatsApp.", ProductCategory.BEAUTY, "foundation", "Rich Cocoa|Golden Tan|Warm Honey|Deep Espresso"),
)

val DefaultSeedProducts: List<ProductEntity> = PriceListSeedProducts + LushAndBeautyExtraProducts
