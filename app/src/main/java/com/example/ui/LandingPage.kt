package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Order
import com.example.data.SupportMessage
import com.example.data.Testimonial
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingPageScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val testimonialsList by viewModel.testimonials.collectAsStateWithLifecycle(initialValue = emptyList())
    val ordersList by viewModel.orders.collectAsStateWithLifecycle(initialValue = emptyList())
    val supportMessages by viewModel.chatMessages.collectAsStateWithLifecycle(initialValue = emptyList())
    val isSupportTyping by viewModel.isSupportTyping.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showAddReviewDialog by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Landing, 1: Orders Tab

    // Countdown Timer simulation
    var timeLeftSeconds by remember { mutableIntStateOf(7200) } // 2 hours
    LaunchedEffect(Unit) {
        while (timeLeftSeconds > 0) {
            delay(1000)
            timeLeftSeconds--
        }
    }

    val hours = timeLeftSeconds / 3600
    val minutes = (timeLeftSeconds % 3600) / 60
    val seconds = timeLeftSeconds % 60
    val countdownText = String.format("%02d:%02d:%02d", hours, minutes, seconds)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // Static Footer for Order & Chat
            NavigationBar(
                containerColor = NavyDark,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "الرئيسية") },
                    label = { Text("الرئيسية", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GoldPremium,
                        selectedTextColor = GoldPremium,
                        indicatorColor = NavyLightSurface,
                        unselectedIconColor = GrayTextBody,
                        unselectedTextColor = GrayTextBody
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = {
                        BadgedBox(badge = {
                            if (ordersList.isNotEmpty()) {
                                Badge(containerColor = RedDiscount) {
                                    Text(ordersList.size.toString(), color = Color.White)
                                }
                            }
                        }) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = "طلباتي والضمان")
                        }
                    },
                    label = { Text("طلباتي والضمان", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GoldPremium,
                        selectedTextColor = GoldPremium,
                        indicatorColor = NavyLightSurface,
                        unselectedIconColor = GrayTextBody,
                        unselectedTextColor = GrayTextBody
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    openWhatsApp(context, "+201011753632", "أهلاً بك، أود الاستفسار عن جهاز إريكت برو المطور المتضمن ضمان 5 سنوات.")
                },
                containerColor = Color(0xFF25D366),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .testTag("whatsapp_floating_button")
            ) {
                // Draw WhatsApp Icon using custom design Vector
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = "تواصل مباشر واتساب",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Sticky Headers
            HeaderSection(context)

            if (activeTab == 0) {
                // Scrollable Landing Page
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(NavyBackground, NavyDark)
                            )
                        )
                ) {
                    // Urgent Discount Banner
                    CountdownBanner(countdownText)

                    // Hero Banner
                    HeroBannerSection {
                        // Scroll directly to order / checkout section
                        scope.launch {
                            scrollState.animateScrollTo(scrollState.maxValue)
                        }
                    }

                    // Gold 5-Year Warranty Badge Description
                    WarrantyBanner()

                    // Benefits Matrix (Grid)
                    BenefitsSection()

                    // Chatbot Support Section (Interactive)
                    SupportChatWidget(
                        messages = supportMessages,
                        isTyping = isSupportTyping,
                        onSendMessage = { viewModel.sendSupportMessage(it) },
                        onClearChat = { viewModel.clearChat() }
                    )

                    // Customer Testimonials
                    TestimonialsSection(
                        testimonials = testimonialsList,
                        onAddReviewClick = { showAddReviewDialog = true }
                    )

                    // Direct Delivery Trust Banner
                    SecureTrustIndicators()

                    // Ordering CheckOut Section
                    CheckoutFormSection(
                        onSubmitOrder = { name, phone, address, pMethod ->
                            viewModel.placeOrder(name, phone, address, pMethod)
                            activeTab = 1 // Switch to active orders tab for visual invoice
                        }
                    )
                }
            } else {
                // Orders & Warranty Status Tracking
                OrdersTabSection(ordersList)
            }
        }
    }

    if (showAddReviewDialog) {
        AddReviewDialog(
            onDismiss = { showAddReviewDialog = false },
            onSubmit = { name, rating, comment ->
                viewModel.submitReview(name, rating, comment)
                showAddReviewDialog = false
                Toast.makeText(context, "تم حفظ تجربتك الحقيقية؛ شكراً لثقتكم الغالية!", Toast.LENGTH_LONG).show()
            }
        )
    }
}

