package com.example.data.repository

import com.example.data.model.Product
import kotlin.math.min

object SearchEngine {

  // Comprehensive dictionary of Hindi transliterations, colloquial Indian terms, regional synonyms & common typos
  private val synonymDictionary: Map<String, List<String>> = mapOf(
    // Sabzi & Fruits - Potato variations
    "potato" to listOf("potato", "potatoes", "aloo", "alu", "aalu", "aalo", "aluu", "allu", "batata", "pahadi aloo"),
    "potatoes" to listOf("potato", "aloo", "alu", "aalu", "aalo", "aluu", "batata"),
    "poato" to listOf("potato", "potatoes", "aloo", "alu", "aalu", "aalo", "aluu", "batata"),
    "potaato" to listOf("potato", "aloo", "alu", "aalu", "aalo", "aluu", "batata"),
    "potatos" to listOf("potato", "aloo", "alu", "aalu", "aalo", "aluu", "batata"),
    "patata" to listOf("potato", "aloo", "alu", "aalu", "aalo", "aluu", "batata"),
    "aluu" to listOf("potato", "potatoes", "aloo", "alu", "aalu", "aalo", "batata", "pahadi aloo"),
    "aalo" to listOf("potato", "potatoes", "aloo", "alu", "aalu", "aluu", "batata", "pahadi aloo"),
    "aalu" to listOf("potato", "potatoes", "aloo", "alu", "aalo", "aluu", "batata", "pahadi aloo"),
    "alu" to listOf("potato", "potatoes", "aloo", "aalu", "aalo", "aluu", "batata", "pahadi aloo"),
    "aloo" to listOf("potato", "potatoes", "alu", "aalu", "aalo", "aluu", "batata", "pahadi aloo"),
    "allu" to listOf("potato", "potatoes", "aloo", "alu", "aalu", "aalo", "aluu", "batata"),
    "batata" to listOf("potato", "potatoes", "aloo", "alu", "aalu", "aalo", "aluu", "pahadi aloo"),
    "batate" to listOf("potato", "potatoes", "aloo", "batata"),

    // Tomato variations
    "tomato" to listOf("tomato", "tomatoes", "tamatar", "tamater", "tamatr", "tamataar", "lal tamatar"),
    "tomatoes" to listOf("tomato", "tamatar", "tamater", "lal tamatar"),
    "tomto" to listOf("tomato", "tomatoes", "tamatar", "tamater"),
    "tamato" to listOf("tomato", "tomatoes", "tamatar", "tamater"),
    "tomat" to listOf("tomato", "tomatoes", "tamatar"),
    "tamatar" to listOf("tomato", "tomatoes", "tamater", "lal tamatar"),
    "tamater" to listOf("tomato", "tomatoes", "tamatar"),
    "tamatr" to listOf("tomato", "tomatoes", "tamatar"),
    "tamataar" to listOf("tomato", "tomatoes", "tamatar"),

    // Onion variations
    "onion" to listOf("onion", "onions", "pyaz", "pyaaz", "piyaz", "kanda", "dungri", "lal pyaz"),
    "onions" to listOf("onion", "pyaz", "pyaaz", "kanda"),
    "onon" to listOf("onion", "onions", "pyaz", "kanda"),
    "oinon" to listOf("onion", "onions", "pyaz", "kanda"),
    "pyaz" to listOf("onion", "onions", "pyaaz", "kanda", "lal pyaz"),
    "pyaaz" to listOf("onion", "onions", "pyaz", "kanda"),
    "piyaz" to listOf("onion", "onions", "pyaz", "kanda"),
    "kanda" to listOf("onion", "onions", "pyaz", "pyaaz"),
    "dungri" to listOf("onion", "pyaz"),

    // Ginger variations
    "ginger" to listOf("ginger", "adrak", "adrakh", "aadi", "adrak roots"),
    "gingr" to listOf("ginger", "adrak"),
    "adrak" to listOf("ginger", "adrakh", "adrak roots"),
    "adrakh" to listOf("ginger", "adrak"),
    "aadi" to listOf("ginger", "adrak"),

    // Garlic variations
    "garlic" to listOf("garlic", "lahsun", "lehsun", "lasun", "lassan", "lahsan", "lahsun bulbs"),
    "garlik" to listOf("garlic", "lahsun", "lehsun"),
    "lahsun" to listOf("garlic", "lehsun", "lasun", "lahsun bulbs"),
    "lehsun" to listOf("garlic", "lahsun", "lasun"),
    "lasun" to listOf("garlic", "lahsun", "lehsun"),
    "lassan" to listOf("garlic", "lahsun"),

    // Coriander variations
    "coriander" to listOf("coriander", "dhaniya", "dhania", "kothmir", "hara dhaniya"),
    "dhaniya" to listOf("coriander", "dhania", "kothmir", "hara dhaniya"),
    "dhania" to listOf("coriander", "dhaniya", "kothmir"),
    "kothmir" to listOf("coriander", "dhaniya"),
    "cilantro" to listOf("coriander", "dhaniya"),

    // Chilli & Capsicum
    "chilli" to listOf("chilli", "chillies", "mirch", "mirchi", "hari mirch", "capsicum", "shimla mirch"),
    "chillies" to listOf("chilli", "mirch", "mirchi"),
    "chili" to listOf("chilli", "mirch", "mirchi"),
    "mirch" to listOf("chilli", "chillies", "capsicum", "shimla mirch", "hari mirch"),
    "mirchi" to listOf("chilli", "chillies", "capsicum", "hari mirch"),
    "capsicum" to listOf("shimla mirch", "bell pepper", "green capsicum"),
    "shimla mirch" to listOf("capsicum", "bell pepper", "mirch"),

    // Banana & Apple & Fruits
    "banana" to listOf("banana", "bananas", "kela", "kele", "kelaa", "robusta kela"),
    "bananas" to listOf("banana", "kela", "kele"),
    "kela" to listOf("banana", "bananas", "kele", "robusta kela"),
    "kele" to listOf("banana", "bananas", "kela"),
    "apple" to listOf("apple", "apples", "seb", "saeb", "royal delicious"),
    "apples" to listOf("apple", "seb", "saeb"),
    "seb" to listOf("apple", "apples", "saeb"),
    "saeb" to listOf("apple", "apples"),
    "gobi" to listOf("cauliflower", "phool gobi", "gobhi"),
    "gobhi" to listOf("cauliflower", "phool gobi"),
    "cauliflower" to listOf("gobi", "gobhi", "phool gobi"),
    "kheera" to listOf("cucumber", "desi kheera", "khira", "kakdi"),
    "khira" to listOf("cucumber", "kheera"),
    "kakdi" to listOf("cucumber", "kheera"),
    "cucumber" to listOf("kheera", "khira", "kakdi"),
    "nimbu" to listOf("lemon", "lemons", "neembu", "limbu"),
    "lemon" to listOf("nimbu", "lemons", "neembu"),
    "lemons" to listOf("nimbu", "lemon"),
    "orange" to listOf("orange", "oranges", "santra", "narangi"),
    "santra" to listOf("orange", "oranges"),
    "watermelon" to listOf("watermelon", "tarbooj", "tarbuj"),
    "tarbooj" to listOf("watermelon", "tarbuj"),
    "mango" to listOf("mango", "mangoes", "aam", "alphonso"),
    "aam" to listOf("mango", "alphonso"),
    "palak" to listOf("spinach", "palak leaves", "saag"),
    "spinach" to listOf("palak", "palak leaves", "saag"),

    // Dairy Essentials
    "milk" to listOf("milk", "doodh", "dudh", "amul", "toned milk", "full cream milk", "cow milk"),
    "doodh" to listOf("milk", "dudh", "amul", "taaza", "toned milk", "full cream"),
    "dudh" to listOf("milk", "doodh"),
    "curd" to listOf("curd", "dahi", "dahee", "yogurt", "classic curd"),
    "dahi" to listOf("curd", "dahee", "yogurt", "classic curd"),
    "paneer" to listOf("paneer", "panir", "cottage cheese", "malai paneer"),
    "panir" to listOf("paneer", "cottage cheese"),
    "butter" to listOf("butter", "makhan", "makkhan", "amul butter"),
    "makhan" to listOf("butter", "makkhan", "amul butter"),
    "ghee" to listOf("ghee", "ghi", "desi ghee", "cow ghee"),
    "egg" to listOf("egg", "eggs", "anda", "ande", "white eggs"),
    "eggs" to listOf("egg", "anda", "ande"),
    "anda" to listOf("egg", "eggs", "ande"),
    "ande" to listOf("egg", "eggs", "anda"),
    "bread" to listOf("bread", "pav", "wheat bread", "multigrain bread", "loaf"),
    "chaas" to listOf("buttermilk", "chaas", "tadka chaas", "lassi"),

    // Grocery staples (Atta, Rice, Dal, Spices, Oil)
    "atta" to listOf("flour", "atta", "aata", "wheat flour", "chakki atta", "aashirvaad"),
    "aata" to listOf("atta", "flour"),
    "rice" to listOf("rice", "chawal", "basmati", "india gate"),
    "chawal" to listOf("rice", "basmati"),
    "oil" to listOf("oil", "tel", "mustard oil", "sunflower oil"),
    "tel" to listOf("oil", "mustard oil"),
    "dal" to listOf("dal", "daal", "pulses", "toor", "toor dal", "moong", "chana", "rajma"),
    "daal" to listOf("dal", "toor dal", "pulses"),
    "salt" to listOf("salt", "namak", "tata salt"),
    "namak" to listOf("salt", "tata salt"),

    // Snacks & Beverages
    "chai" to listOf("tea", "chai", "chaai", "tata tea", "red label"),
    "tea" to listOf("chai", "tata tea", "red label"),
    "coffee" to listOf("coffee", "nescafe", "bru"),
    "chips" to listOf("chips", "lay's", "lays", "namkeen", "crisps"),
    "lays" to listOf("chips", "lay's"),
    "namkeen" to listOf("namkeen", "bhujia", "kurkure", "chips"),
    "bhujia" to listOf("namkeen", "haldiram"),
    "maggi" to listOf("maggi", "maggie", "noodles", "instant noodles"),
    "maggie" to listOf("maggi", "noodles"),
    "noodles" to listOf("maggi", "maggie", "noodles"),
    "chocolate" to listOf("chocolate", "dairy milk", "cadbury", "kitkat"),
    "choclate" to listOf("chocolate", "dairy milk"),
    "coke" to listOf("cold drink", "thums up", "sprite", "soda"),
    "cold drink" to listOf("thums up", "sprite", "coke"),

    // Medical, Pharmacy & First Aid
    "dawa" to listOf("pharmacy", "medicine", "paracetamol", "crocin", "bandage", "first aid"),
    "dawai" to listOf("pharmacy", "medicine", "paracetamol", "crocin", "first aid"),
    "medicine" to listOf("dawa", "dawai", "pharmacy", "paracetamol", "crocin", "bandage", "first aid"),
    "crocin" to listOf("paracetamol", "crocin", "fever", "pain relief"),
    "paracetamol" to listOf("crocin", "paracetamol", "fever", "calpol"),
    "fever" to listOf("paracetamol", "crocin", "thermometer"),
    "headache" to listOf("paracetamol", "crocin", "vicks"),
    "bandage" to listOf("bandage", "bandaid", "first aid", "dettol"),
    "bandaid" to listOf("bandage", "first aid"),
    "thermometer" to listOf("thermometer", "digital thermometer", "fever"),

    // Electronics & Hardware
    "charger" to listOf("charger", "cable", "type-c", "type c", "fast charging", "adapter"),
    "cable" to listOf("cable", "type-c", "type c", "usb-c", "wire", "charging cable"),
    "wire" to listOf("cable", "charger"),
    "type c" to listOf("cable", "type-c", "charger"),
    "type-c" to listOf("cable", "usb-c", "fast charging cable"),
    "battery" to listOf("battery", "duracell", "cell", "aa battery", "aaa battery"),
    "cell" to listOf("battery", "duracell"),
    "earphone" to listOf("earphones", "earbuds", "tws", "headphones"),
    "earphones" to listOf("earbuds", "tws", "earphone"),
    "torch" to listOf("flashlight", "torch", "emergency light")
  )

