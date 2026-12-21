package com.siqqeha7.lezved.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siqqeha7.lezved.core.theme.Ember
import com.siqqeha7.lezved.core.theme.EmberWash
import com.siqqeha7.lezved.core.theme.GoldFaint
import com.siqqeha7.lezved.core.theme.GoldLit
import com.siqqeha7.lezved.core.theme.Inert
import com.siqqeha7.lezved.core.theme.TextSecondary
import androidx.compose.ui.graphics.Color

@Composable
fun OptionChip(
    label: String,
    checked: Boolean,
    stateLabel: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onToggle)
            .semantics { stateDescription = stateLabel },
        shape = RoundedCornerShape(14.dp),
        color = if (checked) EmberWash else Color.Transparent,
        border = BorderStroke(if (checked) 1.5.dp else 1.dp, if (checked) Ember else GoldFaint)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(9.dp),
                shape = CircleShape,
                color = if (checked) Ember else Inert
            ) {}
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                color = if (checked) GoldLit else TextSecondary
            )
        }
    }
}
