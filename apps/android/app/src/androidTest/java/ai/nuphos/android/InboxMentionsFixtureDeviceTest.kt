package ai.nuphos.android

import ai.nuphos.android.data.ChannelMention
import ai.nuphos.android.model.AgentConversation
import ai.nuphos.android.model.ChannelPostJump
import ai.nuphos.android.model.InputRequest
import ai.nuphos.android.session.AgentStore
import ai.nuphos.android.session.OpenQuestions
import ai.nuphos.android.ui.LocalAgentStore
import ai.nuphos.android.ui.inbox.InboxPage
import ai.nuphos.android.ui.inbox.InboxDecision
import ai.nuphos.android.ui.inbox.WideInboxDetail
import ai.nuphos.android.ui.inbox.rememberInboxSelection
import ai.nuphos.android.ui.inbox.openInboxMention
import ai.nuphos.android.ui.home.AdaptiveHomePanes
import androidx.navigation.compose.currentBackStackEntryAsState
import ai.nuphos.android.ui.theme.NuphosTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The Inbox's Mentions above the questions. Synthetic data only; no account or network. */
@RunWith(AndroidJUnit4::class)
class InboxMentionsFixtureDeviceTest {
    @get:Rule val compose = createComposeRule()

    private val chat = ChannelMention("chat-design", "channel", "design-review", "post-colors", "2026-12-28T07:00:00.000Z",
        sender = ChannelMention.Sender("Maya Chen", id = "maya"),
        text = "@Ana can you check the new colors?")
    private val task = ChannelMention("task-pricing", "agent", "Pricing page", "message-price", "2026-12-27T07:00:00.000Z",
        sender = ChannelMention.Sender("Leo Park", id = "leo"),
        text = "@Ana does this price look right?")
    private val question = AgentConversation(sessionId = "bot-1", title = "Release Lead", isOwner = true,
        inputRequests = listOf(InputRequest("q-ship", "approval", "Ship release 4.2 to production?", listOf("Ship it", "Hold"), "2026-11-17T09:05:00Z")))

    @After fun forgetJumps() = ChannelPostJump.pending.clear()

    private var mentions by mutableStateOf(emptyList<ChannelMention>())
    private var tried by mutableStateOf(true)

    private fun show(source: OpenQuestions.Source) {
        val inbox = OpenQuestions(source)
        runBlocking { inbox.refresh() }
        val store = AgentStore("synthetic-no-credentials", InstrumentationRegistry.getInstrumentation().targetContext)
        compose.setContent {
            NuphosTheme {
                CompositionLocalProvider(LocalAgentStore provides store) {
                    val nav = rememberNavController()
                    NavHost(nav, "home") {
                        composable("home") { InboxPage(inbox, nav, allowed = { true }, mentions = mentions, viewerName = "Ana", mentionsTried = tried) }
                        composable("channel/{id}") { Text("chat ${it.arguments?.getString("id")}") }
                        composable("conversation/{id}") { Text("task ${it.arguments?.getString("id")}") }
                    }
                }
            }
        }
    }

