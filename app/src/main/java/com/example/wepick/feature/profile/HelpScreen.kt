package com.example.wepick.feature.profile

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import com.example.wepick.BuildConfig
import com.example.wepick.R
import com.example.wepick.ui.components.ScreenHeader
import com.example.wepick.ui.theme.CardYellow
import com.example.wepick.ui.theme.LavenderText
import com.example.wepick.ui.theme.Nunito
import com.example.wepick.ui.theme.White
import com.example.wepick.util.PRIVACY_POLICY_URL

private data class FaqItem(val question: String, val answer: String)

private val MinTouch = 48.dp

@Composable
fun HelpScreen(
    navController: NavHostController,
) {
    val context = LocalContext.current
    val contactEmail = stringResource(R.string.help_contact_email)

    val faqItems = listOf(
        FaqItem(stringResource(R.string.help_faq_q1), stringResource(R.string.help_faq_a1)),
        FaqItem(stringResource(R.string.help_faq_q2), stringResource(R.string.help_faq_a2)),
        FaqItem(stringResource(R.string.help_faq_q3), stringResource(R.string.help_faq_a3)),
        FaqItem(stringResource(R.string.help_faq_q4), stringResource(R.string.help_faq_a4)),
        FaqItem(stringResource(R.string.help_faq_q5), stringResource(R.string.help_faq_a5)),
        FaqItem(stringResource(R.string.help_faq_q6), stringResource(R.string.help_faq_a6)),
    )

    val noAppMessage = stringResource(R.string.help_no_app)

    // Открываем ссылку; если приложения для неё нет (нет почты / браузера), говорим об этом
    fun open(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, noAppMessage, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ScreenHeader(
            title = stringResource(R.string.profile_setting_help_title).uppercase(),
            onBack = { navController.popBackStack() }
        )

        GroupLabel(stringResource(R.string.help_group_faq))
        Group {
            faqItems.forEachIndexed { index, item ->
                if (index > 0) RowDivider()
                FaqRow(item.question, item.answer)
            }
        }

        GroupLabel(stringResource(R.string.help_group_contact))
        Group {
            SettingRow(
                icon = Icons.Default.Email,
                title = stringResource(R.string.help_contact_button),
                subtitle = contactEmail,
                modifier = Modifier.clickable(role = Role.Button) {
                    open(
                        Intent(Intent.ACTION_SENDTO, "mailto:$contactEmail".toUri())
                            .putExtra(Intent.EXTRA_SUBJECT, "WePick! support")
                    )
                }
            ) { ExternalIcon() }
        }

        GroupLabel(stringResource(R.string.help_group_about))
        Group {
            SettingRow(
                icon = Icons.Default.Shield,
                title = stringResource(R.string.help_privacy_policy),
                subtitle = null,
                modifier = Modifier.clickable(role = Role.Button) {
                    open(Intent(Intent.ACTION_VIEW, PRIVACY_POLICY_URL.toUri()))
                }
            ) { ExternalIcon() }
        }

        Text(
            text = stringResource(R.string.help_version, BuildConfig.VERSION_NAME),
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = LavenderText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            textAlign = TextAlign.Center
        )
    }
}

// Значок "открывается снаружи" справа в строках связи и политики
@Composable
private fun ExternalIcon() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
        contentDescription = null,
        tint = LavenderText,
        modifier = Modifier.size(18.dp)
    )
}

// Вопрос: тап раскрывает ответ под ним. Состояние переживает поворот
@Composable
private fun FaqRow(question: String, answer: String) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val state = stringResource(
        if (expanded) R.string.help_faq_expanded else R.string.help_faq_collapsed
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MinTouch)
                .clickable(role = Role.Button) { expanded = !expanded }
                .semantics { stateDescription = state }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = question,
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = if (expanded) CardYellow else White,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = if (expanded) CardYellow else LavenderText,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                text = answer,
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = LavenderText,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
            )
        }
    }
}
