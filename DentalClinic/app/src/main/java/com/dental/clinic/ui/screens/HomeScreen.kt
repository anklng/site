package com.dental.clinic.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.dental.clinic.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToBooking: () -> Unit,
    onNavigateToAppointments: () -> Unit,
    onNavigateToDoctors: () -> Unit,
    onNavigateToServices: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Шапка-герой ──
        HeroHeader()

        // ── Быстрые действия ──
        Spacer(Modifier.height(20.dp))
        Text(
            "Быстрые действия",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Filled.CalendarMonth,
                label = "Записаться\nна приём",
                color = DentalBlue,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToBooking
            )
            QuickActionCard(
                icon = Icons.Filled.Assignment,
                label = "Мои\nзаписи",
                color = DentalMint,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToAppointments
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Filled.People,
                label = "Наши\nврачи",
                color = Color(0xFF7B1FA2),
                modifier = Modifier.weight(1f),
                onClick = onNavigateToDoctors
            )
            QuickActionCard(
                icon = Icons.Filled.MedicalServices,
                label = "Услуги\nклиники",
                color = DentalOrange,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToServices
            )
        }

        // ── О клинике ──
        Spacer(Modifier.height(24.dp))
        Text(
            "О клинике",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        ClinicInfoSection()

        // ── Преимущества ──
        Spacer(Modifier.height(24.dp))
        Text(
            "Почему выбирают нас",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        AdvantagesSection()

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun HeroHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(DentalBlueDark, DentalBlue)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocalHospital, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "DentalCare",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Здоровая улыбка — наша забота",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f)
            )
        }

        // Декоративный круг
        Box(
            modifier = Modifier
                .size(140.dp)
                .offset(x = 280.dp, y = (-20).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f))
        )
        Box(
            modifier = Modifier
                .size(80.dp)
                .offset(x = 300.dp, y = 80.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.04f))
        )
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .aspectRatio(1.1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun ClinicInfoSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ClinicInfoRow(Icons.Filled.LocationOn,   "Адрес",    "ул. Ленина, 42, каб. 101–210")
            Divider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ClinicInfoRow(Icons.Filled.Phone,        "Телефон",  "+7 (495) 123-45-67")
            Divider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ClinicInfoRow(Icons.Filled.Schedule,     "Режим",    "Пн–Сб: 8:00–20:00  •  Вс: 9:00–17:00")
            Divider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ClinicInfoRow(Icons.Filled.Star,         "Рейтинг",  "4.9 / 5.0  •  более 2 000 отзывов")
        }
    }
}

@Composable
private fun ClinicInfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = DentalBlue, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = DentalGray)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AdvantagesSection() {
    val items = listOf(
        Triple(Icons.Filled.VerifiedUser, "Опытные врачи", "Все специалисты с опытом от 5 лет"),
        Triple(Icons.Filled.Healing,      "Современное оборудование", "Цифровой рентген, 3D-томограф"),
        Triple(Icons.Filled.Payments,     "Честные цены",  "Без скрытых доплат, рассрочка"),
        Triple(Icons.Filled.SentimentSatisfied, "Без боли", "Качественная анестезия")
    )
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { (icon, title, desc) ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DentalMintLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, null, tint = DentalMint, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(desc,  style = MaterialTheme.typography.bodySmall,  color = DentalGray)
                    }
                }
            }
        }
    }
}
