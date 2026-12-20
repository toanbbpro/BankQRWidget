package com.toanbb.bankqrwidget.data

import com.toanbb.bankqrwidget.domain.model.BankInfo

object BankCatalog {
    val banks: List<BankInfo> = listOf(
        BankInfo("ICB", "VietinBank", "Ngân hàng TMCP Công thương Việt Nam", "970415", "bank_logos/icb.png"),
        BankInfo("VCB", "Vietcombank", "Ngân hàng TMCP Ngoại Thương Việt Nam", "970436", "bank_logos/vcb.png"),
        BankInfo("BIDV", "BIDV", "Ngân hàng TMCP Đầu tư và Phát triển Việt Nam", "970418", "bank_logos/bidv.png"),
        BankInfo("VBA", "Agribank", "Ngân hàng Nông nghiệp và Phát triển Nông thôn Việt Nam", "970405", "bank_logos/vba.png"),
        BankInfo("OCB", "OCB", "Ngân hàng TMCP Phương Đông", "970448", "bank_logos/ocb.png"),
        BankInfo("MB", "MBBank", "Ngân hàng TMCP Quân đội", "970422", "bank_logos/mb.png"),
        BankInfo("TCB", "Techcombank", "Ngân hàng TMCP Kỹ thương Việt Nam", "970407", "bank_logos/tcb.png"),
        BankInfo("ACB", "ACB", "Ngân hàng TMCP Á Châu", "970416", "bank_logos/acb.png"),
        BankInfo("VPB", "VPBank", "Ngân hàng TMCP Việt Nam Thịnh Vượng", "970432", "bank_logos/vpb.png"),
        BankInfo("TPB", "TPBank", "Ngân hàng TMCP Tiên Phong", "970423", "bank_logos/tpb.png"),
        BankInfo("STB", "Sacombank", "Ngân hàng TMCP Sài Gòn Tài Lộc", "970403", "bank_logos/stb.png"),
        BankInfo("HDB", "HDBank", "Ngân hàng TMCP Phát triển Thành phố Hồ Chí Minh", "970437", "bank_logos/hdb.png"),
        BankInfo("VCCB", "VietCapitalBank", "Ngân hàng TMCP Bản Việt", "970454", "bank_logos/vccb.png"),
        BankInfo("SCB", "SCB", "Ngân hàng TMCP Sài Gòn", "970429", "bank_logos/scb.png"),
        BankInfo("VIB", "VIB", "Ngân hàng TMCP Quốc tế Việt Nam", "970441", "bank_logos/vib.png"),
        BankInfo("SHB", "SHB", "Ngân hàng TMCP Sài Gòn - Hà Nội", "970443", "bank_logos/shb.png"),
        BankInfo("EIB", "Eximbank", "Ngân hàng TMCP Xuất Nhập khẩu Việt Nam", "970431", "bank_logos/eib.png"),
        BankInfo("MSB", "MSB", "Ngân hàng TMCP Hàng Hải", "970426", "bank_logos/msb.png"),
        BankInfo("CAKE", "CAKE", "TMCP Việt Nam Thịnh Vượng - Ngân hàng số CAKE by VPBank", "546034", "bank_logos/cake.png"),
        BankInfo("Ubank", "Ubank", "TMCP Việt Nam Thịnh Vượng - Ngân hàng số Ubank by VPBank", "546035", "bank_logos/ubank.png"),
        BankInfo("VTLMONEY", "ViettelMoney", "Tổng Công ty Dịch vụ số Viettel - Chi nhánh tập đoàn công nghiệp viễn thông Quân Đội", "971005", "bank_logos/vtlmoney.png"),
        BankInfo("TIMO", "Timo", "Ngân hàng số Timo by Ban Viet Bank (Timo by Ban Viet Bank)", "963388", "bank_logos/timo.png"),
        BankInfo("VNPTMONEY", "VNPTMoney", "Trung tâm dịch vụ tài chính số VNPT- Chi nhánh Tổng công ty truyền thông (VNPT Fintech)", "971011", "bank_logos/vnptmoney.png"),
        BankInfo("SGICB", "SaigonBank", "Ngân hàng TMCP Sài Gòn Công Thương", "970400", "bank_logos/sgicb.png"),
        BankInfo("BAB", "BacABank", "Ngân hàng TMCP Bắc Á", "970409", "bank_logos/bab.png"),
        BankInfo("PVCB", "PVcomBank", "Ngân hàng TMCP Đại Chúng Việt Nam", "970412", "bank_logos/pvcb.png"),
        BankInfo("PVDB", "PVcomBank Pay", "Ngân hàng số PVcomBank", "971133", "bank_logos/pvdb.png"),
        BankInfo("momo", "MoMo", "CTCP Dịch Vụ Di Động Trực Tuyến", "971025", "bank_logos/momo.png"),
        BankInfo("MBV", "MBV", "Ngân hàng TNHH MTV Việt Nam Hiện Đại", "970414", "bank_logos/mbv.png"),
        BankInfo("NCB", "NCB", "Ngân hàng TMCP Quốc Dân", "970419", "bank_logos/ncb.png"),
        BankInfo("SHBVN", "ShinhanBank", "Ngân hàng TNHH MTV Shinhan Việt Nam", "970424", "bank_logos/shbvn.png"),
        BankInfo("ABB", "ABBANK", "Ngân hàng TMCP An Bình", "970425", "bank_logos/abb.png"),
        BankInfo("VAB", "VietABank", "Ngân hàng TMCP Việt Á", "970427", "bank_logos/vab.png"),
        BankInfo("NAB", "NamABank", "Ngân hàng TMCP Nam Á", "970428", "bank_logos/nab.png"),
        BankInfo("PGB", "PGBank", "Ngân hàng TMCP Thịnh vượng và Phát triển", "970430", "bank_logos/pgb.png"),
        BankInfo("VIETBANK", "VietBank", "Ngân hàng TMCP Việt Nam Thương Tín", "970433", "bank_logos/vietbank.png"),
        BankInfo("BVB", "BaoVietBank", "Ngân hàng TMCP Bảo Việt", "970438", "bank_logos/bvb.png"),
        BankInfo("SEAB", "SeABank", "Ngân hàng TMCP Đông Nam Á", "970440", "bank_logos/seab.png"),
        BankInfo("COOPBANK", "COOPBANK", "Ngân hàng Hợp tác xã Việt Nam", "970446", "bank_logos/coopbank.png"),
        BankInfo("LPB", "LPBank", "Ngân hàng TMCP Lộc Phát Việt Nam", "970449", "bank_logos/lpb.png"),
        BankInfo("KLB", "KienLongBank", "Ngân hàng TMCP Kiên Long", "970452", "bank_logos/klb.png"),
        BankInfo("KBank", "KBank", "Ngân hàng Đại chúng TNHH Kasikornbank", "668888", "bank_logos/kbank.png"),
        BankInfo("KEBHANAHN", "KEBHANAHN", "Ngân hàng KEB Hana – Chi nhánh Hà Nội", "970467", "bank_logos/kebhanahn.png"),
        BankInfo("CUBHCM", "CUBHCM", "Ngân hàng Cathay United Bank – Chi nhánh Hồ Chí Minh", "168999", "bank_logos/cubhcm.png"),
        BankInfo("MAFC", "MAFC", "Công ty Tài chính TNHH MTV Mirae Asset (Việt Nam)", "977777", "bank_logos/mafc.png"),
        BankInfo("TNEX", "TNEX", "TNEX by MSB", "963326", "bank_logos/tnex.png"),
        BankInfo("ZALOPAY", "ZaloPay", "Ví điện tử ZaloPay", "971101", "bank_logos/zalopay.png"),
        BankInfo("BAOKIM", "BaoKim", "Công ty Cổ phần Thương mại Điện tử Bảo Kim", "971022", "bank_logos/baokim.png"),
        BankInfo("KEBHANAHCM", "KEBHanaHCM", "Ngân hàng KEB Hana – Chi nhánh Thành phố Hồ Chí Minh", "970466", "bank_logos/kebhanahcm.png"),
        BankInfo("VBSP", "VBSP", "Ngân hàng Chính sách Xã hội", "999888", "bank_logos/vbsp.png"),
        BankInfo("MVAS", "MVAS", "Trung tâm Dịch vụ số Mobifone – Chi nhánh Tổng Công ty viễn thông Mobifone", "971032", "bank_logos/mvas.png"),
        BankInfo("ICBC", "ICBC", "Ngân hàng Công thương Trung Quốc – Chi nhánh thành phố Hà Nội", "963669", "bank_logos/icbc.png"),
        BankInfo("ESUN", "ESUN", "Ngân hàng Thương mại TNHH E.SUN – Chi nhánh Đồng Nai (ESUNBANK)", "963686", "bank_logos/esun.png"),
        BankInfo("BSP", "BSP", "Ngân hàng SinoPac - Chi nhánh Thành phố Hồ Chí Minh", "970465", "bank_logos/bsp.png"),
        BankInfo("BOCHK", "BOCHK", "Ngân hàng Bank of China (Hong Kong) Limited – Chi nhánh Hồ Chí Minh", "963688", "bank_logos/bochk.png"),
        BankInfo("BNP HN", "BNP HN", "Ngân hàng BNP Paribas – Chi nhánh Hà Nội", "963668", "bank_logos/bnp hn.png"),
        BankInfo("BIDC", "BIDC", "Ngân hàng Đầu Tư Và Phát Triển Campuchia - Chi nhánh Hà Nội", "555666", "bank_logos/bidc.png"),
        BankInfo("BNP HCM", "BNP HCM", "Ngân hàng BNP Paribas – Chi nhánh Thành phố Hồ Chí Minh", "963666", "bank_logos/bnp hcm.png"),
        BankInfo("VICASSO", "ViCasso", "Ví Casso by Bảo Kim", "971022", "bank_logos/vicasso.png"),
        BankInfo("IVB", "IndovinaBank", "Ngân hàng TNHH Indovina", "970434", "bank_logos/ivb.png"),
        BankInfo("CBB", "CBBank", "Ngân hàng Thương mại trách nhiệm hữu hạn một thành viên Ngoại thương Công nghệ số (Vietcombank Neo Limited)", "970444", "bank_logos/cbb.png"),
        BankInfo("CIMB", "CIMB", "Ngân hàng TNHH MTV CIMB Việt Nam", "422589", "bank_logos/cimb.png"),
        BankInfo("DBS", "DBSBank", "DBS Bank Ltd - Chi nhánh Thành phố Hồ Chí Minh", "796500", "bank_logos/dbs.png"),
        BankInfo("Vikki", "Vikki", "Ngân hàng TNHH Một thành viên số Vikki", "970406", "bank_logos/vikki.png"),
        BankInfo("GPB", "GPBank", "Ngân hàng Thương mại TNHH MTV Dầu Khí Toàn Cầu", "970408", "bank_logos/gpb.png"),
        BankInfo("HLBVN", "HongLeong", "Ngân hàng TNHH MTV Hong Leong Việt Nam", "970442", "bank_logos/hlbvn.png"),
        BankInfo("HSBC", "HSBC", "Ngân hàng TNHH MTV HSBC (Việt Nam)", "458761", "bank_logos/hsbc.png"),
        BankInfo("IBK - HN", "IBKHN", "Ngân hàng Công nghiệp Hàn Quốc - Chi nhánh Hà Nội", "970455", "bank_logos/ibk - hn.png"),
        BankInfo("IBK - HCM", "IBKHCM", "Ngân hàng Công nghiệp Hàn Quốc - Chi nhánh TP. Hồ Chí Minh", "970456", "bank_logos/ibk - hcm.png"),
        BankInfo("CITIBANK", "Citibank", "Ngân hàng Citibank, N.A. - Chi nhánh Hà Nội", "533948", "bank_logos/citibank.png"),
        BankInfo("NHB HN", "Nonghyup", "Ngân hàng Nonghyup - Chi nhánh Hà Nội", "801011", "bank_logos/nhb hn.png"),
        BankInfo("PBVN", "PublicBank", "Ngân hàng TNHH MTV Public Việt Nam", "970439", "bank_logos/pbvn.png"),
        BankInfo("SCVN", "StandardChartered", "Ngân hàng TNHH MTV Standard Chartered Bank Việt Nam", "970410", "bank_logos/scvn.png"),
        BankInfo("UOB", "UnitedOverseas", "Ngân hàng United Overseas - Chi nhánh TP. Hồ Chí Minh", "970458", "bank_logos/uob.png"),
        BankInfo("VRB", "VRB", "Ngân hàng Liên doanh Việt - Nga", "970421", "bank_logos/vrb.png"),
        BankInfo("WVN", "Woori", "Ngân hàng TNHH MTV Woori Việt Nam", "970457", "bank_logos/wvn.png"),
        BankInfo("KBHN", "KookminHN", "Ngân hàng Kookmin - Chi nhánh Hà Nội", "970462", "bank_logos/kbhn.png"),
        BankInfo("KBHCM", "KookminHCM", "Ngân hàng Kookmin - Chi nhánh Thành phố Hồ Chí Minh", "970463", "bank_logos/kbhcm.png")
    )

