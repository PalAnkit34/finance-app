package com.finfree.app.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finfree.app.presentation.theme.*

@Composable
fun TermsOfServiceScreen(
    onBack: () -> Unit = {},
    onAccepted: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var termsAccepted by remember { mutableStateOf(false) }
    var privacyAccepted by remember { mutableStateOf(false) }

    // Track if user has scrolled enough (read the content)
    val hasScrolledEnough by remember {
        derivedStateOf {
            scrollState.maxValue == 0 || scrollState.value >= scrollState.maxValue * 0.7
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkBackground, DarkSurface)))
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
            }
            Text(
                "Terms & Privacy",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        // Subtitle
        Text(
            text = "Please scroll through and read our Terms of Service and Privacy Policy to create your account.",
            color = TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            lineHeight = 20.sp
        )

        // Scroll progress indicator
        if (scrollState.maxValue > 0) {
            val progress = scrollState.value.toFloat() / scrollState.maxValue.toFloat()
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = EmeraldPrimary,
                trackColor = DarkSurfaceVariant,
            )
        }

        // Scrollable content - Terms + Privacy combined
        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface.copy(alpha = 0.7f)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(scrollState)
                    .padding(20.dp)
            ) {
                // ===== TERMS OF SERVICE SECTION =====
                Text(
                    text = "📜 Terms of Service",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Last Updated: March 2026",
                    fontSize = 12.sp,
                    color = TextSecondary.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                TermsSectionTitle("1. Acceptance of Terms")
                TermsSectionBody("By downloading, installing, or using the FinFree application (\"App\"), you agree to be bound by these Terms of Service. If you do not agree, do not use the App.")

                TermsSectionTitle("2. Description of Service")
                TermsSectionBody("FinFree is a personal finance management application that helps users track expenses, set budgets, save goals, and gain financial insights. The App is provided \"as is\" for personal, non-commercial use.")

                TermsSectionTitle("3. User Accounts")
                TermsSectionBody("• You must provide accurate information when creating an account.\n• You are responsible for maintaining the confidentiality of your login credentials.\n• You must be at least 18 years old to create an account.\n• One account per person is allowed.")

                TermsSectionTitle("4. User Conduct")
                TermsSectionBody("You agree NOT to:\n• Use the App for any illegal or unauthorized purpose.\n• Attempt to gain unauthorized access to other users' accounts.\n• Upload malicious code or interfere with the App's functionality.\n• Share false or misleading financial information.")

                TermsSectionTitle("5. Financial Data")
                TermsSectionBody("• FinFree does NOT provide financial advice. All information is for informational purposes only.\n• We are not responsible for financial decisions made based on App data.\n• Transaction data accuracy depends on user input and linked services.")

                TermsSectionTitle("6. Intellectual Property")
                TermsSectionBody("All content, features, and functionality of the App are owned by FinFree and protected by intellectual property laws.")

                TermsSectionTitle("7. Termination")
                TermsSectionBody("We reserve the right to suspend or terminate your account at any time for violation of these terms.")

                TermsSectionTitle("8. Limitation of Liability")
                TermsSectionBody("FinFree shall not be liable for any indirect, incidental, or consequential damages arising from your use of the App.")

                TermsSectionTitle("9. Changes to Terms")
                TermsSectionBody("We may update these terms from time to time. Continued use of the App constitutes acceptance of updated terms.")

                TermsSectionTitle("10. Contact")
                TermsSectionBody("For questions about these Terms, contact us at support@finfree.app")

                // ===== DIVIDER =====
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(
                    color = EmeraldPrimary.copy(alpha = 0.3f),
                    thickness = 1.dp
                )
                Spacer(modifier = Modifier.height(24.dp))

                // ===== PRIVACY POLICY SECTION =====
                Text(
                    text = "🔒 Privacy Policy",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Last Updated: March 2026",
                    fontSize = 12.sp,
                    color = TextSecondary.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                TermsSectionTitle("1. Information We Collect")
                TermsSectionBody("• Personal Information: Name, phone number, email address.\n• Financial Data: Income, expenses, budgets, and goals you enter.\n• Device Information: Device type, OS version, app version.\n• Usage Data: How you interact with the App (screens visited, features used).")

                TermsSectionTitle("2. How We Use Your Information")
                TermsSectionBody("• To provide and improve the App's features.\n• To personalize your experience and provide insights.\n• To send you notifications (with your permission).\n• To ensure security and prevent fraud.")

                TermsSectionTitle("3. Data Storage & Security")
                TermsSectionBody("• Your data is stored securely using industry-standard encryption.\n• Financial data is stored locally on your device by default.\n• Cloud sync (optional) uses encrypted connections.\n• We never sell your personal data to third parties.")

                TermsSectionTitle("4. SMS Permissions")
                TermsSectionBody("• If you enable Auto Expense Tracking, we read bank transaction SMS to auto-detect expenses.\n• SMS data is processed locally on your device only.\n• We do NOT store or transmit your SMS content to our servers.")

                TermsSectionTitle("5. Third-Party Services")
                TermsSectionBody("We may use the following third-party services:\n• Firebase (Authentication, Analytics, Phone Verification)\n• Supabase (Cloud Storage, if enabled)")

                TermsSectionTitle("6. Data Sharing")
                TermsSectionBody("We do NOT share your personal or financial data with:\n• Advertisers\n• Data brokers\n• Any third party for marketing purposes")

                TermsSectionTitle("7. Your Rights")
                TermsSectionBody("You have the right to:\n• Access your personal data.\n• Delete your account and all associated data.\n• Export your financial data.\n• Opt out of analytics tracking.")

                TermsSectionTitle("8. Children's Privacy")
                TermsSectionBody("The App is not intended for children under 18. We do not knowingly collect data from minors.")

                TermsSectionTitle("9. Changes to This Policy")
                TermsSectionBody("We may update this Privacy Policy. We will notify you of significant changes through the App.")

                TermsSectionTitle("10. Contact Us")
                TermsSectionBody("For privacy concerns, contact us at privacy@finfree.app")

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // ===== BOTTOM SECTION: Checkboxes + Button =====
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkBackground.copy(alpha = 0.95f),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                // Terms checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = termsAccepted,
                        onCheckedChange = { termsAccepted = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = EmeraldPrimary,
                            uncheckedColor = TextSecondary,
                            checkmarkColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("I have read and agree to the ")
                            withStyle(SpanStyle(color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)) {
                                append("Terms of Service")
                            }
                        },
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }

                // Privacy checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = privacyAccepted,
                        onCheckedChange = { privacyAccepted = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = EmeraldPrimary,
                            uncheckedColor = TextSecondary,
                            checkmarkColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("I have read and agree to the ")
                            withStyle(SpanStyle(color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)) {
                                append("Privacy Policy")
                            }
                        },
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Hint if not scrolled
                if (!hasScrolledEnough) {
                    Text(
                        text = "↓ Scroll down to read the full content",
                        color = TextSecondary.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    )
                }

                Button(
                    onClick = onAccepted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    enabled = termsAccepted && privacyAccepted
                ) {
                    Text(
                        "I Accept & Continue",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TermsSectionTitle(title: String) {
    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White
    )
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun TermsSectionBody(body: String) {
    Text(
        text = body,
        fontSize = 13.sp,
        color = TextSecondary,
        lineHeight = 20.sp
    )
}
