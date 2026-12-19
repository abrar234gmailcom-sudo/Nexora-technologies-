package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.Certificate
import com.example.ui.components.NexoraBadge
import com.example.ui.components.NexoraCard
import com.example.ui.components.NexoraEmptyState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NexoraAccentCyan
import com.example.ui.theme.NexoraError
import com.example.ui.theme.NexoraMidnightBg
import com.example.ui.theme.NexoraPrimaryBlue
import com.example.ui.theme.NexoraSuccess
import com.example.viewmodel.VerificationState

@Composable
fun CertificatesScreen(
    certificates: List<Certificate>,
    verificationState: VerificationState,
    onBack: () -> Unit,
    onVerifyCode: (String) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    var verifyInput by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("Certificates & Verification", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Official Nexora Technologies Credentials",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Certificate Verification Portal
            item {
                NexoraCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = NexoraAccentCyan)
                            Spacer(Modifier.width(8.dp))
                            Text("Verify Certificate ID", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Enter any Nexora Certificate ID (e.g. NX-2026-AB12CD) to verify authenticity against the live Cloud Firestore registry.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = verifyInput,
                                onValueChange = { verifyInput = it },
                                placeholder = { Text("NX-2026-XXXXXX") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("certificate_verify_input")
                            )
                            Button(
                                onClick = { onVerifyCode(verifyInput) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("certificate_verify_button")
                            ) {
                                Text("Verify")
                            }
                        }

                        when (verificationState) {
                            VerificationState.Idle -> Unit
                            VerificationState.Searching -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Checking verification registry...", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is VerificationState.Found -> {
                                val rec = verificationState.record
                                Surface(
                                    color = NexoraSuccess.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, NexoraSuccess),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            "VERIFIED AUTHENTIC CREDENTIAL",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NexoraSuccess
                                        )
                                        Text(rec.studentName, style = MaterialTheme.typography.titleMedium)
                                        Text(rec.courseTitle, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            "Code: ${rec.certificateCode} • Issued ${rec.completionDateLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NexoraAccentCyan
                                        )
                                    }
                                }
                            }
                            is VerificationState.NotFound -> {
                                Text(
                                    text = "No certificate found matching '${verificationState.code}'.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexoraError
                                )
                            }
                            is VerificationState.Error -> {
                                Text(
                                    text = verificationState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexoraError
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("My Earned Certificates (${certificates.size})", style = MaterialTheme.typography.titleLarge)
            }

            if (certificates.isEmpty()) {
                item {
                    NexoraEmptyState(
                        icon = Icons.Filled.WorkspacePremium,
                        title = "No certificates earned yet",
                        subtitle = "Complete all lessons in a course or pass its final examination (60%+) to earn a verified Nexora certificate."
                    )
                }
            } else {
                items(certificates, key = { it.id }) { cert ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, NexoraAccentCyan.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(NexoraMidnightBg, Color(0xFF122344), NexoraMidnightBg)
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            NexoraBadge(text = "NEXORA TECHNOLOGIES • VERIFIED CERTIFICATE")
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "CERTIFICATE OF COMPLETION",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF94A3B8)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = cert.studentName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "has successfully completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = cert.courseTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = NexoraAccentCyan,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Instructor: ${cert.instructorName} • ${cert.completionDateLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                color = Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "ID: ${cert.certificateCode}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(cert.certificateCode))
                                        onShowSnackbar("Certificate ID copied: ${cert.certificateCode}")
                                    },
                                    border = BorderStroke(1.dp, NexoraAccentCyan),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = NexoraAccentCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Copy ID", color = NexoraAccentCyan)
                                }
                                Button(
                                    onClick = {
                                        val shareText = "Verified Nexora Technologies Certificate\n" +
                                            "Recipient: ${cert.studentName}\n" +
                                            "Course: ${cert.courseTitle}\n" +
                                            "Instructor: ${cert.instructorName}\n" +
                                            "Date: ${cert.completionDateLabel}\n" +
                                            "Verification ID: ${cert.certificateCode}"
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Nexora Certificate — ${cert.courseTitle}")
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Nexora Certificate"))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NexoraPrimaryBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
