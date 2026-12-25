package com.example.domain

/**
 * Authoritative product catalogue using exact prices supplied by Aditya Sweets & Namkeen.
 * Do NOT alter prices or invent prices for other products.
 */
object ProductCatalogue {

    val defaultProducts: List<Product> = listOf(
        // Hot Snacks
        Product(
            id = "samosa",
            nameEn = "Garma Garam Samosa",
            nameHi = "गरमा गरम समोसा",
            category = ProductCategory.HOT_SNACKS.name,
            pricingUnit = PricingUnit.PER_PIECE.name,
            pricePaise = 2000L, // ₹20 per piece
            descriptionEn = "Crispy flaky triangular pastry stuffed with spiced potatoes and peas, served fresh and hot.",
            descriptionHi = "मसालेदार आलू और मटर की भरावन से बना कुरकुरा, ताज़ा और गरमा गरम समोसा।",
            imageKey = "snacks_samosa",
            inStock = true,
            featured = true,
            bestSeller = true,
            sampleImage = true,
            sortOrder = 1L
        ),
        // Namkeen
        Product(
            id = "namakpare",
            nameEn = "Namakpare",
            nameHi = "नमकपारे",
            category = ProductCategory.NAMKEEN.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 20000L, // ₹200 per kg
            descriptionEn = "Golden crunchy diamond-cut savoury crackers seasoned with carom seeds and rock salt.",
            descriptionHi = "अजवाइन और हल्के नमक के साथ बने सुनहरे व कुरकुरे पारंपरिक नमकपारे।",
            imageKey = "snacks_samosa",
            inStock = true,
            featured = false,
            bestSeller = false,
            sampleImage = true,
            sortOrder = 2L
        ),
        Product(
            id = "mitthi_namkeen",
            nameEn = "Mitthi (Meethi Namkeen)",
            nameHi = "मीठी नमकीन (मिट्ठी)",
            category = ProductCategory.NAMKEEN.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 20000L, // ₹200 per kg
            descriptionEn = "Crisp lightly sweetened traditional tea-time snack with a delicate crunch.",
            descriptionHi = "चाय के साथ परोसने के लिए हल्की मीठी और कुरकुरी पारंपरिक मिट्ठी।",
            imageKey = "snacks_samosa",
            inStock = true,
            featured = false,
            bestSeller = false,
            sampleImage = true,
            sortOrder = 3L
        ),
        // Sweets
        Product(
            id = "kaju_katli",
            nameEn = "Kaju Katli",
            nameHi = "काजू कतली",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 98000L, // ₹980 per kg
            descriptionEn = "Silky diamond-cut cashew fudge crafted from premium cashews with a delicate finish.",
            descriptionHi = "उत्तम काजू से बनी मुलायम और स्वादिष्ट पारंपरिक काजू कतली।",
            imageKey = "sweets_kaju",
            inStock = true,
            featured = true,
            bestSeller = true,
            sampleImage = true,
            sortOrder = 4L
        ),
        Product(
            id = "kalakand",
            nameEn = "Kalakand",
            nameHi = "कलाकंद",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 52000L, // ₹520 per kg
            descriptionEn = "Moist granular milk sweet simmered slowly with cardamom and topped with nuts.",
            descriptionHi = "इलायची और दूध को धीमी आँच पर पकाकर बनाया गया दानेदार कलाकंद।",
            imageKey = "hero_mithai",
            inStock = true,
            featured = true,
            bestSeller = true,
            sampleImage = true,
            sortOrder = 5L
        ),
        Product(
            id = "milk_cake",
            nameEn = "Milk Cake",
            nameHi = "मिल्क केक",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 52000L, // ₹520 per kg
            descriptionEn = "Classic caramelized two-tone milk fudge with rich grainy texture.",
            descriptionHi = "दूध की भुनी हुई सोंधी खुशबू और दानेदार स्वाद वाला लाजवाब मिल्क केक।",
            imageKey = "sweets_kaju",
            inStock = true,
            featured = false,
            bestSeller = true,
            sampleImage = true,
            sortOrder = 6L
        ),
        Product(
            id = "rewari",
            nameEn = "Rewari",
            nameHi = "रेवड़ी",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 48000L, // ₹480 per kg
            descriptionEn = "Traditional crunchy sesame sweet coins prepared for festive warmth and flavour.",
            descriptionHi = "तिल और मिठास के संगम से बनी कुरकुरी व पारंपरिक रेवड़ी।",
            imageKey = "sweets_kaju",
            inStock = true,
            featured = false,
            bestSeller = false,
            sampleImage = true,
            sortOrder = 7L
        ),
        Product(
            id = "doda",
            nameEn = "Doda",
            nameHi = "डोडा बर्फी",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 48000L, // ₹480 per kg
            descriptionEn = "Rich roasted wheat and milk fudge studded with crunchy almonds and cashews.",
            descriptionHi = "दूध, घी और सूखे मेवों से भरपूर सोंधी व दानेदार डोडा बर्फी।",
            imageKey = "sweets_kaju",
            inStock = true,
            featured = false,
            bestSeller = false,
            sampleImage = true,
            sortOrder = 8L
        ),
        Product(
            id = "sada_barfi",
            nameEn = "Sada Barfi",
            nameHi = "सादा बर्फी",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 52000L, // ₹520 per kg
            descriptionEn = "Pure khoya milk barfi lightly scented with green cardamom — timeless classic.",
            descriptionHi = "शुद्ध खोया और हरी इलायची की खुशबू से सजी पारंपरिक सादा बर्फी।",
            imageKey = "sweets_kaju",
            inStock = true,
            featured = false,
            bestSeller = false,
            sampleImage = true,
            sortOrder = 9L
        ),
        Product(
            id = "peda",
            nameEn = "Peda",
            nameHi = "पेड़ा",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 44000L, // ₹440 per kg
            descriptionEn = "Soft melt-in-mouth milk pedas ideal for celebrations, prasad, and gifting.",
            descriptionHi = "पूजा, त्योहार और उपहार के लिए उत्तम मुलायम व स्वादिष्ट दूध पेड़ा।",
            imageKey = "sweets_kaju",
            inStock = true,
            featured = true,
            bestSeller = true,
            sampleImage = true,
            sortOrder = 10L
        ),
        Product(
            id = "gulab_jamun",
            nameEn = "Gulab Jamun",
            nameHi = "गुलाब जामुन",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 32000L, // ₹320 per kg
            descriptionEn = "Soft golden khoya dumplings soaked in fragrant warm cardamom sugar syrup.",
            descriptionHi = "इलायची की चाशनी में डूबे नरम, रसीले और सुनहरे गुलाब जामुन।",
            imageKey = "sweets_syrup",
            inStock = true,
            featured = true,
            bestSeller = true,
            sampleImage = true,
            sortOrder = 11L
        ),
        Product(
            id = "white_rasgulla",
            nameEn = "White Rasgulla",
            nameHi = "सफेद रसगुल्ला",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 28000L, // ₹280 per kg
            descriptionEn = "Light spongy chhena balls immersed in chilled clear sugar syrup.",
            descriptionHi = "ताज़े छेने से बने हल्के, स्पंजी और रसीले सफेद रसगुल्ले।",
            imageKey = "sweets_syrup",
            inStock = true,
            featured = false,
            bestSeller = false,
            sampleImage = true,
            sortOrder = 12L
        ),
        Product(
            id = "jalebi",
            nameEn = "Jalebi",
            nameHi = "जलेबी",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_KG.name,
            pricePaise = 20000L, // ₹200 per kg
            descriptionEn = "Crispy golden hand-spun spirals dipped in warm saffron-tinted syrup.",
            descriptionHi = "गरमा गरम चाशनी में डूबी सुनहरी, कुरकुरी और रसीली जलेबी।",
            imageKey = "sweets_syrup",
            inStock = true,
            featured = true,
            bestSeller = true,
            sampleImage = true,
            sortOrder = 13L
        ),
        Product(
            id = "rasmalai",
            nameEn = "Rasmalai",
            nameHi = "रसमलाई",
            category = ProductCategory.SWEETS.name,
            pricingUnit = PricingUnit.PER_PIECE.name,
            pricePaise = 4000L, // ₹40 per piece
            descriptionEn = "Delicate chhena patties soaked in chilled saffron-cardamom rabri with nuts.",
            descriptionHi = "केसर-इलायची और सूखे मेवों वाली ठंडी रबड़ी में डूबी मुलायम रसमलाई।",
            imageKey = "sweets_syrup",
            inStock = true,
            featured = true,
            bestSeller = true,
            sampleImage = true,
            sortOrder = 14L
        )
    )

