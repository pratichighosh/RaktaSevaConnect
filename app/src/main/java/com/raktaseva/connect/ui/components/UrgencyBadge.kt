package com.raktaseva.connect.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raktaseva.connect.models.Urgency
import com.raktaseva.connect.ui.theme.*

@Composable
fun UrgencyBadge(
    urgency: Urgency,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (urgency) {
        Urgency.CRITICAL -> Pair(RedPrimary, Color.White)
        Urgency.HIGH -> Pair(AccentAmber, Color.White)
        Urgency.MEDIUM -> Pair(AccentBlue, Color.White)
        Urgency.LOW -> Pair(AccentGreen, Color.White)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = urgency.display.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
