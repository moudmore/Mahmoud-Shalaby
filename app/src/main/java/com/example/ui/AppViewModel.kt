package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Order
import com.example.data.SupportMessage
import com.example.data.Testimonial
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.appDao()

    val testimonials = dao.getAllTestimonials()
    val orders = dao.getAllOrders()
    val chatMessages = dao.getAllSupportMessages()

    private val _isSupportTyping = MutableStateFlow(false)
    val isSupportTyping: StateFlow<Boolean> = _isSupportTyping.asStateFlow()

    init {
        // Pre-populate testimonials if empty
        viewModelScope.launch {
            val list = dao.getAllTestimonials().first()
            if (list.isEmpty()) {
                val defaultTestimonials = listOf(
                    Testimonial(
                        userName = "أبو فهد العتيبي (جدة)",
                        rating = 5,
                        comment = "جهاز ممتاز جداً وجودة خاماته ممتازة ومريحة. كنت متخوفاً في البداية ولكن النتائج ظهرت بوضوح وثقة بعد أسبوعين فقط من الاستخدام اليومي المنتظم. والأهم أن الضمان حقيقي وخدمة الواتساب متعاونين جداً.",
                        date = "2026-05-18",
                        isVerified = true
                    ),
                    Testimonial(
                        userName = "المهندس عادل الشمري (الرياض)",
                        rating = 5,
                        comment = "سرعة قياسية في التوصيل، والتغليف سري ومحكم للغاية ومبهم تماماً لضمان الخصوصية. الجهاز آمن وسهل الاستخدام والنتائج كانت مبهرة ومستديمة بالمقارنة مع المنشطات الكيميائية الصعبة والضارة بالصحة.",
                        date = "2026-05-15",
                        isVerified = true
                    ),
                    Testimonial(
                        userName = "د. محمد فوزي (القاهرة)",
                        rating = 5,
                        comment = "كطبيب ومتابع للحلول الطبيعية، أجد هذا الجهاز بطلاً حقيقياً وبديلاً ممتازاً ومصرّحاً به طبياً لتنشيط الغدد وتحسين تدفق الدم بأمان تام لكل الأعمار دون أي تأثير على ضغط الدم أو ضربات القلب.",
                        date = "2026-05-10",
                        isVerified = true
                    ),
                    Testimonial(
                        userName = "الأستاذ خالد الرشيدي (الكويت)",
                        rating = 5,
                        comment = "دعم فني متاح على مدار الساعة واستجابة فورية عبر الواتساب. الجهاز ذو جودة صناعية فائقة وخفيف الوزن والنتائج أكثر من ممتازة. الضمان لمدة 5 أعوام يعطيك ثقة مطلقة عند الشراء.",
                        date = "2026-05-02",
                        isVerified = true
                    )
                )
                defaultTestimonials.forEach { dao.insertTestimonial(it) }
            }

            // Pre-populate initial welcome message if support chat is empty
            val chatList = dao.getAllSupportMessages().first()
            if (chatList.isEmpty()) {
                dao.insertSupportMessage(
                    SupportMessage(
                        sender = "support",
                        content = "أهلاً بك في الدعم الفني لجهاز إريكت برو المعتمد (ضمان 5 سنوات)! 🛡️\nيسعدنا الرد على استفساراتك حول الاستخدام، الأسعار، التوصيل السري والضمان. أرسل استفسارك الآن وسأقوم بمساعدتك فوراً.",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun submitReview(name: String, rating: Int, comment: String) {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateStr = sdf.format(Date())
            dao.insertTestimonial(
                Testimonial(
                    userName = name.ifBlank { "عميل موثق" },
                    rating = rating,
                    comment = comment,
                    date = dateStr,
                    isVerified = true
                )
            )
        }
    }

    fun placeOrder(name: String, phone: String, address: String, paymentMethod: String) {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val dateStr = sdf.format(Date())
            val warrantyCode = "WAR-${UUID.randomUUID().toString().take(8).uppercase()}"
            val finalPrice = 1499.0 // 1499 EGP or currency equivalent
            val order = Order(
                customerName = name,
                phone = phone,
                address = address,
                paymentMethod = paymentMethod,
                orderDate = dateStr,
                status = "تم تأكيد طلبك بنجاح وجاري إعداد التغليف السري الشحن غداً 🚚",
                totalPrice = finalPrice,
                warrantyCode = warrantyCode
            )
            dao.insertOrder(order)
            
            // Also notify chatbot
            dao.insertSupportMessage(
                SupportMessage(
                    sender = "support",
                    content = "💡 مبروك يا سيد $name! تم تسجيل طلبك بنجاح برقم ضمان ذهبي: $warrantyCode.\nسنتصل بك هاتفياً لتأكيد الشحن السري المجاني لباب منزلك. شكراً لثقتكم بنا! 🤝",
                    timestamp = System.currentTimeMillis() + 1000
                )
            )
        }
    }

    fun sendSupportMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            // Insert user message
            val userMsg = SupportMessage(sender = "user", content = text)
            dao.insertSupportMessage(userMsg)

            _isSupportTyping.value = true
            // Generate bot reply after a small delay
            kotlinx.coroutines.delay(1200)

            val reply = generateBotReply(text)
            dao.insertSupportMessage(
                SupportMessage(
                    sender = "support",
                    content = reply
                )
            )
            _isSupportTyping.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            dao.clearChat()
            dao.insertSupportMessage(
                SupportMessage(
                    sender = "support",
                    content = "تم إعادة تعيين الدردشة الفنية. كيف يمكنني مساعدتكم الآن بخصوص جهاز إريكت برو؟ 📋",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    private fun generateBotReply(query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("سعر") || q.contains("تكلف") || q.contains("بكام") || q.contains("فلوس") || q.contains("طريقة الدفع") || q.contains("سعر الجهاز") -> {
                "سعر جهاز إريكت برو الأصلي حالياً هو 1499 ج.م (أو يعادله بالريال والدولار) بدلاً من 3000 ج.م بخصم 50% لفترة محدودة! 🎁\n\n📌 شامل الشحن السري للمنزل وضمان ممتد 5 سنوات.\n📌 الدفع نقداً عند الاستلام بعد معاينة التغليف السري بالكامل لتأمين خصوصيتك المطلقة."
            }
            q.contains("استخدام") || q.contains("طريقه") || q.contains("كيف") || q.contains("كيفية") || q.contains("كتالوج") || q.contains("شرح") -> {
                "أهلاً بك! طريقة استخدام جهاز إريكت برو سهلة للغاية وآمنة تماماً:\n\n1️⃣ يتم تشغيل الجهاز بكل سهولة لعمل ضغط تفريغي طبيعي وآمن للغاية لتنشيط الأوعية الدموية.\n2️⃣ يفضل استخدامه لمدة 10 إلى 15 دقيقة يومياً بمعدل تمرين بسيط.\n3️⃣ يأتي مع الجهاز كتالوج شرح تفصيلي مصور وصمام أمان لحمايتك الكاملة.\n💡 النتائج ملموسة وواضحة من أول أسبوعين وتدوم مدى الحياة ولا توجد أي آثار جانبية نهائياً."
            }
            q.contains("ضمان") || q.contains("صيانه") || q.contains("كفالة") || q.contains("مدة") || q.contains("سنة") -> {
                "نعم يا فندم، جهاز إريكت برو يأتي بـ (ضمان ذهبي لمدة 5 سنوات كاملة)! 🛡️\n\n- الضمان يشمل استبدال فوري للجهاز مجاناً في حالة وجود أي مشكلة صيانة أو عيب تصنيع.\n- كما نلتزم بتوفير قطع غيار مجانية وخدمة عملاء عبر الواتساب على مدار الساعة لحل أي طارئ."
            }
            q.contains("توصيل") || q.contains("شحن") || q.contains("طرد") || q.contains("خصوصية") || q.contains("سري") || q.contains("محافظ") -> {
                "نولي الخصوصية والسرية أولوية قصوى وجامحة! 🛡️🤐\n\n📦 يتم إرسال الجهاز في طرد كرتوني مغلق تماماً بدون كتابة اسم الجهاز عليه (يكتب فقط جهاز منزلي أو مستلزمات طبيعية).\n🚚 الشحن مجاني وسريع جداً يستغرق 24-48 ساعة لجميع مدن مصر والمملكة العربية السعودية والخليج.\n🔒 التوصيل سري عن طريق مندوب محترف ومهذب."
            }
            q.contains("أمان") || q.contains("أضرار") || q.contains("اطفال") || q.contains("مرض") || q.contains("ضغط") || q.contains("سكر") -> {
                "الجهاز آمن بنسبة 100% ومصنوع من خامات سيليكون وأكريليك معقمة ومصرحة طبياً لا تسبب أي حساسية. 🩺\n\n- آمن تماماً لمرضى السكري والضغط والقلب لأنه ميكانيكي خارجي طبيعي يعالج ضعف الانتصاب بتوسيع مجرى الدم الطبيعي وتنشيط العضلات دون الحاجة لابتلاع مواد كيميائية ترهق القلب والكلى."
            }
            q.contains("واتساب") || q.contains("تواصل") || q.contains("رقم") || q.contains("مكلم") || q.contains("هاتف") -> {
                "يمكنك التواصل الفوري والمباشر مع خبير المبيعات والدعم الفني عبر الواتساب على الرقم:\n📞 +201011753632\n\nأو الضغط على زر الواتساب العائم في أسفل الشاشة للتحدث بخصوصية تامة وسرعة تامة!"
            }
            q.contains("شكرا") || q.contains("تمام") || q.contains("حلو") -> {
                "على الرحب والسعة يا فندم! نحن سعداء بخدمتك على مدار الساعة. هل ترغب في تسجيل طلب شراء الآن لتستفيد بالخصم 50% والضمان 5 سنوات؟ 🌹"
            }
            else -> {
                "شكراً لاستفسارك بخصوص جهاز إريكت برو الأصلي! ✨\n\n💡 الجهاز هو الخيار الطبيعي والأكثر مبيعاً لزيادة القدرة وزيادة تدفق الأوعية الدموية بأمان تام وضمان 5 سنوات.\n🏷️ السعر الحالي: 1499 ج.م مع شحن سري مجاني بالكامل.\n\nلمزيد من التفاصيل الشخصية السريعة، نوصي بالتواصل هاتفياً أو عبر الواتساب على رقمنا المباشر: +201011753632 لإفادتك بعناية تامة وحرية."
            }
        }
    }
}
