package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AiChatRecord
import com.example.data.AiMemoryCategory
import com.example.data.AiMemoryNote
import com.example.data.CbiBankInfo
import com.example.data.CbiBankSnapshot
import com.example.data.CbiBankSyncService
import com.example.data.CbiSyncStatus
import com.example.data.AiConsultationMode
import com.example.data.CachedLiveRate
import com.example.data.CleanIpNode
import com.example.data.CleanIpRole
import com.example.data.CleanProxyProtocol
import com.example.data.PersonalAccount
import com.example.data.PersonalAccountType
import com.example.data.SmartNetworkRouter
import com.example.engine.AiSpecialtyPackId
import com.example.engine.ArchiveSectionId
import com.example.engine.OfflineAiSpecialtyEngine
import com.example.engine.OfflineBrainArchive
import com.example.viewmodel.AccountUiState
import com.example.viewmodel.PersonalFinanceUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `cbi webview dom json parses banks branches and roundtrips cleanly`() {
    val domJson =
      """
      "{\"url\":\"https://ve.cbi.ir/TasRequest.aspx\",\"pageTitle\":\"انتخاب بانک و شعبه\",\"selectedBankName\":\"بانک سپه\",\"banks\":[{\"code\":\"15\",\"name\":\"بانک سپه\"},{\"code\":\"17\",\"name\":\"بانک مسکن\"}],\"branches\":[{\"code\":\"301\",\"name\":\"شعبه آزادی\"}],\"hasCaptcha\":false}"
      """.trimIndent()

    val parsed = CbiBankSyncService.parseWebViewDomJson(domJson)
    assertNotNull(parsed)
    assertEquals(CbiSyncStatus.OK, parsed!!.status)
    assertEquals(2, parsed.banks.size)
    assertEquals(1, parsed.totalBranchCount)

    val serialized = CbiBankSyncService.snapshotToJson(parsed)
    val restored = CbiBankSyncService.snapshotFromJson(serialized)
    assertNotNull(restored)
    assertEquals(2, restored!!.banks.size)
    assertEquals("بانک سپه", restored.selectedBankName)
  }

  @Test
  fun `cbi webmethod json skips captcha and parses active banks`() {
    val webMethodJson =
      """{"d":[{"BankCode":"12","BankName":"بانک ملی ایران","IsActive":true},{"BankCode":"17","BankName":"بانک سپه","IsActive":true},{"BankCode":"99","BankName":"بانک مسدود","IsActive":false}]}"""
    val jsonSnapshot = CbiBankSyncService.parseJsonBanksResponse(webMethodJson)
    assertNotNull(jsonSnapshot)
    assertEquals(CbiSyncStatus.OK, jsonSnapshot!!.status)
    assertEquals(2, jsonSnapshot.banks.size)
    assertEquals("بانک ملی ایران", jsonSnapshot.banks[0].name)
  }

  @Test
  fun `smartNetworkRouter clean nodes roundtrip via json`() {
    val nodes =
      listOf(
        CleanIpNode(
          id = "n1",
          host = "185.143.233.120",
          port = 8080,
          protocol = CleanProxyProtocol.HTTP,
          role = CleanIpRole.IRAN_PORTAL,
          countryCode = "IR",
          latencyMs = 45L,
          isHealthy = true,
          isUserCustom = true,
          lastCheckedMillis = 123456L,
        ),
        CleanIpNode(
          id = "n2",
          host = "91.107.204.55",
          port = 1080,
          protocol = CleanProxyProtocol.SOCKS,
          role = CleanIpRole.GLOBAL_EDGE,
          countryCode = "EDGE",
          latencyMs = 92L,
          isHealthy = true,
          isUserCustom = false,
          lastCheckedMillis = 123456L,
        ),
      )

    val json = SmartNetworkRouter.nodesToJson(nodes)
    val restored = SmartNetworkRouter.nodesFromJson(json)
    assertEquals(2, restored.size)
    assertEquals("185.143.233.120:8080", restored[0].displayEndpoint)
    assertEquals(CleanIpRole.IRAN_PORTAL, restored[0].role)
    assertTrue(restored[0].isUserCustom)
    assertEquals(CleanProxyProtocol.SOCKS, restored[1].protocol)
    assertEquals(92L, restored[1].latencyMs)
  }

  @Test
  fun `offlineBrainArchive downloads all four sections to local storage`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val statuses =
      OfflineBrainArchive.downloadAllSectionsOffline(
        context = context,
        accountState = AccountUiState(isLoading = false),
        personalState = PersonalFinanceUiState(),
        cbiSnapshot = CbiBankSnapshot(banks = listOf(CbiBankInfo(code = "12", name = "بانک ملی"))),
        cleanNodes =
          listOf(
            CleanIpNode(
              id = "c1",
              host = "91.107.204.55",
              port = 3128,
              isHealthy = true,
            )
          ),
        memories =
          listOf(
            AiMemoryNote(
              id = "m1",
              category = AiMemoryCategory.TAUGHT_RULE.code,
              title = "قانون شخصی",
              content = "همیشه ۱۰ درصد پس‌انداز شود",
            )
          ),
        chatMessages = listOf(AiChatRecord(id = "msg1", role = "USER", text = "سلام رفیق")),
      )

    assertEquals(ArchiveSectionId.entries.size, statuses.size)
    statuses.forEach { st ->
      assertTrue("Expected section ${st.id} to be ready", st.ready)
      assertTrue("Expected section ${st.id} size > 0", st.sizeBytes > 0L)
    }
  }

  @Test
  fun `offlineAiSpecialtyEngine downloads searches and removes individual specialty packs`() =
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()

      val downloadedState =
        OfflineAiSpecialtyEngine.downloadPack(context, AiSpecialtyPackId.IRANIAN_LAW_PRO)
      assertTrue(downloadedState.isDownloaded)
      assertTrue(downloadedState.articleCount > 0)
      assertTrue(downloadedState.sizeBytes > 0L)

      val inspected = OfflineAiSpecialtyEngine.inspectPackStates(context)
      val lawState = inspected.first { it.id == AiSpecialtyPackId.IRANIAN_LAW_PRO }
      assertTrue(lawState.isDownloaded)
      assertEquals(downloadedState.articleCount, lawState.articleCount)

      val ragSnippet =
        OfflineAiSpecialtyEngine.buildRagSnippet(
          context = context,
          query = "چک صیادی برگشتی و اجراییه",
          mode = AiConsultationMode.IRANIAN_LAWYER,
          isTr = false,
        )
      assertTrue(ragSnippet.contains("صیاد"))

      val offlineReply =
        OfflineBrainArchive.generateOfflineReply(
          question = "چک صیادی برگشتی دارم",
          mode = AiConsultationMode.IRANIAN_LAWYER,
          accountState = AccountUiState(isLoading = false),
          personalState =
            PersonalFinanceUiState(
              accounts =
                listOf(
                  PersonalAccount(
                    id = "a1",
                    name = "کارت بانک ملی",
                    accountType = PersonalAccountType.BANK.code,
                    openingBalanceToman = 12_000_000L,
                    isDefault = true,
                  )
                )
            ),
          memories = emptyList(),
          liveMarket = CachedLiveRate(liraRateToman = 2500L),
          isTr = false,
          context = context,
        )
      assertTrue(offlineReply.contains("بسته تخصصی دانلودشده روی گوشی"))
      assertTrue(offlineReply.contains("ماده ۲۳"))

      val removed =
        OfflineAiSpecialtyEngine.removePack(context, AiSpecialtyPackId.IRANIAN_LAW_PRO)
      assertFalse(removed.isDownloaded)
    }

  @Test
  fun `smartNetworkRouter parses vakhov github json with IR filter`() {
    val json =
      """
      [
        {"ip":"5.22.10.20","port":"8080","country_code":"IR","http":"1","socks5":"0"},
        {"ip":"1.1.1.1","port":"1080","country_code":"US","http":"0","socks5":"1"},
        {"ip":"5.22.11.30","port":"9050","country_code":"IR","http":"0","socks5":"1"}
      ]
      """.trimIndent()
    val vakhovIr =
      SmartNetworkRouter.parseVakhovProxyJson(
        rawJson = json,
        targetCountry = "IR",
        source = "GitHub:vakhov-IR",
      )
    assertEquals(2, vakhovIr.size)
    assertEquals("5.22.10.20:8080", vakhovIr[0].displayEndpoint)
    assertEquals(CleanProxyProtocol.HTTP, vakhovIr[0].protocol)
    assertEquals(CleanIpRole.IRAN_PORTAL, vakhovIr[0].role)
    assertEquals(CleanProxyProtocol.SOCKS, vakhovIr[1].protocol)
  }
}