@Composable
fun HeaderSection(context: Context) {
    Surface(
        color = NavyDark,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Live Status indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(GreenSecure, CircleShape)
                )
                Text(
                    text = "الدعم متصل 24/7",
                    color = GreenSecure,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Central Branding
            Text(
                text = "جِهاز إِريكت پرو 🛡️",
                color = TealMedical,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            // Direct dial or WhatsApp
            IconButton(
                onClick = {
                    openWhatsApp(context, "+201011753632", "أريد معرفة تفاصيل أكثر بخصوص حجز جهاز إريكت برو.")
                }
            ) {
                Icon(
                    Icons.Default.Call,
                    contentDescription = "اتصل بنا",
                    tint = GoldPremium,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun CountdownBanner(countdownText: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(RedDiscount)
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Timer,
                contentDescription = "شحن مجاني",
                tint = Color.White,
                modifier = Modifier.padding(end = 8.dp).size(18.dp)
            )
            Text(
                text = "خصم 50% ينتهي قريباً! مجانًا شحن بطلب العرض الآن: ",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = countdownText,
                color = GoldPremium,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun HeroBannerSection(onOrderNowClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyLightSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Headline
            Text(
                text = "جهاز إريكت برو الأصلي 🏆",
                color = GoldPremium,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            
            Text(
                text = "تنشيط الأوعية الدموية وحل مشاكل الانتصاب طبيعياً وبأمان 100% طبي مصرح",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Spec Tag lines
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FeatureBadge(icon = Icons.Default.MedicalServices, label = "خامات طبية")
                FeatureBadge(icon = Icons.Default.ThumbUp, label = "آمن تماماً")
                FeatureBadge(icon = Icons.Default.RemoveModerator, label = "بدون عقاقير")
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Pricing Area
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyBackground.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(vertical = 12.dp, horizontal = 16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "السعر قبل العرض",
                        color = GrayTextBody,
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "3000 ج.م",
                        color = GrayTextBody,
                        fontSize = 15.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                }

                Spacer(modifier = Modifier.width(32.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "عرض اليوم (خصم 50%)",
                        color = RedDiscount,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "1499 ج.م فقط",
                        color = GoldPremium,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onOrderNowClick,
                colors = ButtonDefaults.buttonColors(containerColor = TealMedical),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("hero_order_button")
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = "اطلب الان")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "احصل عليه الآن - الدفع عند الاستلام",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "📦 شحن فوري سري ومجاني يصلك غداً لباب المنزل",
                color = GrayTextBody,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FeatureBadge(icon: ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .background(NavyBackground, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = TealMedical, modifier = Modifier.size(14.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun WarrantyBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = NavyDark.copy(alpha = 0.8f)),
        border = BorderStroke(1.dp, GoldPremium.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(GoldPremium.copy(alpha = 0.15f), CircleShape)
                    .border(2.dp, GoldPremium, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "5",
                        color = GoldPremium,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "أعوام",
                        color = GoldPremium,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ضمان ذهبي ممتد لمدة 5 أعوام",
                    color = GoldPremium,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "نحن واثقون بنسبة 100% من نجاح وسلامة جهاز إريكت برو المطور. الضمان يشمل استبدالاً مجانياً فورياً للجهاز وتوفير الدعم الهاتفي المستمر طيلة الأعوام الخمسة.",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun BenefitsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "لماذا تختار جهاز إريكت برو؟ 💡",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val benefits = listOf(
            Triple(Icons.Default.Favorite, "تنشيط الدورة الدموية طبيعياً", "يساعد بطريقة ميكانيكية وتفريغ مدروس على زيادة تدفق وقوة الدم في الأوعية الدموية بشكل مستمر وثابت."),
            Triple(Icons.Default.VerifiedUser, "خامات طبية آمنة 100%", "مصنوع بالكامل من السليكون الطبي المعقم والأكريليك المعتمد لتوفير تجربة مريحة وخالية تماماً من الالتهابات."),
            Triple(Icons.Default.Healing, "وداعاً للآثار الجانبية والعقاقير", "بديل طبي ممتاز لكل من يعاني من مشاكل الضغوط أو أمراض السكري والضغط التي تمنعهم من تناول المقويات الكيميائية التي تجهد الكلى والقلب."),
            Triple(Icons.Default.CardGiftcard, "تغليف مغلق وسرية بالغة لخصوصيتك", "توصيل الطرود يتم في غلاف متين ومبهم بالكامل دون كتابة اسم الجهاز على الغلاف الخارجي لسرية مطلقة.")
        )

        benefits.forEach { (icon, title, desc) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .background(NavyLightSurface.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .border(0.5.dp, TealMedical.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(TealMedical.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = TealMedical, modifier = Modifier.size(20.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = desc,
                        color = GrayTextBody,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SupportChatWidget(
    messages: List<SupportMessage>,
    isTyping: Boolean,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit
) {
    var txtInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyDark),
        border = BorderStroke(1.dp, TealMedical.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            // Title block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(36.dp).background(TealMedical, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color.White)
                    }
                    Column {
                        Text("استشاري الدعم الفني 24/7", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("متصل الآن لتلقي استفسارك السري", color = GreenSecure, fontSize = 10.sp)
                    }
                }
                
                TextButton(onClick = onClearChat) {
                    Text("مسح", color = RedDiscount, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Messages Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(NavyBackground, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                val scrollStateChat = rememberScrollState()
                LaunchedEffect(messages.size, isTyping) {
                    scrollStateChat.animateScrollTo(scrollStateChat.maxValue)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollStateChat),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    messages.forEach { msg ->
                        val isUser = msg.sender == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 2.dp,
                                            bottomEnd = if (isUser) 2.dp else 12.dp
                                        )
                                    )
                                    .background(if (isUser) TealMedical else NavyLightSurface)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .widthIn(max = 240.dp)
                            ) {
                                Text(
                                    text = msg.content,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    textAlign = TextAlign.Start
                                )
                            }
                        }
                    }

                    if (isTyping) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            Text(
                                "جاري الكتابة والمراجعة الطبيّة...",
                                color = GoldPremium,
                                fontSize = 10.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fast Predefined Action Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val questions = listOf("كم السعر؟", "كيف يعمل؟", "مدة الشحن؟", "الضمان؟", "هل هو آمن؟")
                questions.forEach { question ->
                    Box(
                        modifier = Modifier
                            .background(NavyLightSurface, RoundedCornerShape(12.dp))
                            .clickable {
                                onSendMessage(question)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(question, color = TealMedical, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Custom Input box
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = txtInput,
                    onValueChange = { txtInput = it },
                    placeholder = { Text("أكتب سؤالك السري والخاص هنا...", fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("support_chat_input"),
                    textStyle = TextStyle(fontSize = 13.sp, color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TealMedical,
                        unfocusedBorderColor = GrayTextBody.copy(alpha = 0.5f),
                        cursorColor = TealMedical
                    ),
                    maxLines = 2
                )

                IconButton(
                    onClick = {
                        if (txtInput.isNotBlank()) {
                            onSendMessage(txtInput)
                            txtInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(TealMedical, CircleShape)
                        .testTag("send_support_message_button")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "أرسل", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun TestimonialsSection(testimonials: List<Testimonial>, onAddReviewClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "تجارب حقيقية لعملائنا ⭐️",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = onAddReviewClick,
                colors = ButtonDefaults.buttonColors(containerColor = GoldPremium),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.testTag("add_testimonial_button")
            ) {
                Text("إضافة تجربتك", color = NavyDark, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        testimonials.take(5).forEach { testimonial ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("testimonial_item_card"),
                colors = CardDefaults.cardColors(containerColor = NavyLightSurface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = testimonial.userName,
                                color = GoldPremium,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (testimonial.isVerified) {
                                Box(
                                    modifier = Modifier
                                        .background(GreenSecure.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text("شراء مؤكد ✓", color = GreenSecure, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        Text(testimonial.date, color = GrayTextBody, fontSize = 10.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(5) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (index < testimonial.rating) GoldPremium else GrayTextBody.copy(alpha = 0.3f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = testimonial.comment,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SecureTrustIndicators() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(NavyDark, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrustItem(Icons.Default.Https, "دفع آمن واستلام")
        Divider(modifier = Modifier.width(1.dp).height(30.dp), color = GrayTextBody.copy(alpha = 0.3f))
        TrustItem(Icons.Default.Verified, "ضمان 5 أعوام")
        Divider(modifier = Modifier.width(1.dp).height(30.dp), color = GrayTextBody.copy(alpha = 0.3f))
        TrustItem(Icons.Default.VisibilityOff, "سرية وخصوصية 100%")
    }
}

@Composable
fun TrustItem(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = GoldPremium, modifier = Modifier.size(20.dp))
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CheckoutFormSection(onSubmitOrder: (String, String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("الدفع عند الاستلام") }

    var errors by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyLightSurface),
        border = BorderStroke(1.dp, GoldPremium.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "طلب شراء فوري آمن ومخفّض 🛡️🛒",
                color = GoldPremium,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start
            )
            Text(
                text = "سجل بياناتك للتوصيل السري والضمان. لن يظهر اسم المنتج على الطرد الكاشف.",
                color = GrayTextBody,
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (errors != null) {
                Text(
                    text = errors!!,
                    color = RedDiscount,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("الاسم الكريم بالكامل", fontSize = 12.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("order_name_input"),
                textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TealMedical,
                    focusedLabelColor = TealMedical
                )
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("رقم الهاتف المحمول (لتأكيد الشحن)", fontSize = 12.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("order_phone_input"),
                textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TealMedical,
                    focusedLabelColor = TealMedical
                )
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("العنوان بالتفصيل (المحافظة والمدينة والشارع)", fontSize = 12.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("order_address_input"),
                textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TealMedical,
                    focusedLabelColor = TealMedical
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("اختر طريقة الدفع المفضلة والآمنة:", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            val paymentMethods = listOf("الدفع عند الاستلام", "فودافون كاش", "تسهيل فيزا / ماستر كارد")
            
            paymentMethods.forEach { method ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { paymentMethod = method }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = paymentMethod == method,
                        onClick = { paymentMethod = method },
                        colors = RadioButtonDefaults.colors(selectedColor = GoldPremium)
                    )
                    Text(method, color = Color.White, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (name.isBlank() || phone.isBlank() || address.isBlank()) {
                        errors = "تنبيه: يرجى ملء حقول الاسم والهاتف والعنوان بالكامل لتسجيل طلبك والضمان!"
                    } else {
                        errors = null
                        onSubmitOrder(name, phone, address, paymentMethod)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPremium),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_order_button")
            ) {
                Text("تأكيد وحفظ الطلب وتفعيل الضمان 🛡️", color = NavyDark, fontSize = 14.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun OrdersTabSection(orders: List<Order>) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "طلبات الشراء والضمان المفعّل الخاص بك 🛡️💼",
            color = GoldPremium,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "هنا تفاصيل المشتريات المفعّلة على هذا الهاتف تحت مظلة كفالة الـ 5 سنوات.",
            color = GrayTextBody,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = GrayTextBody, modifier = Modifier.size(64.dp))
                    Text("لا توجد فواتير أو طلبات مفعلة بعد.", color = Color.White, fontSize = 14.sp)
                    Text("سجل بيانات الشراء في الصفحة الرئيسية لتتمتع بالضمان والتحصيل المتكامل.", color = GrayTextBody, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(orders) { order ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("order_item_receipt"),
                        colors = CardDefaults.cardColors(containerColor = NavyDark),
                        border = BorderStroke(1.dp, TealMedical)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "فاتورة: ${order.warrantyCode}",
                                    color = GoldPremium,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .background(GreenSecure.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("شحن سري نشط", color = GreenSecure, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = GrayTextBody.copy(alpha = 0.2f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Text("اسم العميل: ${order.customerName}", color = Color.White, fontSize = 12.sp)
                            Text("الهاتف: ${order.phone}", color = Color.White, fontSize = 12.sp)
                            Text("العنوان: ${order.address}", color = Color.White, fontSize = 12.sp)
                            Text("المبلغ: ${order.totalPrice} ج.م", color = GoldPremium, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("تاريخ الحجز: ${order.orderDate}", color = GrayTextBody, fontSize = 11.sp)
                            Text("طريقة السداد: ${order.paymentMethod}", color = GrayTextBody, fontSize = 11.sp)

                            Spacer(modifier = Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(NavyLightSurface, RoundedCornerShape(6.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = order.status,
                                    color = TealMedical,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    val text = "مرحباً الدعم الفني، أود الإبراق بخصوص طلبي لجهاز إريكت برو رقم الضمان: ${order.warrantyCode} لتأكيد فوري للشحن السري السريع."
                                    openWhatsApp(context, "+201011753632", text)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                modifier = Modifier.fillMaxWidth().height(42.dp)
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = "تأكيد واتساب", tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تأكيد حجزك عبر الواتساب فوراً", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddReviewDialog(onDismiss: () -> Unit, onSubmit: (String, Int, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = NavyDark),
            border = BorderStroke(1.dp, GoldPremium)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "مشاركة تجربتك الحقيقية بكل سرية",
                    color = GoldPremium,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم (يمكن استخدام اسم مستعار للسرية)") },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealMedical)
                )

                // Star Rating
                Text("تقييمك للجهاز:", color = Color.White, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(5) { index ->
                        IconButton(onClick = { rating = index + 1 }, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (index < rating) GoldPremium else GrayTextBody.copy(alpha = 0.3f),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("أكتب نص تجربتك وفوائد الجهاز معك...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("submit_testimonial_comment_input"),
                    textStyle = TextStyle(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealMedical),
                    maxLines = 4
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("إلغاء", color = GrayTextBody)
                    }

                    Button(
                        onClick = {
                            if (comment.isNotBlank()) {
                                onSubmit(name, rating, comment)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPremium),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_testimonial_button")
                    ) {
                        Text("إرسال الآن", color = NavyDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun openWhatsApp(context: Context, phoneNumber: String, message: String) {
    try {
        val packageManager = context.packageManager
        val url = "https://api.whatsapp.com/send?phone=$phoneNumber&text=" + URLEncoder.encode(message, "UTF-8")
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(url)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "لم نتمكن من فتح تطبيق واتساب. تأكد من تثبيته أو تواصل مباشرة مع الرقم: $phoneNumber", Toast.LENGTH_LONG).show()
    }
}
