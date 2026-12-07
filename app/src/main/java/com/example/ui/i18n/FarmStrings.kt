package com.example.ui.i18n

import com.example.data.model.AppLanguage
import com.example.data.model.BatchHealthStatus
import com.example.data.model.FarmCategory
import com.example.data.model.LedgerCategory
import com.example.data.model.LedgerEntryType

object FarmStrings {
    fun tabHome(lang: AppLanguage) = if (lang == AppLanguage.BN) "হোম" else "Home"
    fun tabBatches(lang: AppLanguage) = if (lang == AppLanguage.BN) "ব্যাচ" else "Batches"
    fun tabYield(lang: AppLanguage) = if (lang == AppLanguage.BN) "উৎপাদন" else "Yield"
    fun tabLedger(lang: AppLanguage) = if (lang == AppLanguage.BN) "হিসাব" else "Ledger"
    fun tabMe(lang: AppLanguage) = if (lang == AppLanguage.BN) "প্রোফাইল" else "Me"

    fun brandSubtitle(lang: AppLanguage) = if (lang == AppLanguage.BN) {
        "ডেভ এগ্রো ও ফার্মিং"
    } else {
        "DAVE AGRO & FARMING"
    }

    fun authHeadline(lang: AppLanguage) = if (lang == AppLanguage.BN) {
        "DAVE ফার্মে স্বাগতম"
    } else {
        "Welcome to DAVE Farm"
    }

    fun authSubtitle(lang: AppLanguage) = if (lang == AppLanguage.BN) {
        "ডেইরি, মৎস্য ও পোল্ট্রি খামারের ব্যাচ, দৈনিক উৎপাদন এবং আয়-ব্যয়ের হিসাব রাখুন।"
    } else {
        "Manage your dairy, aquaculture & poultry batches, daily harvest yields, and MYR farm ledger."
    }

    fun signInWithGoogle(lang: AppLanguage) = if (lang == AppLanguage.BN) {
        "Google দিয়ে সাইন ইন করুন"
    } else {
        "Sign in with Google"
    }

    fun heroTitle(lang: AppLanguage) = if (lang == AppLanguage.BN) {
        "DAVE-এর সাথে ডেইরি ও খামার"
    } else {
        "Dairy Farming\nwith DAVE"
    }

    fun heroTagline(lang: AppLanguage) = if (lang == AppLanguage.BN) {
        "টেকসই • লাভজনক • সুশৃঙ্খল"
    } else {
        "Sustainable • Profitable • Organized"
    }

    fun learnMore(lang: AppLanguage) = if (lang == AppLanguage.BN) "আরও জানুন →" else "Farm Guide →"

    fun communityBannerTitle(lang: AppLanguage) = if (lang == AppLanguage.BN) {
        "একসাথে এগিয়ে যান"
    } else {
        "Grow Together"
    }

    fun communityBannerSubtitle(lang: AppLanguage) = if (lang == AppLanguage.BN) {
        "টেকসই আধুনিক সমন্বিত খামার গড়ে তুলুন"
    } else {
        "Build a Sustainable Farming Operations Hub"
    }

    fun netFarmBalance(lang: AppLanguage) = if (lang == AppLanguage.BN) "নিট খামার ব্যালেন্স" else "Net Farm Balance"
    fun activeBatchesLabel(lang: AppLanguage) = if (lang == AppLanguage.BN) "সক্রিয় ব্যাচ" else "Active Batches"
    fun totalSalesLabel(lang: AppLanguage) = if (lang == AppLanguage.BN) "মোট বিক্রি" else "Total Sales"
    fun totalExpensesLabel(lang: AppLanguage) = if (lang == AppLanguage.BN) "মোট খরচ" else "Total Expenses"
    fun addBatch(lang: AppLanguage) = if (lang == AppLanguage.BN) "নতুন ব্যাচ" else "Add Batch"
    fun logYield(lang: AppLanguage) = if (lang == AppLanguage.BN) "উৎপাদন লিখুন" else "Log Yield"
    fun recordSale(lang: AppLanguage) = if (lang == AppLanguage.BN) "বিক্রি/খরচ" else "Add Ledger"
    fun helpCentre(lang: AppLanguage) = if (lang == AppLanguage.BN) "সহায়তা কেন্দ্র" else "Help Centre"

    fun categoryLabel(category: FarmCategory, lang: AppLanguage): String = when (category) {
        FarmCategory.DAIRY -> if (lang == AppLanguage.BN) "ডেইরি" else "Dairy"
        FarmCategory.AQUACULTURE -> if (lang == AppLanguage.BN) "মৎস্য" else "Aquaculture"
        FarmCategory.POULTRY -> if (lang == AppLanguage.BN) "পোল্ট্রি" else "Poultry"
    }

    fun healthLabel(status: BatchHealthStatus, lang: AppLanguage): String = when (status) {
        BatchHealthStatus.HEALTHY -> if (lang == AppLanguage.BN) "সুস্থ" else "Healthy"
        BatchHealthStatus.ATTENTION -> if (lang == AppLanguage.BN) "নজরদারি" else "Attention"
        BatchHealthStatus.COMPLETED -> if (lang == AppLanguage.BN) "সম্পন্ন" else "Completed"
    }

    fun ledgerTypeLabel(type: LedgerEntryType, lang: AppLanguage): String = when (type) {
        LedgerEntryType.INCOME -> if (lang == AppLanguage.BN) "আয় (বিক্রি)" else "Income"
        LedgerEntryType.EXPENSE -> if (lang == AppLanguage.BN) "ব্যয় (খরচ)" else "Expense"
    }

    fun ledgerCategoryLabel(cat: LedgerCategory, lang: AppLanguage): String = when (cat) {
        LedgerCategory.DAIRY -> if (lang == AppLanguage.BN) "ডেইরি" else "Dairy"
        LedgerCategory.AQUACULTURE -> if (lang == AppLanguage.BN) "মৎস্য" else "Aquaculture"
        LedgerCategory.POULTRY -> if (lang == AppLanguage.BN) "পোল্ট্রি" else "Poultry"
        LedgerCategory.FEED -> if (lang == AppLanguage.BN) "খাদ্য" else "Feed"
        LedgerCategory.VET -> if (lang == AppLanguage.BN) "চিকিৎসা" else "Vet Care"
        LedgerCategory.LABOR -> if (lang == AppLanguage.BN) "শ্রমিক" else "Labor"
        LedgerCategory.OTHER -> if (lang == AppLanguage.BN) "অন্যান্য" else "Other"
    }
}