    private val codeAliases: Map<String, String> = mapOf(
        "VTB" to "ICB",
        "AGR" to "VBA",
        "EIB" to "EIB",
        "MBBANK" to "MB",
        "VIETCOMBANK" to "VCB",
        "TECHCOMBANK" to "TCB",
        "VIETINBANK" to "ICB",
        "AGRIBANK" to "VBA",
        "SACOMBANK" to "STB",
        "TPBANK" to "TPB",
        "VPBANK" to "VPB"
    )

    private val byBin: Map<String, BankInfo> = banks.associateBy { it.napasBin }
    private val byCode: Map<String, BankInfo> = banks.associateBy { it.code.uppercase() }

    fun findByBin(bin: String): BankInfo? = byBin[bin.trim()]

    fun findByCode(code: String): BankInfo? {
        val normalized = code.trim().uppercase()
        val canonical = codeAliases[normalized] ?: normalized
        return byCode[canonical]
    }

    fun findByNameOrText(text: String): BankInfo? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        val lower = trimmed.lowercase()
        // Exact shortName or code match first
        banks.firstOrNull { it.shortName.lowercase() == lower || it.code.lowercase() == lower }?.let { return it }
        codeAliases[trimmed.uppercase()]?.let { alias -> byCode[alias]?.let { return it } }
        // Contained bank shortName (longest match first to avoid short prefix collisions)
        return banks
            .filter { it.shortName.length >= 3 }
            .sortedByDescending { it.shortName.length }
            .firstOrNull { lower.contains(it.shortName.lowercase()) }
    }

    fun resolve(bankBin: String? = null, bankCode: String? = null, hintText: String? = null): BankInfo? {
        if (!bankCode.isNullOrBlank()) {
            findByCode(bankCode)?.let { return it }
        }
        if (!bankBin.isNullOrBlank()) {
            findByBin(bankBin)?.let { return it }
        }
        if (!hintText.isNullOrBlank()) {
            findByNameOrText(hintText)?.let { return it }
        }
        return null
    }

    fun search(query: String): List<BankInfo> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return banks
        val lower = trimmed.lowercase()
        return banks.filter { bank ->
            bank.shortName.lowercase().contains(lower) ||
                bank.fullName.lowercase().contains(lower) ||
                bank.code.lowercase().contains(lower) ||
                bank.napasBin.contains(lower)
        }
    }
}
