package com.example.core

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String, val nativeLabel: String, val englishLabel: String) {
    EN("en", "English", "English"),
    HI("hi", "हिन्दी", "Hindi"),
    BN("bn", "বাংলা", "Bengali");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

data class MesgoStrings(
    val appName: String,
    val navHome: String,
    val navTasks: String,
    val navInvite: String,
    val navGame: String,
    val navAccount: String,
    val accountBalance: String,
    val todaysEarnings: String,
    val todaysPromotion: String,
    val taskList: String,
    val activityList: String,
    val inviteFriends: String,
    val signCalendar: String,
    val miniGame: String,
    val customerSupport: String,
    val withdraw: String,
    val incomeDetails: String,
    val withdrawalOrders: String,
    val accountSecurity: String,
    val languageSetting: String,
    val logout: String,
    val logoutConfirmTitle: String,
    val logoutConfirmBody: String,
    val cancel: String,
    val startTask: String,
    val uploadProof: String,
    val claimReward: String,
    val adminPanel: String,
    val recentWithdrawals: String,
    val dailyTargetTitle: String,
    val copyCode: String,
    val copiedMsg: String,
    val saveChanges: String,
    val noWithdrawalsYet: String,
    val promotionDashboard: String
)

private val EnglishStrings = MesgoStrings(
    appName = "LINKGO TASK",
    navHome = "Home",
    navTasks = "Tasks",
    navInvite = "Invite",
    navGame = "Challenge",
    navAccount = "Account",
    accountBalance = "Account Balance",
    todaysEarnings = "Today's Earnings",
    todaysPromotion = "Today's Promotion",
    taskList = "Task Center",
    activityList = "Activity List",
    inviteFriends = "Invite Friends",
    signCalendar = "Daily Attendance",
    miniGame = "LINKGO Challenge",
    customerSupport = "Customer Support",
    withdraw = "Withdraw",
    incomeDetails = "Income Details",
    withdrawalOrders = "Withdrawal Orders",
    accountSecurity = "Change Password & Security",
    languageSetting = "Language Settings",
    logout = "Logout",
    logoutConfirmTitle = "Logout",
    logoutConfirmBody = "Are you sure you want to logout?",
    cancel = "Cancel",
    startTask = "Start Task",
    uploadProof = "Upload Proof",
    claimReward = "Sign In Now",
    adminPanel = "Admin Panel",
    recentWithdrawals = "Live Withdrawal Activity",
    dailyTargetTitle = "Daily Attendance Target",
    copyCode = "Copy Code",
    copiedMsg = "Copied to clipboard",
    saveChanges = "Save Changes",
    noWithdrawalsYet = "No completed withdrawals recorded yet.",
    promotionDashboard = "Promotion Dashboard"
)

private val HindiStrings = MesgoStrings(
    appName = "LINKGO TASK",
    navHome = "होम",
    navTasks = "टास्क",
    navInvite = "इनवाइट",
    navGame = "चैलेंज",
    navAccount = "अकाउंट",
    accountBalance = "अकाउंट बैलेंस",
    todaysEarnings = "आज की कमाई",
    todaysPromotion = "आज का प्रमोशन",
    taskList = "टास्क सेंटर",
    activityList = "एक्टिविटी",
    inviteFriends = "दोस्त बुलाएं",
    signCalendar = "दैनिक उपस्थिति",
    miniGame = "LINKGO चैलेंज",
    customerSupport = "कस्टमर सपोर्ट",
    withdraw = "निकासी करें",
    incomeDetails = "आय विवरण",
    withdrawalOrders = "निकासी ऑर्डर",
    accountSecurity = "पासवर्ड और सुरक्षा",
    languageSetting = "भाषा सेटिंग्स",
    logout = "लॉग आउट",
    logoutConfirmTitle = "लॉग आउट",
    logoutConfirmBody = "क्या आप वाकई लॉग आउट करना चाहते हैं?",
    cancel = "रद्द करें",
    startTask = "टास्क शुरू करें",
    uploadProof = "प्रूफ अपलोड करें",
    claimReward = "साइन इन करें",
    adminPanel = "एडमिन पैनल",
    recentWithdrawals = "लाइव निकासी गतिविधि",
    dailyTargetTitle = "दैनिक उपस्थिति लक्ष्य",
    copyCode = "कोड कॉपी करें",
    copiedMsg = "कॉपी किया गया",
    saveChanges = "बदलाव सेव करें",
    noWithdrawalsYet = "अभी तक कोई पूर्ण निकासी दर्ज नहीं हुई है।",
    promotionDashboard = "प्रमोशन डैशबोर्ड"
)

private val BengaliStrings = MesgoStrings(
    appName = "LINKGO TASK",
    navHome = "হোম",
    navTasks = "টাস্ক",
    navInvite = "ইনভাইট",
    navGame = "চ্যালেঞ্জ",
    navAccount = "অ্যাকাউন্ট",
    accountBalance = "অ্যাকাউন্ট ব্যালেন্স",
    todaysEarnings = "আজকের আয়",
    todaysPromotion = "আজকের প্রমোশন",
    taskList = "টাস্ক সেন্টার",
    activityList = "অ্যাক্টিভিটি",
    inviteFriends = "বন্ধু ডাকুন",
    signCalendar = "দৈনিক উপস্থিতি",
    miniGame = "LINKGO চ্যালেঞ্জ",
    customerSupport = "কাস্টমার সাপোর্ট",
    withdraw = "টাকা তুলুন",
    incomeDetails = "আয়ের বিবরণ",
    withdrawalOrders = "উইথড্র অর্ডার",
    accountSecurity = "পাসওয়ার্ড ও নিরাপত্তা",
    languageSetting = "ভাষা সেটিংস",
    logout = "লগ আউট",
    logoutConfirmTitle = "লগ আউট",
    logoutConfirmBody = "আপনি কি নিশ্চিত যে আপনি লগ আউট করতে চান?",
    cancel = "বাতিল",
    startTask = "টাস্ক শুরু করুন",
    uploadProof = "প্রুফ আপলোড করুন",
    claimReward = "সাইন ইন করুন",
    adminPanel = "অ্যাডমিন প্যানেল",
    recentWithdrawals = "লাইভ উইথড্র বোর্ড",
    dailyTargetTitle = "দৈনিক উপস্থিতি লক্ষ্য",
    copyCode = "কোড কপি করুন",
    copiedMsg = "কপি করা হয়েছে",
    saveChanges = "পরিবর্তন সেভ করুন",
    noWithdrawalsYet = "এখনও কোনো সম্পূর্ণ উইথড্র রেকর্ড নেই।",
    promotionDashboard = "প্রমোশন ড্যাশবোর্ড"
)

fun stringsFor(language: AppLanguage): MesgoStrings = when (language) {
    AppLanguage.EN -> EnglishStrings
    AppLanguage.HI -> HindiStrings
    AppLanguage.BN -> BengaliStrings
}

val LocalMesgoStrings = compositionLocalOf { EnglishStrings }