  /**
   * Performs fuzzy, typo-tolerant, transliterated, and synonym-aware search.
   * Guarantees that users searching "poato", "aluu", "aalo", "batata" find Potato,
   * and that there is NEVER a completely empty dead-end result!
   */
  fun searchProducts(products: List<Product>, rawQuery: String): List<Product> {
    val query = rawQuery.trim().lowercase()
    if (query.isBlank()) return products

    // 1. Collect all query tokens and synonym expansions
    val expandedTerms = mutableSetOf(query)
    
    // Direct synonym lookup
    synonymDictionary[query]?.let { expandedTerms.addAll(it.map { s -> s.lowercase() }) }

    // Multi-word token lookups
    val queryTokens = query.split(Regex("[\\s,.-]+")).filter { it.isNotBlank() }
    for (token in queryTokens) {
      expandedTerms.add(token)
      synonymDictionary[token]?.let { expandedTerms.addAll(it.map { s -> s.lowercase() }) }

      // Check if token has an edit distance <= 2 with any known dictionary key (e.g. "poato" -> "potato")
      if (token.length >= 4) {
        for ((dictKey, synonyms) in synonymDictionary) {
          if (levenshteinDistance(token, dictKey) <= 2) {
            expandedTerms.add(dictKey)
            expandedTerms.addAll(synonyms.map { s -> s.lowercase() })
          }
        }
      }
    }

    // 2. Score every product against the query & expansions
    val scoredProducts = products.mapNotNull { product ->
      val score = calculateMatchScore(product, query, queryTokens, expandedTerms)
      if (score > 0) Pair(product, score) else null
    }.sortedByDescending { it.second }
      .map { it.first }

    // 3. Fallback: "THERE SHOULD NOTHING THERE AS NO RESULT FOUND"
    // If strict scoring found nothing, find the closest fuzzy products or top favorites so user always sees relevant items!
    if (scoredProducts.isEmpty()) {
      val fuzzyFallbacks = products.map { product ->
        val nameLower = product.name.lowercase()
        // Minimum distance between query and any word in product name or category
        val nameWords = nameLower.split(Regex("[\\s,.-]+")).filter { it.isNotBlank() }
        val minDistance = nameWords.minOfOrNull { word -> levenshteinDistance(query, word) } ?: 99
        val categoryDistance = levenshteinDistance(query, product.category.lowercase().take(query.length))
        val bestDistance = min(minDistance, categoryDistance)
        Pair(product, bestDistance)
      }.sortedBy { it.second }

      val closeMatches = fuzzyFallbacks.filter { it.second <= 4 }.map { it.first }
      return if (closeMatches.isNotEmpty()) {
        closeMatches.take(8)
      } else {
        // Return top in-stock daily fresh essentials instead of empty dead end
        products.filter { it.inStock }.take(8)
      }
    }

    return scoredProducts
  }

