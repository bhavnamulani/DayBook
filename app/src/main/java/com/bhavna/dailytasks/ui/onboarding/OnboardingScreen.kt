package com.bhavna.dailytasks.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhavna.dailytasks.ui.theme.Ink
import com.bhavna.dailytasks.ui.theme.InkSoft
import com.bhavna.dailytasks.ui.theme.Paper
import com.bhavna.dailytasks.ui.theme.RuleLine
import com.bhavna.dailytasks.ui.theme.Sage

@Composable
fun OnboardingScreen(onComplete: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(700))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(140.dp))

            Text(
                "DayBook",
                style = TextStyle(
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic,
                    color = Ink,
                    letterSpacing = 2.sp
                )
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Your personal daily companion",
                style = TextStyle(
                    fontSize = 14.sp,
                    color = InkSoft.copy(alpha = 0.6f),
                    fontStyle = FontStyle.Italic
                )
            )

            Spacer(Modifier.height(80.dp))

            Text(
                "What should we call you?",
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = Ink
                )
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = {
                    Text(
                        "Your name",
                        style = TextStyle(color = InkSoft.copy(alpha = 0.4f))
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Sage,
                    unfocusedBorderColor = RuleLine,
                    cursorColor = Ink,
                    focusedTextColor = Ink,
                    unfocusedTextColor = Ink
                ),
                textStyle = TextStyle(fontSize = 18.sp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(40.dp))

            Button(
                onClick = { onComplete(name.trim()) },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Sage,
                    contentColor = Paper,
                    disabledContainerColor = RuleLine.copy(alpha = 0.4f),
                    disabledContentColor = InkSoft.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    "Get Started",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    )
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "Your name stays on this device only.",
                style = TextStyle(
                    fontSize = 11.sp,
                    color = InkSoft.copy(alpha = 0.35f),
                    fontStyle = FontStyle.Italic
                )
            )
        }
    }
}
