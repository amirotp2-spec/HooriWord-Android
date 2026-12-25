package ir.hoorivazheh.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.hoorivazheh.audio.SoundEffects
import ir.hoorivazheh.data.ChapterInfo
import ir.hoorivazheh.data.CrosswordGenerator
import ir.hoorivazheh.data.GameConstants
import ir.hoorivazheh.data.LevelProgressEntry
import ir.hoorivazheh.data.LevelPuzzle
import ir.hoorivazheh.data.PersianUtils
import ir.hoorivazheh.data.WordDirection
import ir.hoorivazheh.ui.components.CoinBadge
import ir.hoorivazheh.ui.components.HintSheet
import ir.hoorivazheh.ui.components.RoundIconButton
import ir.hoorivazheh.ui.components.StarFieldBackdrop
import ir.hoorivazheh.ui.components.TactileButton
import ir.hoorivazheh.ui.theme.AppColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ToastTone { PRIMARY, TERTIARY, ERROR }
private data class FeedbackToast(val id: Long, val text: String, val tone: ToastTone)

@Composable
fun GameplayScreen(
    puzzle: LevelPuzzle,
    chapter: ChapterInfo,
    coins: Int,
    progress: LevelProgressEntry,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    soundEffects: SoundEffects,
    onBack: () -> Unit,
    onSpendCoins: (Int) -> Boolean,
    onEarnBonusCoins: (Int) -> Unit,
    onUpdateProgress: (LevelProgressEntry) -> Unit,
    onLevelSolved: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var wheelLetters by remember(puzzle.levelNumber) { mutableStateOf(puzzle.letters) }
    var selectedIndices by remember(puzzle.levelNumber) { mutableStateOf<List<Int>>(emptyList()) }
    var dragPointer by remember(puzzle.levelNumber) { mutableStateOf<Offset?>(null) }
    var isDragging by remember(puzzle.levelNumber) { mutableStateOf(false) }
    var hintSheetOpen by remember(puzzle.levelNumber) { mutableStateOf(false) }
    var toast by remember(puzzle.levelNumber) { mutableStateOf<FeedbackToast?>(null) }
    var toastCounter by remember { mutableStateOf(0L) }
    var completeScheduled by remember(puzzle.levelNumber) { mutableStateOf(false) }
    val shakeOffset = remember { Animatable(0f) }

    val currentWord = selectedIndices.joinToString("") { wheelLetters.getOrElse(it) { "" } }

    fun wordKeys(wordIdx: Int): List<String> {
        val pw = puzzle.words.getOrNull(wordIdx) ?: return emptyList()
        return List(pw.word.length) { i ->
            val r = if (pw.dir == WordDirection.H) pw.row else pw.row + i
            val c = if (pw.dir == WordDirection.H) pw.col + i else pw.col
            CrosswordGenerator.cellKey(r, c)
        }
    }

    fun showToast(text: String, tone: ToastTone) {
        val id = ++toastCounter
        toast = FeedbackToast(id, text, tone)
        scope.launch {
            delay(1800)
            if (toast?.id == id) toast = null
        }
    }

    fun reconcileFoundWords(found: Set<String>, revealed: Set<String>): Set<String> {
        val mutable = found.toMutableSet()
        puzzle.words.forEachIndexed { idx, pw ->
            if (pw.word !in mutable && wordKeys(idx).all { it in revealed }) {
                mutable.add(pw.word)
            }
        }
        return mutable
    }

    fun triggerCompleteIfDone(found: Set<String>) {
        if (!completeScheduled && found.size >= puzzle.words.size) {
            completeScheduled = true
            scope.launch {
                delay(480)
                onLevelSolved()
            }
        }
    }

    fun submitWord(rawWord: String) {
        val normalized = PersianUtils.normalizePersian(rawWord)
        selectedIndices = emptyList()
        dragPointer = null
        if (normalized.length < 2) return

        val matchedIdx = puzzle.words.indexOfFirst { PersianUtils.normalizePersian(it.word) == normalized }
        if (matchedIdx != -1) {
            val matchedWord = puzzle.words[matchedIdx].word
            if (matchedWord in progress.foundWords) {
                soundEffects.playAlreadyFound(soundEnabled)
                soundEffects.vibrate(15, vibrationEnabled)
                showToast("این کلمه قبلاً پیدا شده", ToastTone.TERTIARY)
                return
            }

            val nextRevealed = progress.revealedCells + wordKeys(matchedIdx)
            val nextFound = reconcileFoundWords(progress.foundWords + matchedWord, nextRevealed)
            soundEffects.playWordSuccess(soundEnabled)
            soundEffects.vibrate(25, vibrationEnabled)
            onUpdateProgress(progress.copy(foundWords = nextFound, revealedCells = nextRevealed))
            showToast("آفرین! «$matchedWord» ثبت شد", ToastTone.PRIMARY)
            triggerCompleteIfDone(nextFound)
            return
        }

        val isBonus = puzzle.bonusWords.any { PersianUtils.normalizePersian(it) == normalized }
        if (isBonus) {
            if (normalized in progress.bonusWordsFound) {
                soundEffects.playAlreadyFound(soundEnabled)
                showToast("این کلمه اضافی قبلاً ثبت شده", ToastTone.TERTIARY)
                return
            }
            soundEffects.playBonusWord(soundEnabled)
            soundEffects.vibrate(20, vibrationEnabled)
            onEarnBonusCoins(GameConstants.BONUS_WORD_COINS)
            onUpdateProgress(progress.copy(bonusWordsFound = progress.bonusWordsFound + normalized))
            showToast("کلمه اضافی! +${PersianUtils.toPersianDigits(GameConstants.BONUS_WORD_COINS)} سکه", ToastTone.TERTIARY)
            return
        }

        soundEffects.playWordError(soundEnabled)
        soundEffects.vibrate(35, vibrationEnabled)
        showToast("این کلمه در جدول نیست", ToastTone.ERROR)
        scope.launch {
            shakeOffset.snapTo(0f)
            for (delta in listOf(-10f, 10f, -6f, 6f, 0f)) {
                shakeOffset.animateTo(delta, tween(45))
            }
        }
    }

    fun shuffleWheel() {
        soundEffects.playShuffle(soundEnabled)
        soundEffects.vibrate(12, vibrationEnabled)
        selectedIndices = emptyList()
        dragPointer = null
        val next = wheelLetters.shuffled()
        wheelLetters = if (next == wheelLetters && wheelLetters.size > 1) {
            wheelLetters.drop(1) + wheelLetters.first()
        } else {
            next
        }
    }

    val latestLetters by rememberUpdatedState(wheelLetters)
    val latestSubmit by rememberUpdatedState(::submitWord)

    // Wheel geometry
    val wheelSizeDp = 256.dp
    val tileSizeDp = if (wheelLetters.size >= 6) 56.dp else 64.dp
    val radiusDp = if (wheelLetters.size >= 6) 88.dp else 84.dp
    val density = LocalDensity.current
    val wheelSizePx = with(density) { wheelSizeDp.toPx() }
    val centerPx = wheelSizePx / 2f
    val radiusPx = with(density) { radiusDp.toPx() }
    val tileRadiusHitPx = with(density) { (tileSizeDp / 2f).toPx() * 1.18f }

    val tileCentersPx = remember(wheelLetters.size, wheelSizePx, radiusPx) {
        List(wheelLetters.size) { i ->
            val angle = (-PI / 2.0) + (i * 2.0 * PI) / wheelLetters.size
            Offset(
                x = centerPx + (cos(angle) * radiusPx).toFloat(),
                y = centerPx + (sin(angle) * radiusPx).toFloat(),
            )
        }
    }

    fun findTileAt(pos: Offset): Int {
        for (i in tileCentersPx.indices) {
            val dx = pos.x - tileCentersPx[i].x
            val dy = pos.y - tileCentersPx[i].y
            if (dx * dx + dy * dy <= tileRadiusHitPx * tileRadiusHitPx) return i
        }
        return -1
    }

    val unrevealedKeys = remember(puzzle, progress.revealedCells) {
        puzzle.allCellKeys.filter { it !in progress.revealedCells }
    }
    val unsolvedWordIndices = remember(puzzle, progress.foundWords) {
        puzzle.words.indices.filter { puzzle.words[it].word !in progress.foundWords }
    }

    // Dynamic crossword cell size
    val maxDim = maxOf(puzzle.rows, puzzle.cols)
    val cellSizeDp = when {
        maxDim >= 7 -> 38.dp
        maxDim == 6 -> 42.dp
        else -> 48.dp
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Surface)
            .systemBarsPadding(),
    ) {
        StarFieldBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 1. Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundIconButton(
                    icon = Icons.Rounded.ArrowForward,
                    contentDescription = "بازگشت",
                    onClick = onBack,
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "مرحله ${PersianUtils.toPersianDigits(puzzle.levelNumber)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = AppColors.OnSurface,
                    )
                    Text(
                        text = "${chapter.title} • ${PersianUtils.toPersianDigits(progress.foundWords.size)} از ${PersianUtils.toPersianDigits(puzzle.words.size)} کلمه",
                        style = MaterialTheme.typography.labelSmall,
                        color = AppColors.OnSurfaceVariant,
                    )
                }

                CoinBadge(coins = coins)
            }

            // 2. Crossword Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(AppColors.SurfaceContainerLow)
                        .border(1.dp, AppColors.Outline, RoundedCornerShape(24.dp))
                        .padding(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (r in 0 until puzzle.rows) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (c in 0 until puzzle.cols) {
                                    val key = CrosswordGenerator.cellKey(r, c)
                                    val cell = puzzle.cellMap[key]
                                    if (cell == null) {
                                        Spacer(modifier = Modifier.size(cellSizeDp))
                                    } else {
                                        val isSolved = cell.wordIndices.any { puzzle.words[it].word in progress.foundWords }
                                        val isHinted = key in progress.revealedCells && !isSolved
                                        val bg = when {
                                            isSolved -> AppColors.Primary
                                            isHinted -> AppColors.Tertiary
                                            else -> AppColors.SurfaceContainer
                                        }
                                        val bevel = when {
                                            isSolved -> AppColors.PrimaryContainer
                                            isHinted -> AppColors.TertiaryContainer
                                            else -> AppColors.Outline
                                        }
                                        val textColor = when {
                                            isSolved -> AppColors.OnPrimary
                                            isHinted -> AppColors.OnTertiary
                                            else -> AppColors.OnSurface
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(cellSizeDp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(bevel),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(bottom = if (isSolved || isHinted) 4.dp else 2.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(bg)
                                                    .then(
                                                        if (!isSolved && !isHinted) {
                                                            Modifier.border(2.dp, AppColors.Outline, RoundedCornerShape(8.dp))
                                                        } else {
                                                            Modifier
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (isSolved || isHinted) {
                                                    Text(
                                                        text = cell.letter,
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = textColor,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Non-blocking feedback toast
                Box(modifier = Modifier.height(30.dp), contentAlignment = Alignment.Center) {
                    toast?.let { activeToast ->
                        val (bg, border, fg) = when (activeToast.tone) {
                            ToastTone.PRIMARY -> Triple(AppColors.PrimaryContainer, AppColors.Primary, AppColors.OnPrimaryContainer)
                            ToastTone.TERTIARY -> Triple(AppColors.TertiaryContainer, AppColors.Tertiary, AppColors.OnTertiaryContainer)
                            ToastTone.ERROR -> Triple(AppColors.SurfaceContainer, AppColors.Error, AppColors.Error)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(bg)
                                .border(1.dp, border, CircleShape)
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = activeToast.text,
                                style = MaterialTheme.typography.labelMedium,
                                color = fg,
                            )
                        }
                    }
                }
            }

            // 3. Current Word Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                        .widthIn(min = 148.dp)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(AppColors.Secondary)
                        .border(
                            width = 1.dp,
                            color = if (currentWord.isNotEmpty()) AppColors.Tertiary else AppColors.SecondaryContainer,
                            shape = CircleShape,
                        )
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = currentWord.ifEmpty { " " },
                        style = MaterialTheme.typography.headlineMedium,
                        color = AppColors.Tertiary,
                    )
                }
            }

            // 4. Circular Letter Wheel (drag + tap!)
            Box(
                modifier = Modifier
                    .size(wheelSizeDp)
                    .align(Alignment.CenterHorizontally)
                    .pointerInput(wheelLetters) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val startIdx = findTileAt(down.position)
                            if (startIdx == -1) return@awaitEachGesture

                            var draggedAcross = false
                            isDragging = true
                            dragPointer = down.position

                            val prevStart = selectedIndices
                            var localSelected = when {
                                prevStart.isEmpty() -> {
                                    soundEffects.playTileSelect(0, soundEnabled)
                                    soundEffects.vibrate(10, vibrationEnabled)
                                    listOf(startIdx)
                                }
                                prevStart.last() == startIdx -> prevStart
                                startIdx !in prevStart -> {
                                    soundEffects.playTileSelect(prevStart.size, soundEnabled)
                                    soundEffects.vibrate(10, vibrationEnabled)
                                    prevStart + startIdx
                                }
                                else -> {
                                    soundEffects.playTileSelect(0, soundEnabled)
                                    soundEffects.vibrate(10, vibrationEnabled)
                                    listOf(startIdx)
                                }
                            }
                            selectedIndices = localSelected

                            drag(down.id) { change ->
                                change.consume()
                                dragPointer = change.position
                                val hitIdx = findTileAt(change.position)
                                if (hitIdx != -1) {
                                    if (localSelected.size >= 2 && localSelected[localSelected.size - 2] == hitIdx) {
                                        draggedAcross = true
                                        soundEffects.playButtonTap(soundEnabled)
                                        localSelected = localSelected.dropLast(1)
                                        selectedIndices = localSelected
                                    } else if (hitIdx !in localSelected) {
                                        draggedAcross = true
                                        soundEffects.playTileSelect(localSelected.size, soundEnabled)
                                        soundEffects.vibrate(10, vibrationEnabled)
                                        localSelected = localSelected + hitIdx
                                        selectedIndices = localSelected
                                    }
                                }
                            }

                            isDragging = false
                            dragPointer = null
                            if (draggedAcross && localSelected.size >= 2) {
                                val word = localSelected.joinToString("") { latestLetters.getOrElse(it) { "" } }
                                latestSubmit(word)
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                // Wheel housing + SVG-equivalent gold drag connector
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = AppColors.Secondary.copy(alpha = 0.85f),
                        radius = size.minDimension / 2f,
                    )
                    drawCircle(
                        color = AppColors.SecondaryContainer,
                        radius = size.minDimension / 2f - 1.dp.toPx(),
                        style = Stroke(width = 2.dp.toPx()),
                    )

                    if (selectedIndices.isNotEmpty()) {
                        val path = Path()
                        val first = tileCentersPx[selectedIndices.first()]
                        path.moveTo(first.x, first.y)
                        for (i in 1 until selectedIndices.size) {
                            val pt = tileCentersPx[selectedIndices[i]]
                            path.lineTo(pt.x, pt.y)
                        }
                        if (isDragging && dragPointer != null) {
                            path.lineTo(dragPointer!!.x, dragPointer!!.y)
                        }
                        drawPath(
                            path = path,
                            color = AppColors.Tertiary.copy(alpha = 0.88f),
                            style = Stroke(
                                width = 8.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }
                }

                // Subtle center shuffle button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(AppColors.SurfaceContainer.copy(alpha = 0.75f))
                        .border(1.dp, AppColors.Outline, CircleShape)
                        .clickable { shuffleWheel() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "به‌هم‌ریختن حروف",
                        tint = AppColors.OnSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }

                // Letter tiles around wheel
                wheelLetters.forEachIndexed { idx, letter ->
                    val center = tileCentersPx[idx]
                    val tileHalfPx = with(density) { (tileSizeDp / 2f).toPx() }
                    val isSelected = idx in selectedIndices

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset {
                                IntOffset(
                                    (center.x - tileHalfPx).roundToInt(),
                                    (center.y - tileHalfPx).roundToInt(),
                                )
                            }
                            .size(tileSizeDp)
                            .clip(CircleShape)
                            .background(if (isSelected) AppColors.TertiaryContainer else AppColors.TileEdge),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 4.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) AppColors.Tertiary else AppColors.TileFace),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isSelected) AppColors.OnTertiary else AppColors.OnTileFace,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 5. Controls: Submit, Shuffle, Clear, Hint
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TactileButton(
                    text = "ثبت کلمه",
                    onClick = { submitWord(currentWord) },
                    enabled = currentWord.length >= 2,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SmallActionButton(
                        icon = Icons.Rounded.Shuffle,
                        label = "به‌هم‌ریختن حروف",
                        onClick = { shuffleWheel() },
                        modifier = Modifier.weight(1f),
                    )
                    SmallActionButton(
                        icon = Icons.Rounded.Backspace,
                        label = "پاک کردن",
                        onClick = {
                            if (selectedIndices.isNotEmpty()) {
                                soundEffects.playButtonTap(soundEnabled)
                                selectedIndices = selectedIndices.dropLast(1)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    TactileButton(
                        text = "راهنما",
                        onClick = {
                            soundEffects.playButtonTap(soundEnabled)
                            hintSheetOpen = true
                        },
                        containerColor = AppColors.Tertiary,
                        bevelColor = AppColors.TertiaryContainer,
                        contentColor = AppColors.OnTertiary,
                        leadingIcon = Icons.Rounded.Lightbulb,
                        height = 44.dp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (hintSheetOpen) {
        HintSheet(
            coins = coins,
            hasUnrevealedLetter = unrevealedKeys.isNotEmpty(),
            hasUnsolvedWord = unsolvedWordIndices.isNotEmpty(),
            onDismiss = { hintSheetOpen = false },
            onRevealLetter = {
                if (unrevealedKeys.isNotEmpty() && onSpendCoins(GameConstants.HINT_LETTER_COST)) {
                    val picked = unrevealedKeys.random()
                    val nextRevealed = progress.revealedCells + picked
                    val nextFound = reconcileFoundWords(progress.foundWords, nextRevealed)
                    soundEffects.playHintReveal(soundEnabled)
                    soundEffects.vibrate(22, vibrationEnabled)
                    onUpdateProgress(progress.copy(foundWords = nextFound, revealedCells = nextRevealed))
                    hintSheetOpen = false
                    showToast("یک حرف در جدول نمایان شد", ToastTone.TERTIARY)
                    triggerCompleteIfDone(nextFound)
                }
            },
            onRevealWord = {
                if (unsolvedWordIndices.isNotEmpty() && onSpendCoins(GameConstants.HINT_WORD_COST)) {
                    val targetIdx = unsolvedWordIndices.random()
                    val targetWord = puzzle.words[targetIdx].word
                    val nextRevealed = progress.revealedCells + wordKeys(targetIdx)
                    val nextFound = reconcileFoundWords(progress.foundWords + targetWord, nextRevealed)
                    soundEffects.playHintReveal(soundEnabled)
                    soundEffects.vibrate(28, vibrationEnabled)
                    onUpdateProgress(progress.copy(foundWords = nextFound, revealedCells = nextRevealed))
                    hintSheetOpen = false
                    showToast("کلمه «$targetWord» نمایان شد", ToastTone.PRIMARY)
                    triggerCompleteIfDone(nextFound)
                }
            },
        )
    }
}

@Composable
private fun SmallActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.SurfaceContainer)
            .border(1.dp, AppColors.Outline, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppColors.OnSurface,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.size(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AppColors.OnSurface,
            maxLines = 1,
        )
    }
}