    @Test fun wideInboxKeepsMentionsBesideTheSelectedQuestionAndOpensItsChat() {
        val inst = InstrumentationRegistry.getInstrumentation()
        val width = inst.targetContext.resources.configuration.screenWidthDp
        org.junit.Assume.assumeTrue("Wide Inbox requires 600 dp", width >= 600)
        val dark = InstrumentationRegistry.getArguments().getString("darkTheme") == "true"
        val mode = if (dark) "dark" else "light"
        val inbox = OpenQuestions(asking(question))
        runBlocking { inbox.refresh() }
        val store = AgentStore("synthetic-no-credentials", inst.targetContext)
        val wide = mutableStateOf(true)
        val chatTab = mutableStateOf(false)
        compose.setContent {
            NuphosTheme(darkTheme = dark) {
                CompositionLocalProvider(LocalAgentStore provides store) {
                    val nav = rememberNavController()
                    val selection = rememberInboxSelection(inbox)
                    val current by nav.currentBackStackEntryAsState()
                    AdaptiveHomePanes(wide.value, showingDetail = current?.destination?.route?.let { it != "home" } == true,
                        listPane = {
                            if (chatTab.value) Text("Bots")
                            else InboxPage(inbox, selection, { true }, inline = wide.value,
                                mentions = listOf(chat), viewerName = "Ana", onMention = {
                                    selection.finish()
                                    chatTab.value = true
                                    nav.openInboxMention(it)
                                })
                        },
                        detailPane = {
                            NavHost(nav, "home") {
                                composable("home") {
                                    if (wide.value) WideInboxDetail(inbox, hasMentions = true,
                                        decision = { if (!chatTab.value) InboxDecision(inbox, selection, nav, { true }, inline = true, connect = {}) },
                                        newTask = { Text("Start a new task") })
                                }
                                composable("channel/{id}") { Text("chat ${it.arguments?.getString("id")}") }
                            }
                        })
                    if (!wide.value) InboxDecision(inbox, selection, nav, { true }, inline = false, connect = {})
                }
            }
        }
        compose.onNodeWithText("Select a question to answer").assertIsDisplayed()
        capture("wide-unselected-$mode")
        val mention = compose.onNodeWithTag("inbox-mention")
        val row = compose.onNodeWithTag("inbox-question")
        assertTrue(mention.fetchSemanticsNode().boundsInRoot.top < row.fetchSemanticsNode().boundsInRoot.top)
        row.performClick()
        mention.assertIsDisplayed()
        compose.onNodeWithTag("inbox-decision-pane").assertIsDisplayed()
        capture("wide-selected-with-mention-$mode")
        compose.runOnIdle { wide.value = false }
        compose.onNodeWithTag("decision-sheet").assertIsDisplayed()
        capture("compact-sheet-$mode")
        compose.runOnIdle { wide.value = true }
        mention.performClick()
        compose.onNodeWithText("chat chat-design").assertIsDisplayed()
        compose.onNodeWithText("Bots").assertIsDisplayed()
        compose.onNodeWithTag("inbox-decision-pane").assertDoesNotExist()
        assertEquals("post-colors", ChannelPostJump.pending["chat-design"])
        androidx.test.espresso.Espresso.pressBack()
        compose.onNodeWithText("Bots").assertIsDisplayed()
    }

    @Test fun aWideInboxWithOnlyMentionsShowsTheNewTaskPrompt() {
        val inst = InstrumentationRegistry.getInstrumentation()
        org.junit.Assume.assumeTrue(inst.targetContext.resources.configuration.screenWidthDp >= 600)
        val dark = InstrumentationRegistry.getArguments().getString("darkTheme") == "true"
        val inbox = OpenQuestions(asking())
        runBlocking { inbox.refresh() }
        val store = AgentStore("synthetic-no-credentials", inst.targetContext)
        compose.setContent {
            NuphosTheme(darkTheme = dark) {
                CompositionLocalProvider(LocalAgentStore provides store) {
                    val selection = rememberInboxSelection(inbox)
                    AdaptiveHomePanes(wide = true, showingDetail = false,
                        listPane = { InboxPage(inbox, selection, { true }, inline = true, mentions = listOf(chat), viewerName = "Ana") },
                        detailPane = { WideInboxDetail(inbox, hasMentions = true, decision = {},
                            newTask = { Text("Start a new task") }) })
                }
            }
        }
        compose.onNodeWithTag("inbox-mention").assertIsDisplayed()
        compose.onNodeWithText("Start a new task").assertIsDisplayed()
        compose.onNodeWithText("Question").assertDoesNotExist()
        capture("wide-mentions-only-${if (dark) "dark" else "light"}")
    }

