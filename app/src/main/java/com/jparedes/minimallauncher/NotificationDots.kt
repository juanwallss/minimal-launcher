package com.jparedes.minimallauncher

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.runtime.mutableStateOf

/** A chat notification that can be answered from the home screen. Held in memory only, never saved. */
data class Message(
    val key: String,
    val pkg: String,
    val title: String,
    val text: String,
    val time: Long,
    val reply: Notification.Action?,          // the app's own "reply" action (free-text RemoteInput)
    val actions: List<Notification.Action>,   // other plain actions: mark as read, mute…
    val suggestions: List<CharSequence>,      // system smart replies + the app's own canned choices
    val open: PendingIntent?,
)

/** An app's newest notification, shown under its row in the app list. In memory only. */
data class Preview(
    val key: String, val title: String, val text: String, val time: Long, val open: PendingIntent?, val autoCancel: Boolean,
    val reply: Notification.Action?,
    val group: Boolean,                              // a group chat: title = conversation name
    val avatar: android.graphics.drawable.Icon?,     // the notification's large icon (group or contact picture)
    val lines: List<Line>,                           // chat messages (MessagingStyle), oldest first; empty for other notifications
)

/** One chat message; [who] null = the phone's owner ("me"). */
data class Line(val who: String?, val text: String, val icon: android.graphics.drawable.Icon?)

// Which packages have dismissable notifications (dots, • n), plus the newest chat messages for the reply card
class NotificationDots : NotificationListenerService() {
    override fun onListenerConnected() { instance = this; refresh() }
    override fun onNotificationPosted(sbn: StatusBarNotification?) = refresh()
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refresh()
    override fun onNotificationRankingUpdate(rankingMap: RankingMap?) = refresh() // smart replies arrive here, a bit after the post
    override fun onListenerDisconnected() { instance = null; packages.value = emptySet(); messages.value = emptyList(); previews.value = emptyMap() }

    private fun refresh() {
        val active = runCatching { activeNotifications.toList() }.getOrDefault(emptyList())
        packages.value = active.filter { it.isClearable }.map { it.packageName }.toSet()
        val ranking = currentRanking
        messages.value = active.mapNotNull { sbn -> toMessage(sbn, ranking) }.sortedByDescending { it.time }
        // per app: the newest real notification (a group summary only when there's nothing else)
        previews.value = active.filter { it.isClearable && it.packageName != packageName }.groupBy { it.packageName }
            .mapNotNull { (pkg, list) ->
                list.sortedWith(compareBy<StatusBarNotification> { it.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0 }.thenByDescending { it.postTime })
                    .firstNotNullOfOrNull(::toPreview)?.let { pkg to it }
            }.toMap()
    }

    private fun toPreview(sbn: StatusBarNotification): Preview? {
        val e = sbn.notification.extras
        val convo = e.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
        val who = e.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val title = convo ?: who ?: return null
        val text = (e.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: e.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
        // group chat: "conversation" on top, "sender: message" under it
        val body = if (convo != null && who != null && who != convo && !text.startsWith(who)) "${who.removePrefix("$convo: ")}: $text" else text
        val reply = sbn.notification.actions.orEmpty().firstOrNull { a -> a.remoteInputs?.any { it.allowFreeFormInput } == true }
        return Preview(
            sbn.key, title, body, sbn.postTime, sbn.notification.contentIntent, sbn.notification.flags and Notification.FLAG_AUTO_CANCEL != 0,
            reply, convo != null, sbn.notification.getLargeIcon(), lines(e),
        )
    }

    // MessagingStyle messages, read straight from the extras bundles (text, sender / sender_person)
    @Suppress("DEPRECATION")
    private fun lines(e: Bundle): List<Line> = e.getParcelableArray(Notification.EXTRA_MESSAGES).orEmpty().mapNotNull { p ->
        val b = p as? Bundle ?: return@mapNotNull null
        val text = b.getCharSequence("text")?.toString() ?: return@mapNotNull null
        val person = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) b.getParcelable<android.app.Person>("sender_person") else null
        Line(person?.name?.toString() ?: b.getCharSequence("sender")?.toString(), text, if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) person?.icon else null)
    }.takeLast(6)

    private fun toMessage(sbn: StatusBarNotification, rankings: RankingMap?): Message? {
        val n = sbn.notification
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0 || !sbn.isClearable) return null
        val all = n.actions.orEmpty()
        val reply = all.firstOrNull { a -> a.remoteInputs?.any { it.allowFreeFormInput } == true }
        if (reply == null && n.category != Notification.CATEGORY_MESSAGE) return null
        val e = n.extras
        val title = (e.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE) ?: e.getCharSequence(Notification.EXTRA_TITLE))?.toString() ?: return null
        val text = e.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val smart = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val r = Ranking()
            if (rankings?.getRanking(sbn.key, r) == true) r.smartReplies else emptyList()
        } else emptyList()
        val canned = reply?.remoteInputs?.flatMap { it.choices.orEmpty().toList() }.orEmpty()
        return Message(
            sbn.key, sbn.packageName, title, text, sbn.postTime, reply,
            all.filter { it.remoteInputs.isNullOrEmpty() && !it.title.isNullOrBlank() },
            (smart + canned).distinctBy { it.toString() }.take(3),
            n.contentIntent,
        )
    }

    companion object {
        val packages = mutableStateOf(emptySet<String>())
        val messages = mutableStateOf(emptyList<Message>())
        val previews = mutableStateOf(emptyMap<String, Preview>()) // package → newest notification
        private var instance: NotificationDots? = null

        fun dismiss(m: Message) = dismiss(m.key)
        fun dismiss(key: String) { runCatching { instance?.cancelNotification(key) } }
        /** Every clearable notification [pkg] has (a camera app posts one per motion event: one swipe clears the lot). */
        fun dismissAll(pkg: String) {
            runCatching {
                val l = instance ?: return
                l.cancelNotifications(l.activeNotifications.filter { it.packageName == pkg && it.isClearable }.map { it.key }.toTypedArray())
            }
        }

        /** Sends [text] through the app's own reply action, as the notification shade would. */
        fun reply(ctx: Context, m: Message, text: String, fromSuggestion: Boolean) = reply(ctx, m.reply, text, fromSuggestion)
        fun reply(ctx: Context, replyAction: Notification.Action?, text: String, fromSuggestion: Boolean): Boolean {
            val action = replyAction ?: return false
            val inputs = action.remoteInputs
            val results = Bundle().apply { inputs.forEach { putCharSequence(it.resultKey, text) } }
            val intent = Intent().addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            RemoteInput.addResultsToIntent(inputs, intent, results)
            RemoteInput.setResultsSource(intent, if (fromSuggestion) RemoteInput.SOURCE_CHOICE else RemoteInput.SOURCE_FREE_FORM_INPUT)
            return send(ctx, action.actionIntent, intent)
        }

        fun send(ctx: Context, pi: PendingIntent?, fill: Intent? = null): Boolean = runCatching {
            pi ?: return false
            // we're in the foreground, so let the app's own activity start (Android 14+ needs the opt-in)
            val opts = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                @Suppress("DEPRECATION") ActivityOptions.makeBasic()
                    .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED).toBundle()
            else null
            pi.send(ctx, 0, fill, null, null, null, opts)
            true
        }.getOrDefault(false)
    }
}
