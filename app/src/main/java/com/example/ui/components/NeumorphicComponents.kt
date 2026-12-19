package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.HeartRed
import com.example.ui.theme.HeartSoft
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Prevents accidental rapid double-taps from triggering duplicate navigation, quiz actions,
 * bookmarks, or network requests.
 */
@Composable
fun rememberDebouncedClick(
    cooldownMs: Long = 350L,
    onClick: () -> Unit
): () -> Unit {
    val latestOnClick by rememberUpdatedState(onClick)
    var lastTapTimeMs by remember { mutableLongStateOf(-1L) }
    return remember(cooldownMs) {
        {
            val now = android.os.SystemClock.elapsedRealtime()
            if (lastTapTimeMs < 0L || now - lastTapTimeMs >= cooldownMs) {
                lastTapTimeMs = now
                latestOnClick()
            }
        }
    }
}

private fun darkenForBevel(color: Color): Color = Color(
    red = (color.red * 0.72f).coerceIn(0f, 1f),
    green = (color.green * 0.72f).coerceIn(0f, 1f),
    blue = (color.blue * 0.72f).coerceIn(0f, 1f),
    alpha = color.alpha
)

@Composable
fun TactileSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SoftSurface,
    borderColor: Color = SubtleBorder,
    elevation: Dp = 3.dp,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "cardScale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color(0x180F172A),
                spotColor = Color(0x140F172A)
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Duolingo-inspired 3D tactile primary button with bottom lip bevel, spring press feedback,
 * built-in loading indicator, anti-double-tap guard, and 48.dp+ accessible target height.
 */
@Composable
fun TactilePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    containerColor: Color = EmeraldPrimary,
    testTag: String = "primary_button"
) {
    val interactive = enabled && !isLoading
    val debouncedClick = rememberDebouncedClick(onClick = onClick)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val isPressedActive = pressed && interactive

    val scale by animateFloatAsState(
        targetValue = if (isPressedActive) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 550f),
        label = "primaryBtnScale"
    )
    val pressOffset by animateDpAsState(
        targetValue = if (isPressedActive) 2.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
        label = "primaryBtnOffset"
    )

    val faceColor = if (enabled) containerColor else SubtleBorder
    val lipColor = when {
        !enabled -> Color(0xFFCBD5E1)
        containerColor == EmeraldPrimary -> EmeraldDeep
        else -> darkenForBevel(containerColor)
    }
    val labelColor = if (enabled) PureWhite else TextMuted
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .padding(bottom = 3.dp)
    ) {
        // 3D Bottom bevel lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(shape)
                .background(lipColor)
        )
        // Tactile face
        Surface(
            shape = shape,
            color = faceColor,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .offset(y = pressOffset)
                .clip(shape)
                .clickable(
                    enabled = interactive,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = ripple(color = PureWhite.copy(alpha = 0.25f)),
                    onClick = debouncedClick
                )
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = PureWhite,
                        strokeWidth = 2.2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = labelColor,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Crisp secondary / outlined button with tactile 2.dp bottom edge, spring press feedback,
 * selected highlight option, and accessible 48.dp+ touch height.
 */
@Composable
fun TactileOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    icon: ImageVector? = null,
    borderColor: Color = SubtleBorder,
    contentColor: Color = TextPrimary,
    testTag: String = "outlined_button"
) {
    val debouncedClick = rememberDebouncedClick(onClick = onClick)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val isPressedActive = pressed && enabled

    val scale by animateFloatAsState(
        targetValue = if (isPressedActive) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 550f),
        label = "outBtnScale"
    )
    val pressOffset by animateDpAsState(
        targetValue = if (isPressedActive) 1.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
        label = "outBtnOffset"
    )

    val effectiveBorder = when {
        !enabled -> SubtleBorder
        selected -> EmeraldPrimary
        else -> borderColor
    }
    val effectiveContainer = if (selected) MintTintSurface else PureWhite
    val effectiveContent = when {
        !enabled -> TextMuted
        selected -> EmeraldDark
        else -> contentColor
    }
    val lipColor = if (enabled) effectiveBorder.copy(alpha = 0.55f) else SubtleBorder
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .padding(bottom = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.dp)
                .clip(shape)
                .background(lipColor)
        )
        Surface(
            shape = shape,
            color = effectiveContainer,
            border = BorderStroke(1.5.dp, effectiveBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .offset(y = pressOffset)
                .clip(shape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = ripple(color = EmeraldPrimary.copy(alpha = 0.16f)),
                    onClick = debouncedClick
                )
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = effectiveContent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = effectiveContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Compact tactile pill for card actions (Listen / Pause / Copy / Save / Ask Mufti)
 * preserving an accessible >=48.dp touch region while keeping cards balanced.
 */
@Composable
fun TactileActionPill(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    accentColor: Color = EmeraldPrimary,
    activeContainerColor: Color = MintTintSurface,
    contentDescription: String = text,
    testTag: String? = null
) {
    val debouncedClick = rememberDebouncedClick(onClick = onClick)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 550f),
        label = "pillScale"
    )

    val border = if (isActive) accentColor else SubtleBorder
    val container = if (isActive) activeContainerColor else PureWhite
    val labelTint = if (isActive) accentColor else TextSecondary
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = accentColor.copy(alpha = 0.16f)),
                onClick = debouncedClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = shape,
            color = container,
            border = BorderStroke(1.dp, border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = labelTint,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = labelTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun IslamicQuizTopBar(
    streakCount: Long,
    xp: Long,
    hearts: Long? = null,
    unreadNotifications: Int,
    currentLanguage: AppLanguage,
    onToggleLanguage: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val strings = LocalStrings.current
    Surface(
        color = PureWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(R.drawable.app_logo),
                        contentDescription = strings.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, MintBorder, RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Streak pill
                    StatPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "$streakCount",
                        iconTint = GoldAccent,
                        bgColor = GoldSoft,
                        borderColor = GoldBorder,
                        contentDescription = strings.streakLabel
                    )
                    // XP pill
                    StatPill(
                        icon = Icons.Rounded.Star,
                        value = "$xp",
                        iconTint = EmeraldDark,
                        bgColor = MintTintSurface,
                        borderColor = MintBorder,
                        contentDescription = strings.xpLabel
                    )
                    if (hearts != null) {
                        StatPill(
                            icon = Icons.Rounded.Favorite,
                            value = "$hearts",
                            iconTint = HeartRed,
                            bgColor = HeartSoft,
                            borderColor = HeartSoft,
                            contentDescription = strings.heartsLabel
                        )
                    }
                    // Language switcher EN / বাং
                    Surface(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(12.dp),
                        color = SoftSurface,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("header_language_toggle")
                    ) {
                        Text(
                            text = currentLanguage.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    // Notifications bell
                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("header_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = strings.notificationsTitle,
                                tint = TextPrimary
                            )
                        }
                        if (unreadNotifications > 0) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp, end = 6.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(HeartRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (unreadNotifications > 9) "9+" else "$unreadNotifications",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(SubtleBorder)
            )
        }
    }
}