  private fun calculateMatchScore(
    product: Product,
    originalQuery: String,
    queryTokens: List<String>,
    expandedTerms: Set<String>
  ): Int {
    val name = product.name.lowercase()
    val desc = product.description.lowercase()
    val category = product.category.lowercase()
    val brand = product.brand.lowercase()
    val productSynonyms = product.synonyms.map { it.lowercase() }
    val nameTokens = name.split(Regex("[\\s,()&]+")).filter { it.isNotBlank() }

    var score = 0

    // A. EXACT MATCHES
    if (name == originalQuery) {
      score += 2000
    } else if (name.startsWith(originalQuery)) {
      score += 1200
    } else if (name.contains(originalQuery)) {
      score += 800
    }

    // Category exact or prefix
    if (category.contains(originalQuery)) {
      score += 500
    }

    // Brand exact
    if (brand.contains(originalQuery)) {
      score += 400
    }

    // Description match
    if (desc.contains(originalQuery)) {
      score += 200
    }

    // B. PRODUCT'S OWN SYNONYMS (e.g. potato has aloo, aluu, aalo, batata)
    for (synonym in productSynonyms) {
      if (synonym == originalQuery) {
        score += 1500
      } else if (synonym.contains(originalQuery) || originalQuery.contains(synonym)) {
        score += 1000
      } else if (originalQuery.length >= 4 && levenshteinDistance(originalQuery, synonym) <= 2) {
        // e.g. "poato" vs "potato" or "alu" vs "aluu"
        score += 1100
      }
    }

    // C. EXPANDED TERMS & TRANSLITERATIONS
    for (term in expandedTerms) {
      if (term == originalQuery) continue
      if (name.contains(term)) {
        score += 700
      }
      if (productSynonyms.any { it.contains(term) || term.contains(it) }) {
        score += 800
      }
      if (category.contains(term)) {
        score += 350
      }
      if (desc.contains(term)) {
        score += 150
      }
    }

    // D. FUZZY TYPO TOLERANCE ON NAME TOKENS (Levenshtein distance)
    // E.g. query "poato" against name token "potatoes" -> distance 2 -> heavy match!
    for (qToken in queryTokens) {
      if (qToken.length < 3) continue
      for (nToken in nameTokens) {
        if (nToken.length < 3) continue
        val dist = levenshteinDistance(qToken, nToken)
        when {
          dist == 0 -> score += 600
          dist == 1 && qToken.length >= 4 -> score += 500 // 1-letter typo like "poato" -> "potato"
          dist == 2 && qToken.length >= 5 -> score += 300 // 2-letter typo
        }
      }
    }

    return score
  }

  /**
   * Fast memory-efficient Levenshtein edit distance
   */
  fun levenshteinDistance(s1: String, s2: String): Int {
    if (s1 == s2) return 0
    if (s1.isEmpty()) return s2.length
    if (s2.isEmpty()) return s1.length

    val dp = IntArray(s2.length + 1) { it }
    for (i in 1..s1.length) {
      var prev = dp[0]
      dp[0] = i
      for (j in 1..s2.length) {
        val temp = dp[j]
        dp[j] = if (s1[i - 1] == s2[j - 1]) prev else 1 + min(prev, min(dp[j], dp[j - 1]))
        prev = temp
      }
    }
    return dp[s2.length]
  }
}
