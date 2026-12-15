package io.github.eslamasabry.opencode_mobile

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import io.github.eslamasabry.oc.core.common.Outcome
import io.github.eslamasabry.oc.core.common.ids.ConversationRef
import io.github.eslamasabry.oc.core.common.ids.ProfileId
import io.github.eslamasabry.oc.core.common.ids.SessionId
import io.github.eslamasabry.oc.engine.agents.feed.ChatStatus
import io.github.eslamasabry.oc.engine.transcript.state.BlockRow
import io.github.eslamasabry.oc.engine.transcript.state.FooterRow
import io.github.eslamasabry.oc.engine.transcript.state.NoticeRow
import io.github.eslamasabry.oc.engine.transcript.state.PromptRow
import io.github.eslamasabry.oc.engine.transcript.state.RowKind
import io.github.eslamasabry.oc.engine.transcript.state.ThoughtRow
import io.github.eslamasabry.oc.engine.transcript.state.TranscriptState
import io.github.eslamasabry.oc.engine.transcript.state.WorkLineRow
import io.github.eslamasabry.oc.feature.chat.world.ChatLoad
import io.github.eslamasabry.oc.feature.chat.world.ChatWorld
import io.github.eslamasabry.oc.feature.chat.world.ChatWorlds
import io.github.eslamasabry.oc.feature.chats.presentation.ConversationsFeed
import io.github.eslamasabry.oc.engine.connection.ServerConnections
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/**
 * JS bridge exposing the real OpenCode/RezZ native logic to the HTML frontend.
 * All state comes from existing engines/worlds; no mock responses.
 */