@Composable
fun StatPill(
    icon: ImageVector,
    value: String,
    iconTint: Color,
    bgColor: Color,
    borderColor: Color,
    contentDescription: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    TactileSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = SoftSurface,
        borderColor = SubtleBorder,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MintTintSurface)
                    .border(1.dp, MintBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                TactilePrimaryButton(
                    text = actionLabel,
                    onClick = onAction,
                    testTag = "empty_state_action"
                )
            }
        }
    }
}

fun categoryVectorIcon(iconName: String): ImageVector = when (iconName.lowercase()) {
    "quran", "menu_book" -> Icons.AutoMirrored.Rounded.MenuBook
    "hadith", "history_edu" -> Icons.Rounded.HistoryEdu
    "seerah", "mosque" -> Icons.Rounded.Mosque
    "prophets", "school" -> Icons.Rounded.School
    "fiqh", "explore" -> Icons.Rounded.Explore
    "dua", "volunteer_activism" -> Icons.Rounded.VolunteerActivism
    "akhlaq", "favorite" -> Icons.Rounded.Favorite
    "leaderboard" -> Icons.Rounded.Leaderboard
    "bookmark" -> Icons.Rounded.Bookmark
    "ai" -> Icons.Rounded.AutoAwesome
    else -> Icons.AutoMirrored.Rounded.MenuBook
}

@Composable
fun UserAvatarPlaceholder(
    name: String,
    modifier: Modifier = Modifier
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "I"
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(MintTintSurface)
            .border(1.5.dp, EmeraldPrimary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (name.isBlank()) {
            Icon(Icons.Rounded.Person, contentDescription = null, tint = EmeraldPrimary)
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark
            )
        }
    }
}
