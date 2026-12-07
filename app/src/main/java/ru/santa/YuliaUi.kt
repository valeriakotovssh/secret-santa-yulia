package ru.santa

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ───────── Дизайн «Юля»: бежевый фон, красная шапка, плотные заглавные заголовки, чёрные плоские кнопки ─────────
private val Red = Color(0xFFD04A4A)
private val RedHeader = Color(0xFFC94B4B)
private val Beige = Color(0xFFEDE6DA)
private val Tile = Color(0xFFF7F3EC)
private val Graphite = Color(0xFF2F2F2F)
private val Skin = Color(0xFFF4B6A6)

@OptIn(ExperimentalTextApi::class)
private fun oswald(w: Int) = Font(R.font.oswald, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

@OptIn(ExperimentalTextApi::class)
private fun manrope(w: Int) = Font(R.font.manrope, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

private val Oswald = FontFamily(oswald(500), oswald(700))
private val Manrope = FontFamily(manrope(400), manrope(600), manrope(800))

@Composable
fun FlavorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Red, onPrimary = Color.White, surface = Tile, onSurface = Graphite,
            background = Beige, onBackground = Graphite,
            outline = Color(0x552F2F2F), onSurfaceVariant = Color(0xFF7B746C),
        ),
        typography = MaterialTheme.typography.withFamily(Manrope),
        content = content,
    )
}

@Composable
fun FlavorScreens(vm: SantaViewModel, actions: Actions) {
    AnimatedContent(targetState = vm.screen, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "screen") { s ->
        when (s) {
            Screen.WELCOME -> Welcome(vm)
            Screen.LIST -> ListScreen(vm, actions)
            Screen.CONFIRM -> Confirm(vm, actions)
            Screen.RESULT -> Result(vm)
        }
    }
}

// ───────── Компоненты ─────────

/** Санта выглядывает из-за нижнего края. */
@Composable
private fun SantaPeek(modifier: Modifier) {
    Image(painterResource(R.drawable.art_santa_peek), null, modifier, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter)
}

@Composable
private fun BlackButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, container: Color = Graphite, content: Color = Color.White) {
    Box(
        modifier.alpha(if (enabled) 1f else 0.4f).height(56.dp).clip(RoundedCornerShape(6.dp)).background(container).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text.uppercase(), color = content, fontFamily = Oswald, fontWeight = FontWeight.Bold, fontSize = 17.sp, letterSpacing = 1.sp) }
}

@Composable
private fun Heading(parts: List<Pair<String, Color>>, size: Int, modifier: Modifier = Modifier) {
    val text = buildAnnotatedString {
        parts.forEachIndexed { i, (t, c) ->
            withStyle(SpanStyle(color = c)) { append(t.uppercase()) }
            if (i != parts.lastIndex) append("\n")
        }
    }
    Text(text, modifier, fontFamily = Oswald, fontWeight = FontWeight.Bold, fontSize = size.sp, lineHeight = (size * 1.18f).sp)
}

@Composable
private fun Header(title: String, subtitle: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(RedHeader).statusBarsPadding().padding(start = 16.dp, end = 20.dp, top = 10.dp, bottom = 44.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0x33FFFFFF)).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title.uppercase(), color = Color.White, fontFamily = Oswald, fontWeight = FontWeight.Bold, fontSize = 28.sp)
                Text(subtitle, color = Color(0xCCFFFFFF), fontSize = 13.sp)
            }
        }
    }
}

// ───────── Экраны ─────────

@Composable
private fun Welcome(vm: SantaViewModel) {
    Column(Modifier.fillMaxSize().background(Beige)) {
        Box(Modifier.fillMaxWidth().height(210.dp).background(RedHeader).statusBarsPadding(), contentAlignment = Alignment.TopCenter) {
            SantaPeek(Modifier.align(Alignment.BottomCenter).fillMaxWidth(0.85f).height(180.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 24.dp).padding(top = 20.dp, bottom = 24.dp)) {
            Heading(
                listOf("В этот" to Graphite, "Новый год" to Red, "Стань" to Graphite, "Тайным" to Graphite, "Сантой!" to Red),
                size = 50,
            )
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x332F2F2F)))
            Spacer(Modifier.height(12.dp))
            Text(buildAnnotatedString {
                append("Дари подарки своим ")
                withStyle(SpanStyle(fontWeight = FontWeight.Normal)) { append("близким") }
                append(" — анонимно.")
            }, color = Graphite, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(16.dp))
            BlackButton("Начать", { vm.next() }, Modifier.fillMaxWidth().navigationBarsPadding())
        }
    }
}