    private fun capture(name: String) {
        val inst = InstrumentationRegistry.getInstrumentation()
        if (InstrumentationRegistry.getArguments().getString("captureSynthetic") != "true") return
        compose.waitForIdle()
        val dir = java.io.File(inst.targetContext.externalMediaDirs.first(), "additional_test_output").apply { mkdirs() }
        val bitmap = requireNotNull(inst.uiAutomation.takeScreenshot())
        try {
            java.io.File(dir, "$name.png").outputStream().use { check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)) }
        } finally {
            bitmap.recycle()
        }
    }

    private fun asking(vararg rows: AgentConversation) = object : OpenQuestions.Source {
        override suspend fun pending() = rows.toList()
    }

    @Test fun aMentionAloneIsNotCaughtUpAndOpensItsChat() {
        mentions = listOf(chat)
        show(asking())
        compose.onNodeWithText("Mentioned you 1").assertIsDisplayed()
        compose.onNodeWithText("Maya Chen").assertIsDisplayed()
        compose.onNodeWithText("in design-review").assertIsDisplayed()
        compose.onNodeWithText("@Ana can you check the new colors?").assertIsDisplayed()
        compose.onNodeWithTag("inbox.empty").assertDoesNotExist()
        compose.onNodeWithTag("inbox-mention").performClick()
        compose.onNodeWithText("chat chat-design").assertIsDisplayed()
        assertEquals("post-colors", ChannelPostJump.pending["chat-design"])
    }

    @Test fun aTasksMentionOpensTheTask() {
        mentions = listOf(task)
        show(asking())
        compose.onNodeWithTag("inbox-mention").performClick()
        compose.onNodeWithText("task task-pricing").assertIsDisplayed()
        assertEquals("message-price", ChannelPostJump.pending["task-pricing"])
    }

    @Test fun theNewestThreeShowAndTheRestOpenInPlace() {
        mentions = (1..5).map { chat.copy(channelId = "chat-$it", title = "chat $it") }
        show(asking())
        compose.onNodeWithText("Mentioned you 5").assertIsDisplayed()
        compose.onAllNodesWithTag("inbox-mention").assertCountEquals(3)
        compose.onNodeWithText("Show 2 more").performClick()
        compose.onAllNodesWithTag("inbox-mention").assertCountEquals(5)
        compose.onNodeWithTag("inbox-mentions-more").assertDoesNotExist()
    }

    @Test fun mentionsSitAboveTheQuestionsUntilTheServerDropsThem() {
        mentions = listOf(chat, task)
        show(asking(question))
        compose.onAllNodesWithTag("inbox-mention").assertCountEquals(2)
        val mentionTop = compose.onNodeWithTag("inbox-mentions").fetchSemanticsNode().boundsInRoot.top
        val questionTop = compose.onNodeWithTag("inbox-question").fetchSemanticsNode().boundsInRoot.top
        assertTrue("Mentions at $mentionTop, question at $questionTop", mentionTop < questionTop)
        mentions = emptyList()
        compose.waitForIdle()
        compose.onNodeWithTag("inbox-mentions").assertDoesNotExist()
        compose.onNodeWithTag("inbox-question").assertIsDisplayed()
    }

    @Test fun caughtUpWaitsForTheMentions() {
        tried = false
        show(asking())
        compose.onNodeWithTag("inbox.empty").assertDoesNotExist()
        tried = true
        compose.onNodeWithTag("inbox.empty").assertIsDisplayed()
    }

    @Test fun aRowLeavesOutTheMarkdownMarks() {
        mentions = listOf(chat.copy(text = "**Ready**: @Ana can you check `colors.css`?"))
        show(asking())
        compose.onNodeWithText("Ready: @Ana can you check colors.css?").assertIsDisplayed()
    }

    @Test fun mentionsShowWhenTheQuestionsCannotBeRead() {
        mentions = listOf(chat)
        show(object : OpenQuestions.Source {
            override suspend fun pending(): List<AgentConversation> = throw IOException("offline")
        })
        compose.onNodeWithTag("inbox-mention").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsDisplayed()
        compose.onNodeWithTag("inbox.empty").assertDoesNotExist()
    }
}
