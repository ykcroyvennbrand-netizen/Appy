package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.LocalStrings
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.HeartRed
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.MuftiPlaybackStatus
import com.example.voice.MuftiVoiceState

@Composable
fun MuftiVoicePlayerBar(
    voiceState: MuftiVoiceState,
    onPauseOrResume: () -> Unit,
    onStop: () -> Unit,
    onCycleSpeed: () -> Unit,
    onDismissMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val visible = voiceState.isSpeakingOrPaused ||
        voiceState.status == MuftiPlaybackStatus.UNAVAILABLE ||
        voiceState.status == MuftiPlaybackStatus.ERROR ||
        !voiceState.statusMessage.isNullOrBlank()

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        val isUnavailableOrError = voiceState.status == MuftiPlaybackStatus.UNAVAILABLE ||
            voiceState.status == MuftiPlaybackStatus.ERROR

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isUnavailableOrError) GoldSoft else MintTintSurface,
            border = BorderStroke(1.dp, if (isUnavailableOrError) GoldBorder else MintBorder),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("mufti_voice_player_bar")
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (voiceState.isSpeakingOrPaused) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                when (voiceState.status) {
                                    MuftiPlaybackStatus.PREPARING -> {
                                        CircularProgressIndicator(
                                            color = PureWhite,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    MuftiPlaybackStatus.SPEAKING -> {
                                        Icon(
                                            Icons.Rounded.GraphicEq,
                                            contentDescription = strings.voiceSpeakingBadge,
                                            tint = PureWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    else -> {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = strings.voicePausedBadge,
                                            tint = PureWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                val badge = when (voiceState.status) {
                                    MuftiPlaybackStatus.PREPARING -> strings.voicePreparingBadge
                                    MuftiPlaybackStatus.SPEAKING -> strings.voiceSpeakingBadge
                                    MuftiPlaybackStatus.PAUSED -> strings.voicePausedBadge
                                    else -> strings.voiceNowPlayingLabel
                                }
                                val chunkLabel = if (voiceState.totalChunks > 1 && voiceState.currentChunkIndex > 0) {
                                    "$badge • ${voiceState.currentChunkIndex}/${voiceState.totalChunks}"
                                } else {
                                    badge
                                }
                                Text(
                                    text = chunkLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDark,
                                    maxLines = 1
                                )
                                Text(
                                    text = voiceState.activeTitle.ifBlank { strings.voiceNowPlayingLabel },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Surface(
                                onClick = onCycleSpeed,
                                shape = RoundedCornerShape(10.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("voice_speed_button")
                            ) {
                                Text(
                                    text = "${voiceState.speechRate}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(
                                onClick = onPauseOrResume,
                                modifier = Modifier.testTag("voice_pause_resume_button")
                            ) {
                                Icon(
                                    imageVector = if (voiceState.status == MuftiPlaybackStatus.SPEAKING) {
                                        Icons.Rounded.Pause
                                    } else {
                                        Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = if (voiceState.status == MuftiPlaybackStatus.SPEAKING) {
                                        strings.voicePause
                                    } else {
                                        strings.voiceResume
                                    },
                                    tint = EmeraldPrimary
                                )
                            }
                            IconButton(
                                onClick = onStop,
                                modifier = Modifier.testTag("voice_stop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = strings.voiceStop,
                                    tint = HeartRed
                                )
                            }
                        }
                    }
                }

                val notice = voiceState.statusMessage
                if (!notice.isNullOrBlank()) {
                    if (voiceState.isSpeakingOrPaused) {
                        Spacer(Modifier.height(4.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUnavailableOrError) GoldAccent else EmeraldDark,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissMessage,
                            modifier = Modifier.testTag("voice_dismiss_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.cancelButton,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