    // Curated gift & festival ideas built purely from real product catalogue (no invented bundle prices!)
    val giftBoxIdeas: List<GiftBoxIdea> = listOf(
        GiftBoxIdea(
            id = "rakhi_box",
            titleEn = "Raksha Bandhan Gift Box",
            titleHi = "रक्षाबंधन गिफ्ट बॉक्स",
            subtitleEn = "Build with Kaju Katli, Peda & Kalakand at exact menu rates",
            subtitleHi = "काजू कतली, पेड़ा और कलाकंद से अपना बॉक्स चुनें",
            imageKey = "hero_mithai",
            includedProductIds = listOf("kaju_katli", "peda", "kalakand")
        ),
        GiftBoxIdea(
            id = "diwali_holi",
            titleEn = "Diwali & Holi Mixed Pack",
            titleHi = "दीवाली व होली मिक्स पैक",
            subtitleEn = "Combine sweets & crispy namkeen — priced strictly by weight",
            subtitleHi = "मिठाई और नमकीन का त्योहारी मेल — सही वजन अनुसार मूल्य",
            imageKey = "sweets_kaju",
            includedProductIds = listOf("milk_cake", "sada_barfi", "namakpare", "mitthi_namkeen")
        ),
        GiftBoxIdea(
            id = "custom_box",
            titleEn = "Custom Sweet Box",
            titleHi = "कस्टम मिठाई बॉक्स",
            subtitleEn = "Mix Gulab Jamun, Rasgulla, Jalebi & Rasmalai for family gatherings",
            subtitleHi = "गुलाब जामुन, रसगुल्ला, जलेबी और रसमलाई अपनी पसंद अनुसार जोड़ें",
            imageKey = "sweets_syrup",
            includedProductIds = listOf("gulab_jamun", "white_rasgulla", "jalebi", "rasmalai")
        )
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem(
            questionEn = "How is the price calculated for custom weights?",
            questionHi = "अलग-अलग वजन के लिए मूल्य की गणना कैसे होती है?",
            answerEn = "We use exact paise arithmetic with no rounding errors: Price = (Price per kg × Weight in grams) ÷ 1000. For example, 250g Kaju Katli at ₹980/kg is ₹245.",
            answerHi = "कीमत बिल्कुल सही सूत्र से निकाली जाती है: मूल्य = (प्रति किग्रा मूल्य × ग्राम में वजन) ÷ 1000। जैसे ₹980/किग्रा पर 250 ग्राम काजू कतली = ₹245।"
        ),
        FaqItem(
            questionEn = "Do I need an account to order?",
            questionHi = "क्या ऑर्डर करने के लिए लॉगिन ज़रूरी है?",
            answerEn = "No. You can browse the full menu and order directly on WhatsApp or by phone as a guest. Sign in with Google only if you want saved addresses, order history, or bulk enquiry tracking.",
            answerHi = "नहीं। आप बिना लॉगिन के पूरा मेन्यू देखकर व्हाट्सऐप या फ़ोन से ऑर्डर कर सकते हैं। पते सेव करने और ऑर्डर हिस्ट्री देखने के लिए Google से साइन-इन करें।"
        ),
        FaqItem(
            questionEn = "When are delivery or packaging charges added?",
            questionHi = "डिलीवरी या पैकेजिंग शुल्क कब जोड़ा जाता है?",
            answerEn = "Only when configured and enabled by the shopkeeper in the Admin settings. Self-pickup orders never incur a delivery charge.",
            answerHi = "केवल तभी जब दुकानदार द्वारा एडमिन सेटिंग्स में यह शुल्क चालू किया गया हो। स्वयं पिकअप ऑर्डर पर डिलीवरी शुल्क कभी नहीं लगता।"
        ),
        FaqItem(
            questionEn = "Is my WhatsApp or UPI order confirmed immediately?",
            questionHi = "क्या व्हाट्सऐप या यूपीआई ऑर्डर तुरंत कन्फर्म हो जाता है?",
            answerEn = "No. Submitting via WhatsApp or UPI creates a pending request. Confirmation and payment verification happen only after the shopkeeper reviews and accepts your order.",
            answerHi = "नहीं। व्हाट्सऐप या यूपीआई से भेजने पर ऑर्डर लंबित रहता है। दुकानदार द्वारा जाँच और स्वीकार करने के बाद ही पुष्टि मानी जाती है।"
        ),
        FaqItem(
            questionEn = "Can I place wedding or bulk festival orders?",
            questionHi = "क्या शादी या त्योहार के बड़े ऑर्डर दिए जा सकते हैं?",
            answerEn = "Yes! Open Profile → Bulk & Wedding Enquiry to share your event date, guest count, and sweet preferences with the shopkeeper.",
            answerHi = "हाँ! प्रोफ़ाइल → शादी और बल्क ऑर्डर पूछताछ से अपनी तारीख, मेहमानों की संख्या और पसंद भेजें।"
        )
    )
}
