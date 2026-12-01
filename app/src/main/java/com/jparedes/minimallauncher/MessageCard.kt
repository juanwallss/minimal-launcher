package com.jparedes.minimallauncher

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Pill = RoundedCornerShape(50)

/**
 * Newest chat notification on the clean home view: who · when, the message, the app's own actions
 * (mark as read, mute…), suggested replies, and a reply field. [more] = how many other chats wait.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessageCard(m: Message, more: Int, icon: ImageBitmap?, appName: String, onMore: () -> Unit, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val focus = LocalFocusManager.current
    var sent by remember(m.key) { mutableStateOf(false) }
    LaunchedEffect(sent) { if (sent) { delay(1800); sent = false } }
    val replyFocus = remember { FocusRequester() }
    fun reply(text: String, suggested: Boolean): Boolean {
        if (text.isBlank()) return false
        return NotificationDots.reply(ctx, m, text.trim(), suggested).also { if (it) { sent = true; focus.clearFocus() } }
    }
    Column(
        // swipe left: dismiss · swipe right: write a reply
        modifier.swipeActions(m.key, onLeft = { NotificationDots.dismiss(m) }, onRight = if (m.reply != null) ({ replyFocus.requestFocus() }) else null)
            .fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Fg.copy(alpha = 0.06f))
            .border(1.dp, Dim.copy(alpha = 0.25f), RoundedCornerShape(22.dp)).padding(18.dp),
    ) {
        // header: app · when · (+n)                                    ×
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon?.let { Image(it, null, Modifier.size(16.dp), colorFilter = IconFilter, alpha = 0.8f) }
            val ago = (System.currentTimeMillis() - m.time) / 60_000
            val whenText = if (ago < 1) stringResource(R.string.msg_now) else stringResource(R.string.msg_min, ago.toInt())
            BasicText("${appName.lowercase()}  ·  $whenText", Modifier.padding(start = 8.dp).weight(1f), style = SmallText.copy(fontSize = 13.sp), maxLines = 1)
            if (more > 0) BasicText(
                "+$more", Modifier.clickable(interactionSource = null, indication = null) { onMore() }.padding(horizontal = 10.dp),
                style = SmallText.copy(fontSize = 13.sp, color = Fg),
            )
            val c = Dim
            Canvas(Modifier.size(28.dp).clip(CircleShape).clickable { NotificationDots.dismiss(m) }.padding(9.dp)) {
                drawLine(c, Offset.Zero, Offset(size.width, size.height), 1.5.dp.toPx(), StrokeCap.Round)
                drawLine(c, Offset(size.width, 0f), Offset(0f, size.height), 1.5.dp.toPx(), StrokeCap.Round)
            }
        }
        // who and what: tap opens the chat
        Column(Modifier.padding(top = 8.dp).clickable(interactionSource = null, indication = null) { NotificationDots.send(ctx, m.open) }) {
            BasicText(m.title, style = RowText.copy(fontSize = 18.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (m.text.isNotBlank()) BasicText(
                m.text, Modifier.padding(top = 4.dp), style = SmallText.copy(color = Fg.copy(alpha = 0.8f), letterSpacing = 0.3.sp),
                maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
        }
        // the app's actions (filled) and suggested replies (outlined)
        if (m.actions.isNotEmpty() || (m.reply != null && m.suggestions.isNotEmpty())) FlowRow(
            Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            m.actions.forEach { a -> Chip(a.title.toString().lowercase(), filled = true) { NotificationDots.send(ctx, a.actionIntent) } }
            if (m.reply != null) m.suggestions.forEach { s -> Chip(s.toString(), filled = false) { reply(s.toString(), suggested = true) } }
        }
        // free reply → the app's own reply action (swipe the card right to jump here)
        if (m.reply != null) ReplyField(m.key, sent, Modifier.padding(top = 14.dp), replyFocus) { reply(it, suggested = false) }
    }
}

/** Pill text field with a paper-plane button; [onSend] returns true when the app took the reply. */
@Composable
internal fun ReplyField(key: Any?, sent: Boolean, modifier: Modifier = Modifier, focus: FocusRequester = remember { FocusRequester() }, onSend: (String) -> Boolean) {
    var draft by remember(key) { mutableStateOf("") }
    fun go() { if (draft.isNotBlank() && onSend(draft.trim())) draft = "" }
    AnimatedContent(sent, modifier, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) }, label = "sent") { done ->
        Row(
            Modifier.fillMaxWidth().border(1.dp, Dim.copy(alpha = 0.4f), Pill).padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (done) BasicText(stringResource(R.string.msg_sent), Modifier.padding(vertical = 11.dp), style = SmallText.copy(color = Fg))
            else {
                BasicTextField(
                    draft, { draft = it }, Modifier.weight(1f).padding(vertical = 11.dp).focusRequester(focus),
                    textStyle = SmallText.copy(color = Fg, letterSpacing = 0.3.sp), cursorBrush = SolidColor(Fg),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { go() }),
                    decorationBox = { inner -> Box { if (draft.isEmpty()) BasicText(stringResource(R.string.msg_reply), style = SmallText); inner() } },
                )
                // paper-plane arrow
                val c = if (draft.isBlank()) Dim else Fg
                Canvas(Modifier.size(36.dp).clip(CircleShape).clickable { go() }.padding(10.dp)) {
                    val w = 1.5.dp.toPx()
                    val (l, t, r, b) = listOf(0f, 0f, size.width, size.height)
                    drawLine(c, Offset(l, t), Offset(r, b / 2), w, StrokeCap.Round)
                    drawLine(c, Offset(r, b / 2), Offset(l, b), w, StrokeCap.Round)
                    drawLine(c, Offset(l, b), Offset(r * 0.3f, b / 2), w, StrokeCap.Round)
                    drawLine(c, Offset(r * 0.3f, b / 2), Offset(l, t), w, StrokeCap.Round)
                    drawLine(c, Offset(r * 0.3f, b / 2), Offset(r, b / 2), w, StrokeCap.Round)
                }
            }
        }
    }
}

