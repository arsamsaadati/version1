package com.example.data

import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

enum class RateSourcePreference(val code: String) {
  BOTH("BOTH"),
  TGJU("TGJU"),
  ALANCHAND("ALANCHAND");

  companion object {
    fun fromCode(raw: String?): RateSourcePreference =
      entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: BOTH
  }
}

data class LiveTryRateResult(
  val liraRateToman: Long,
  val usdRateToman: Long = 0L,
  val gold18Toman: Long = 0L,
  val usdtToman: Long = 0L,
  val usdPerTry: Double = 0.0,
  val fetchedAtMillis: Long,
  val sourceLabel: String,
)

/**
 * Fetches live TRY, USD, and 18K Gold prices directly from:
 * 1) https://www.tgju.org (Rials -> converted to Toman)
 * 2) https://alanchand.com (Toman)
 * Respecting the user's [RateSourcePreference] (TGJU, Alanchand, or Both),
 * with transparent API fallbacks if portals reject headless requests.
 */
object LiveExchangeRateService {

  private const val TGJU_TRY_URL = "https://www.tgju.org/profile/price_try"
  private const val TGJU_USD_URL = "https://www.tgju.org/profile/price_dollar_rl"
  private const val TGJU_GOLD18_URL = "https://www.tgju.org/profile/geram18"

  private const val ALANCHAND_TRY_URL = "https://alanchand.com/currencies-price/try"
  private const val ALANCHAND_USD_URL = "https://alanchand.com/currencies-price/usd"
  private const val ALANCHAND_GOLD18_URL = "https://alanchand.com/gold-price/18ayar"
  private const val ALANCHAND_GOLD_INDEX_URL = "https://alanchand.com/gold-price"