class RezzBridge(
    private val webView: WebView,
    private val worlds: ChatWorlds,
    private val feed: ConversationsFeed,
    private val servers: ServerConnections,
) {
    private val main = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var world: ChatWorld? = null
    private var jobs: MutableList<Job> = mutableListOf()
    private var feedJob: Job? = null

    fun attach() {
        feedJob?.cancel()
        feedJob = scope.launch {
            feed.snapshot.collectLatest { snap ->
                val arr = JSONArray()
                for (item in snap.items) {
                    val o = JSONObject()
                    o.put("id", item.ref.sessionId.raw)
                    o.put("profileId", item.ref.profileId.raw)
                    o.put("title", item.title)
                    o.put("project", item.projectName ?: "")
                    o.put("directory", item.directory ?: "")
                    o.put("status", when (item.status) {
                        ChatStatus.NeedsYou -> "needs_you"
                        ChatStatus.Running -> "running"
                        ChatStatus.Failed -> "failed"
                        ChatStatus.Idle -> "idle"
                    })
                    o.put("lastActivityMs", item.lastActivityMs)
                    o.put("body", item.preview ?: "")
                    o.put("unread", item.finishedUnseen || item.status == ChatStatus.NeedsYou)
                    arr.put(o)
                }
                emit("conversations", JSONObject().put("items", arr).put("loading", snap.loading))
            }
        }
    }

    @JavascriptInterface
    fun refresh() {
        scope.launch { runCatching { feed.refresh() } }
    }

    @JavascriptInterface
    fun openConversation(profileId: String, sessionId: String) {
        scope.launch {
            val ref = ConversationRef(ProfileId(profileId), SessionId(sessionId))
            openRef(ref)
        }
    }

    @JavascriptInterface
    fun createConversation() {
        scope.launch {
            when (val r = servers.createConversation(null)) {
                is Outcome.Ok -> openRef(r.value)
                is Outcome.Failed -> emit("error", JSONObject().put("message", r.failure.toString()))
            }
        }
    }

    private fun openRef(ref: ConversationRef) {
        val current = world
        if (current != null && current.ref == ref) {
            emitState(current)
            return
        }
        closeWorld()
        val w = worlds.open(ref)
        world = w
        observe(w)
        scope.launch { runCatching { w.reload() } }
        emit("opened", JSONObject().put("profileId", ref.profileId.raw).put("sessionId", ref.sessionId.raw))
    }

    private fun observe(w: ChatWorld) {
        jobs += scope.launch { w.transcript.collectLatest { emitState(w) } }
        jobs += scope.launch { w.load.collectLatest { emitState(w) } }
        jobs += scope.launch { w.title.collectLatest { emitState(w) } }
        jobs += scope.launch { w.pending.collectLatest { emitState(w) } }
        jobs += scope.launch { w.link.collectLatest { emitState(w) } }
        jobs += scope.launch { w.readOnly.collectLatest { emitState(w) } }
    }

    private fun emitState(w: ChatWorld) {
        val s = JSONObject()
        s.put("profileId", w.ref.profileId.raw)
        s.put("sessionId", w.ref.sessionId.raw)
        s.put("title", w.title.value ?: "")
        s.put("load", when (w.load.value) {
            is ChatLoad.Loading -> "loading"
            is ChatLoad.Live -> "ready"
            is ChatLoad.Failed -> "failed"
        })
        s.put("canSend", w.load.value is ChatLoad.Ready && w.readOnly.value == null)
        s.put("readOnly", w.readOnly.value != null)
        s.put("link", w.link.value.toString())
        val pending = JSONArray()
        for (p in w.pending.value) {
            val o = JSONObject()
            o.put("localId", p.localId)
            o.put("text", p.text)
            o.put("state", p.state.toString())
            pending.put(o)
        }
        s.put("pending", pending)
        s.put("messages", mapTranscript(w.transcript.value))
        emit("state", s)
    }

    private fun mapTranscript(t: TranscriptState): JSONArray {
        val arr = JSONArray()
        // rows are newest-first; render oldest-first for chat
        val rows = t.rows.asReversed()
        for (row in rows) {
            val o = JSONObject()
            o.put("key", row.key)
            when (row) {
                is PromptRow -> {
                    o.put("kind", "prompt")
                    o.put("text", row.text)
                    o.put("status", "sent")
                    o.put("sendable", false)
                    o.put("timeLabel", "")
                }
                is BlockRow -> {
                    o.put("kind", "assistant")
                    o.put("text", row.text)
                    o.put("streaming", row.live)
                }
                is ThoughtRow -> {
                    o.put("kind", "thought")
                    o.put("text", row.text)
                    o.put("streaming", row.streaming)
                    o.put("label", "Thinking")
                }
                is WorkLineRow -> {
                    o.put("kind", "work")
                    val detail = buildString {
                        append(row.calls)
                        append(if (row.calls == 1) " step" else " steps")
                        if (row.failed > 0) append(", ${row.failed} failed")
                    }
                    o.put("text", detail)
                    o.put("tone", if (row.failed > 0) "warn" else "neutral")
                    o.put("icon", "command")
                    o.put("whileRunning", row.state.name.lowercase() == "running")
                }
                is NoticeRow -> {
                    o.put("kind", "notice")
                    o.put("text", row.notice.name)
                    o.put("tone", "neutral")
                }
                is FooterRow -> {
                    // skip footers in simple chat rendering
                    o.put("kind", "footer")
                    o.put("text", "")
                }
                else -> {
                    o.put("kind", row.kind.name.lowercase())
                    o.put("text", "")
                }
            }
            // Only include meaningful rows
            if (o.optString("kind") != "footer") arr.put(o)
        }
        return arr
    }

    @JavascriptInterface
    fun send(text: String) {
        val w = world ?: return
        val msg = text.trim()
        if (msg.isEmpty()) return
        scope.launch {
            val r = w.send(msg)
            if (r is Outcome.Failed) emit("error", JSONObject().put("message", r.failure.toString()))
        }
    }

    @JavascriptInterface
    fun stop() {
        val w = world ?: return
        scope.launch { runCatching { w.stop() } }
    }

    @JavascriptInterface
    fun reload() {
        val w = world ?: return
        scope.launch { runCatching { w.reload() } }
    }

    @JavascriptInterface
    fun openSettings() {
        emit("action", JSONObject().put("name", "openSettings"))
    }

    private fun closeWorld() {
        jobs.forEach { it.cancel() }
        jobs.clear()
        val w = world
        world = null
        if (w != null) worlds.release(w)
    }

    private fun emit(type: String, payload: JSONObject) {
        val msg = JSONObject().put("type", type).put("payload", payload).toString()
        val js = "window.RezzNative && window.RezzNative._onEvent && window.RezzNative._onEvent(" + JSONObject.quote(msg) + ");"
        main.post { if (webView.isAttachedToWindow) webView.evaluateJavascript(js, null) }
    }

    fun destroy() {
        feedJob?.cancel()
        closeWorld()
    }
}