/**
 * A notification opened inside its app's row: app name (tap opens it in the app) and ×, the conversation —
 * group / contact with its picture, then each message with the sender's picture — and the reply field.
 */
@Composable
internal fun NotificationCard(
    p: Preview, appName: String, icon: ImageBitmap?, ago: String, focusReply: Boolean,
    onOpen: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    val focus = remember { FocusRequester() }
    var sent by remember(p.key) { mutableStateOf(false) }
    LaunchedEffect(sent) { if (sent) { delay(1800); sent = false } }
    if (focusReply && p.reply != null) LaunchedEffect(Unit) { focus.requestFocus() } // swiped right: straight to typing
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Fg.copy(alpha = 0.06f))
            .border(1.dp, Dim.copy(alpha = 0.25f), RoundedCornerShape(22.dp)).padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clickable(interactionSource = null, indication = null, onClick = onOpen), verticalAlignment = Alignment.CenterVertically) {
                icon?.let { Image(it, null, Modifier.size(16.dp), colorFilter = IconFilter, alpha = 0.8f) }
                BasicText(appName, Modifier.padding(start = 8.dp), style = SmallText.copy(color = Fg, fontSize = 14.sp), maxLines = 1)
                if (!p.group) BasicText("  ·  $ago", style = SmallText.copy(fontSize = 13.sp))
            }
            val c = Dim
            Canvas(Modifier.size(28.dp).clip(CircleShape).clickable(onClick = onDismiss).padding(9.dp)) {
                drawLine(c, Offset.Zero, Offset(size.width, size.height), 1.5.dp.toPx(), StrokeCap.Round)
                drawLine(c, Offset(size.width, 0f), Offset(0f, size.height), 1.5.dp.toPx(), StrokeCap.Round)
            }
        }
        val me = stringResource(R.string.me)
        // the conversation scrolls inside the card (newest at the bottom), so the reply field never gets pushed away
        val convo = androidx.compose.foundation.rememberScrollState()
        LaunchedEffect(p.lines.size) { convo.scrollTo(convo.maxValue) }
        Column(
            Modifier.padding(top = 12.dp).heightIn(max = 240.dp).verticalScroll(convo)
                .clickable(interactionSource = null, indication = null, onClick = onOpen),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // group chat or plain notification: the conversation / title on top
            if (p.group || p.lines.isEmpty()) Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(p.avatar)
                BasicText("${p.title}${if (p.group) "  ·  $ago" else ""}", Modifier.padding(start = 12.dp), style = RowText.copy(fontSize = 16.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (p.lines.isEmpty()) {
                if (p.text.isNotBlank()) BasicText(p.text, style = SmallText.copy(color = Fg.copy(alpha = 0.8f)), maxLines = 8, overflow = TextOverflow.Ellipsis)
            } else p.lines.forEach { l ->
                Row {
                    Avatar(l.icon ?: if (!p.group && l.who != null) p.avatar else null)
                    Column(Modifier.padding(start = 12.dp)) {
                        BasicText(l.who ?: me, style = RowText.copy(fontSize = 15.sp), maxLines = 1)
                        BasicText(l.text, style = SmallText.copy(color = Fg.copy(alpha = 0.8f), fontSize = 14.sp), maxLines = 4, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (p.reply != null) ReplyField(p.key, sent, Modifier.padding(top = 14.dp), focus) { text ->
            NotificationDots.reply(ctx, p.reply, text, fromSuggestion = false).also { if (it) sent = true }
        }
    }
}

/** Round contact / group picture, or a thin drawn person when there's none. */
@Composable
private fun Avatar(icon: android.graphics.drawable.Icon?) {
    val ctx = LocalContext.current
    val px = with(androidx.compose.ui.platform.LocalDensity.current) { 28.dp.roundToPx() }
    val bmp = remember(icon) {
        icon?.let { runCatching { it.loadDrawable(ctx) }.getOrNull() }?.let { d ->
            android.graphics.Bitmap.createBitmap(px, px, android.graphics.Bitmap.Config.ARGB_8888).also { d.setBounds(0, 0, px, px); d.draw(android.graphics.Canvas(it)) }.asImageBitmap()
        }
    }
    if (bmp != null) Image(bmp, null, Modifier.size(28.dp).clip(CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop, colorFilter = IconFilter)
    else {
        val c = Dim
        Canvas(Modifier.size(28.dp).border(1.dp, Dim.copy(alpha = 0.5f), CircleShape).padding(7.dp)) {
            val w = 1.3.dp.toPx()
            drawCircle(c, size.width * 0.22f, Offset(size.width / 2, size.height * 0.3f), style = androidx.compose.ui.graphics.drawscope.Stroke(w))
            drawArc(c, 200f, 140f, false, Offset(size.width * 0.12f, size.height * 0.62f), androidx.compose.ui.geometry.Size(size.width * 0.76f, size.height * 0.7f), style = androidx.compose.ui.graphics.drawscope.Stroke(w, cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun Chip(label: String, filled: Boolean, onClick: () -> Unit) = BasicText(
    label,
    Modifier.clip(Pill)
        .then(if (filled) Modifier.background(Fg.copy(alpha = 0.08f)) else Modifier.border(1.dp, Dim.copy(alpha = 0.5f), Pill))
        .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp),
    style = SmallText.copy(color = Fg, fontSize = 14.sp, letterSpacing = 0.5.sp),
    maxLines = 1,
)