  private val client =
    OkHttpClient.Builder()
      .connectTimeout(9, TimeUnit.SECONDS)
      .readTimeout(9, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()

  suspend fun fetchLiveTryToToman(
    preference: RateSourcePreference = RateSourcePreference.BOTH,
    domesticClients: List<Pair<String, OkHttpClient>> = emptyList(),
    globalClients: List<Pair<String, OkHttpClient>> = emptyList(),
  ): Result<LiveTryRateResult> =
    withContext(Dispatchers.IO) {
      try {
        val irPool =
          domesticClients.map { it.second }.ifEmpty { listOf(client) }
        val globalPool =
          globalClients.map { it.second }.ifEmpty { listOf(client) }

        val (tgjuRates, alanchandRates) =
          coroutineScope {
            val tgjuDef =
              if (preference == RateSourcePreference.BOTH || preference == RateSourcePreference.TGJU) {
                async { fetchAllFromTgju(irPool) }
              } else null
            val alanDef =
              if (preference == RateSourcePreference.BOTH || preference == RateSourcePreference.ALANCHAND) {
                async { fetchAllFromAlanchand(irPool) }
              } else null
            (tgjuDef?.await() ?: PortalQuoteBundle()) to (alanDef?.await() ?: PortalQuoteBundle())
          }

        val now = System.currentTimeMillis()

        val tryToman =
          pickRate(preference, tgjuRates.tryToman, alanchandRates.tryToman)
        val usdTomanRaw =
          pickRate(preference, tgjuRates.usdToman, alanchandRates.usdToman)
        val gold18Raw =
          pickRate(preference, tgjuRates.gold18Toman, alanchandRates.gold18Toman)

        // Check secondary fallbacks only for missing fields
        val needFallbackUsd = usdTomanRaw == null || usdTomanRaw <= 0L
        val needFallbackTry = tryToman == null || tryToman <= 0L
        val needFallbackGold = gold18Raw == null || gold18Raw <= 0L

        val nobitexUsdt =
          if (needFallbackUsd || needFallbackTry || needFallbackGold) fetchUsdtTomanFromNobitex(irPool) else null
        val usdPerTry = if (needFallbackTry) fetchUsdPerTry(globalPool) else null

        val finalUsdToman =
          usdTomanRaw
            ?: nobitexUsdt
            ?: fetchFallbackUsdViaExchangeRateApi(globalPool)
            ?: 0L

        var finalTryToman = tryToman
        var usedFallbackLabel = false
        if (finalTryToman == null || finalTryToman <= 0L) {
          if (usdPerTry != null && usdPerTry > 0.0 && finalUsdToman > 0L) {
            finalTryToman = (finalUsdToman * usdPerTry).roundToLong().coerceAtLeast(1L)
            usedFallbackLabel = true
          } else {
            val erIrr = fetchTryIrrFromExchangeRateApi(globalPool)
            if (erIrr != null && erIrr > 0.0) {
              finalTryToman = (erIrr / 10.0).roundToLong().coerceAtLeast(1L)
              usedFallbackLabel = true
            }
          }
        }

        if (finalTryToman == null || finalTryToman <= 0L) {
          return@withContext Result.failure(IllegalStateException("Unable to fetch live market rates"))
        }

        val finalGold18 =
          gold18Raw
            ?: computeFallbackGold18Toman(finalUsdToman, globalPool)
            ?: 0L

        val sourceLabel =
          buildSourceLabel(
            preference = preference,
            hasTgju = tgjuRates.hasAny,
            hasAlanchand = alanchandRates.hasAny,
            usedFallback = usedFallbackLabel,
          )

        Result.success(
          LiveTryRateResult(
            liraRateToman = finalTryToman,
            usdRateToman = finalUsdToman,
            gold18Toman = finalGold18,
            usdtToman = nobitexUsdt ?: finalUsdToman,
            usdPerTry = usdPerTry ?: (if (finalUsdToman > 0L) finalTryToman.toDouble() / finalUsdToman.toDouble() else 0.0),
            fetchedAtMillis = now,
            sourceLabel = sourceLabel,
          )
        )
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

  private fun pickRate(
    preference: RateSourcePreference,
    tgjuVal: Long?,
    alanVal: Long?,
  ): Long? =
    when (preference) {
      RateSourcePreference.TGJU -> tgjuVal ?: alanVal
      RateSourcePreference.ALANCHAND -> alanVal ?: tgjuVal
      RateSourcePreference.BOTH ->
        when {
          tgjuVal != null && alanVal != null -> ((tgjuVal + alanVal) / 2.0).roundToLong()
          else -> tgjuVal ?: alanVal
        }
    }

  private fun buildSourceLabel(
    preference: RateSourcePreference,
    hasTgju: Boolean,
    hasAlanchand: Boolean,
    usedFallback: Boolean,
  ): String {
    if (usedFallback && !hasTgju && !hasAlanchand) return "Nobitex + FX"
    return when (preference) {
      RateSourcePreference.TGJU ->
        if (hasTgju) "tgju.org" else if (hasAlanchand) "alanchand.com" else "Nobitex + FX"
      RateSourcePreference.ALANCHAND ->
        if (hasAlanchand) "alanchand.com" else if (hasTgju) "tgju.org" else "Nobitex + FX"
      RateSourcePreference.BOTH ->
        when {
          hasTgju && hasAlanchand -> "TGJU + Alanchand"
          hasTgju -> "tgju.org"
          hasAlanchand -> "alanchand.com"
          else -> "Nobitex + FX"
        }
    }
  }

  private data class PortalQuoteBundle(
    val tryToman: Long? = null,
    val usdToman: Long? = null,
    val gold18Toman: Long? = null,
  ) {
    val hasAny: Boolean
      get() = tryToman != null || usdToman != null || gold18Toman != null
  }

  private suspend fun fetchAllFromTgju(clients: List<OkHttpClient>): PortalQuoteBundle = coroutineScope {
    val tryDef = async { fetchText(TGJU_TRY_URL, clients)?.let(::parseTgjuHtmlToToman) }
    val usdDef = async { fetchText(TGJU_USD_URL, clients)?.let(::parseTgjuUsdToToman) }
    val goldDef = async { fetchText(TGJU_GOLD18_URL, clients)?.let(::parseTgjuGold18ToToman) }
    PortalQuoteBundle(
      tryToman = tryDef.await(),
      usdToman = usdDef.await(),
      gold18Toman = goldDef.await(),
    )
  }

  private suspend fun fetchAllFromAlanchand(clients: List<OkHttpClient>): PortalQuoteBundle = coroutineScope {
    val tryDef = async { fetchText(ALANCHAND_TRY_URL, clients)?.let(::parseAlanchandHtmlToToman) }
    val usdDef = async { fetchText(ALANCHAND_USD_URL, clients)?.let(::parseAlanchandUsdToToman) }
    val goldDef =
      async {
        fetchText(ALANCHAND_GOLD18_URL, clients)?.let(::parseAlanchandGold18ToToman)
          ?: fetchText(ALANCHAND_GOLD_INDEX_URL, clients)?.let(::parseAlanchandGold18ToToman)
      }
    PortalQuoteBundle(
      tryToman = tryDef.await(),
      usdToman = usdDef.await(),
      gold18Toman = goldDef.await(),
    )
  }

  internal fun parseTgjuHtmlToToman(rawHtml: String): Long? =
    parseTgjuPriceInRange(rawHtml, minToman = 500L, maxToman = 50_000L)

  internal fun parseTgjuUsdToToman(rawHtml: String): Long? =
    parseTgjuPriceInRange(rawHtml, minToman = 10_000L, maxToman = 500_000L)

  internal fun parseTgjuGold18ToToman(rawHtml: String): Long? =
    parseTgjuPriceInRange(rawHtml, minToman = 500_000L, maxToman = 80_000_000L)

  private fun parseTgjuPriceInRange(rawHtml: String, minToman: Long, maxToman: Long): Long? {
    val html = normalizePersianDigits(rawHtml)
    val patterns =
      listOf(
        Regex("""data-col=["']info\.last_trade\.PDrCotVal["'][^>]*>\s*([0-9,]{4,12})"""),
        Regex("""نرخ فعلی[\s\S]{0,180}?>\s*([0-9,]{4,12})\s*<"""),
        Regex(""""PDrCotVal"\s*:\s*"?([0-9,]{4,12})"?"""),
        Regex(""""price"\s*:\s*"?([0-9,]{4,12})"?"""),
        Regex("""<meta[^>]+name=["']description["'][^>]+content=["'][^"']*?([0-9,]{4,12})\s*ریال"""),
        Regex("""([0-9,]{4,12})\s*(?:<[^>]+>\s*)*ریال"""),
      )

    for (regex in patterns) {
      val match = regex.find(html) ?: continue
      val rawNumber = match.groupValues[1].replace(",", "").toLongOrNull() ?: continue
      val toman = if (rawNumber >= minToman * 10L) (rawNumber / 10.0).roundToLong() else rawNumber
      if (toman in minToman..maxToman) return toman
    }
    return null
  }

  internal fun parseAlanchandHtmlToToman(rawHtml: String): Long? =
    parseAlanchandPriceInRange(
      rawHtml = rawHtml,
      keywordRegex = """(?:قیمت فروش|فروش|نرخ لحظه[\u200c ]*ای|لیر ترکیه)""",
      minToman = 500L,
      maxToman = 50_000L,
    )

  internal fun parseAlanchandUsdToToman(rawHtml: String): Long? =
    parseAlanchandPriceInRange(
      rawHtml = rawHtml,
      keywordRegex = """(?:قیمت فروش|فروش|نرخ لحظه[\u200c ]*ای|دلار آمریکا|دلار آزاد)""",
      minToman = 10_000L,
      maxToman = 500_000L,
    )

  internal fun parseAlanchandGold18ToToman(rawHtml: String): Long? =
    parseAlanchandPriceInRange(
      rawHtml = rawHtml,
      keywordRegex = """(?:طلای? 18 عیار|گرم طلا|قیمت فعلی|فروش|نرخ لحظه[\u200c ]*ای)""",
      minToman = 500_000L,
      maxToman = 80_000_000L,
    )

  private fun parseAlanchandPriceInRange(
    rawHtml: String,
    keywordRegex: String,
    minToman: Long,
    maxToman: Long,
  ): Long? {
    val html = normalizePersianDigits(rawHtml)
    val patterns =
      listOf(
        Regex("""$keywordRegex[\s\S]{0,240}?>\s*([0-9,]{3,11})\s*(?:تومان)?\s*<"""),
        Regex(""""(?:sell|price|sellPrice|rate)"\s*:\s*"?([0-9,]{3,11})"?"""),
        Regex("""class=["'][^"']*(?:price|sell|currency-price|gold-price)[^"']*["'][^>]*>\s*([0-9,]{3,11})"""),
        Regex("""([0-9,]{3,11})\s*(?:<[^>]+>\s*)*تومان"""),
      )

    for (regex in patterns) {
      val match = regex.find(html) ?: continue
      val num = match.groupValues[1].replace(",", "").toLongOrNull() ?: continue
      if (num in minToman..maxToman) return num
    }
    return null
  }

  private fun normalizePersianDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      when (ch) {
        in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
        in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
        '٬' -> sb.append(',')
        else -> sb.append(ch)
      }
    }
    return sb.toString()
  }

  private fun fetchUsdPerTry(clients: List<OkHttpClient>): Double? {
    val frankfurter = fetchJson("https://api.frankfurter.app/latest?from=TRY&to=USD", clients)
    val usdFromFrankfurter = frankfurter?.optJSONObject("rates")?.optDouble("USD", -1.0) ?: -1.0
    if (usdFromFrankfurter > 0.0) return usdFromFrankfurter

    val erApi = fetchJson("https://open.er-api.com/v6/latest/TRY", clients)
    val usdFromEr = erApi?.optJSONObject("rates")?.optDouble("USD", -1.0) ?: -1.0
    return if (usdFromEr > 0.0) usdFromEr else null
  }

  private fun fetchTryIrrFromExchangeRateApi(clients: List<OkHttpClient>): Double? {
    val erJson = fetchJson("https://open.er-api.com/v6/latest/TRY", clients) ?: return null
    val irr = erJson.optJSONObject("rates")?.optDouble("IRR", -1.0) ?: -1.0
    return if (irr > 0.0) irr else null
  }

  private fun fetchFallbackUsdViaExchangeRateApi(clients: List<OkHttpClient>): Long? {
    val erJson = fetchJson("https://open.er-api.com/v6/latest/USD", clients) ?: return null
    val irr = erJson.optJSONObject("rates")?.optDouble("IRR", -1.0) ?: -1.0
    return if (irr > 0.0) (irr / 10.0).roundToLong().coerceAtLeast(1L) else null
  }

  private fun fetchUsdtTomanFromNobitex(clients: List<OkHttpClient>): Long? {
    val json = fetchJson("https://api.nobitex.ir/market/stats?srcCurrency=usdt&dstCurrency=rls", clients)
      ?: return null
    val stats = json.optJSONObject("stats") ?: return null
    val pair = stats.optJSONObject("usdt-rls") ?: return null
    val latestStr = pair.optString("latest", "")
    val bestSellStr = pair.optString("bestSell", "")
    val rials = latestStr.toDoubleOrNull() ?: bestSellStr.toDoubleOrNull() ?: return null
    if (rials <= 0.0) return null
    return (rials / 10.0).roundToLong()
  }

  private fun computeFallbackGold18Toman(usdToman: Long, clients: List<OkHttpClient>): Long? {
    if (usdToman <= 0L) return null
    // Real spot gold USD/oz quote from metals.live converted to 18K (0.75) per gram (31.1034768g)
    val body = fetchText("https://api.metals.live/v1/spot/gold", clients) ?: return null
    return try {
      val arr = JSONArray(body)
      val obj = arr.optJSONObject(0) ?: return null
      val spotUsdPerOz = obj.optDouble("price", -1.0).takeIf { it > 0.0 } ?: return null
      val gram24Usd = spotUsdPerOz / 31.1034768
      val gram18Toman = (gram24Usd * 0.75 * usdToman.toDouble()).roundToLong()
      if (gram18Toman in 500_000L..80_000_000L) gram18Toman else null
    } catch (_: Exception) {
      null
    }
  }

  private fun fetchText(url: String, clients: List<OkHttpClient> = listOf(client)): String? {
    for (http in clients) {
      try {
        val req =
          Request.Builder()
            .url(url)
            .header(
              "User-Agent",
              "Mozilla/5.0 (Linux; Android 15; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36",
            )
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "fa-IR,fa;q=0.9,en-US;q=0.8,en;q=0.7")
            .build()
        http.newCall(req).execute().use { resp ->
          if (resp.isSuccessful) {
            val txt = resp.body?.string()
            if (!txt.isNullOrBlank()) return txt
          }
        }
      } catch (_: Exception) {
        // Try next routed client
      }
    }
    return null
  }

  private fun fetchJson(url: String, clients: List<OkHttpClient> = listOf(client)): JSONObject? {
    for (http in clients) {
      try {
        val req =
          Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "MozaikKar/7.0")
            .build()
        http.newCall(req).execute().use { resp ->
          if (resp.isSuccessful) {
            val body = resp.body?.string()
            if (!body.isNullOrBlank()) return JSONObject(body)
          }
        }
      } catch (_: Exception) {
        // Try next routed client
      }
    }
    return null
  }
}