@Composable
private fun ListScreen(vm: SantaViewModel, actions: Actions) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(Beige)) {
        Header("Кто играет?", "Участников: ${vm.participants.size}") { vm.back() }
        Column(
            Modifier.padding(horizontal = 16.dp).offset(y = (-28).dp).shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Tile).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("ГОТОВ БЫТЬ САНТОЙ?", color = Red, fontFamily = Oswald, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            SantaTextField(name, { name = it; err = null }, "Имя", Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
            SantaTextField(phone, { phone = it; err = null }, "Телефон", Modifier.fillMaxWidth(), KeyboardType.Phone, RoundedCornerShape(10.dp))
            err?.let { Text(it, color = Red, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BlackButton("Добавить", {
                    err = vm.add(name, phone)
                    if (err == null) { name = ""; phone = "" }
                }, Modifier.weight(1f))
                BlackButton("Контакты",{ actions.pickContacts() }, Modifier.weight(1f).border(1.5.dp, Graphite, RoundedCornerShape(6.dp)), container = Color.Transparent, content = Graphite)
            }
        }
        Row(Modifier.padding(horizontal = 20.dp).offset(y = (-12).dp), verticalAlignment = Alignment.CenterVertically) {
            Text("УЧАСТНИКИ", Modifier.weight(1f), color = Graphite, fontFamily = Oswald, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("${vm.participants.size}", color = Red, fontWeight = FontWeight.ExtraBold)
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.participants.toList(), key = { it.phone }) { p ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Tile).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Red), contentAlignment = Alignment.Center) {
                        Text(initial(p.name), color = Color.White, fontFamily = Oswald, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.name, color = Graphite, fontWeight = FontWeight.ExtraBold)
                        Text(p.phone, color = Color(0xFF7B746C), fontSize = 12.sp)
                    }
                    Box(Modifier.size(40.dp).clip(CircleShape).clickable { vm.remove(p) }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Close, null, tint = Red)
                    }
                }
            }
        }
        Column(Modifier.padding(16.dp).safeDrawingPadding().padding(0.dp)) {
            if (!vm.canDraw) Text("Нужно минимум ${Draw.MIN_PARTICIPANTS} участника", Modifier.fillMaxWidth().padding(bottom = 8.dp), color = Red, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, textAlign = TextAlign.Center)
            BlackButton("Далее", { vm.next() }, Modifier.fillMaxWidth(), enabled = vm.canDraw)
        }
    }
}

@Composable
private fun Confirm(vm: SantaViewModel, actions: Actions) {
    Column(Modifier.fillMaxSize().background(Beige)) {
        Header("Всё готово?", "Последний шаг") { vm.back() }
        Column(Modifier.weight(1f).padding(horizontal = 16.dp).offset(y = (-28).dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Tile).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("УЧАСТНИКОВ: ${vm.participants.size}", color = Red, fontFamily = Oswald, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                listOf("Перемешаем случайно", "Подберём пары", "Разошлём SMS со ссылкой").forEachIndexed { i, t ->
                    val icon = listOf(R.drawable.icon_star, R.drawable.icon_gift, R.drawable.icon_hat)[i]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(icon), null, Modifier.size(44.dp), contentScale = ContentScale.Fit)
                        Spacer(Modifier.width(12.dp))
                        Text(t, color = Graphite, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text("Приложение нигде не покажет, кто кому дарит — даже тебе.", color = Color(0xFF7B746C), fontSize = 13.sp)
                SantaTextField(vm.pagesUrl, { vm.updateUrl(it) }, "Адрес страницы на GitHub Pages", Modifier.fillMaxWidth(), KeyboardType.Uri, RoundedCornerShape(10.dp))
            }
        }
        BlackButton("Разослать SMS", { actions.send() }, Modifier.fillMaxWidth().padding(16.dp).safeDrawingPadding(), container = Red)
    }
}

@Composable
private fun Result(vm: SantaViewModel) {
    Column(Modifier.fillMaxSize().background(RedHeader).safeDrawingPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (vm.sending || vm.failed.isNotEmpty()) SantaPeek(Modifier.fillMaxWidth(0.8f).height(170.dp))
        else Image(painterResource(R.drawable.art_santa_bubble), null, Modifier.fillMaxWidth(0.85f).height(190.dp), contentScale = ContentScale.Fit)
        Spacer(Modifier.weight(1f))
        if (vm.sending) {
            Heading(listOf("Отправляем" to Color.White), 44)
            Spacer(Modifier.height(10.dp))
            Text("${vm.progress} из ${vm.total}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(progress = { if (vm.total == 0) 0f else vm.progress / vm.total.toFloat() }, color = Color.White, trackColor = Color(0x44FFFFFF), modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape))
        } else if (vm.failed.isEmpty()) {
            Heading(listOf("Хо-хо-хо!" to Color.White, "Всё разослано" to Graphite), 44)
            Spacer(Modifier.height(10.dp))
            Text("С Новым годом! Пусть будет много счастья и радости.", color = Color.White, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            BlackButton("Новая игра", { vm.newGame() }, Modifier.fillMaxWidth())
        } else {
            Heading(listOf("Не всем дошло" to Color.White), 40)
            Spacer(Modifier.height(10.dp))
            Text(vm.failed.joinToString(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            BlackButton("Повторить", { vm.retryFailed() }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            BlackButton("К списку", { vm.newGame() }, Modifier.fillMaxWidth(), container = Color(0x33FFFFFF))
        }
        Spacer(Modifier.weight(1f))
    }
}
