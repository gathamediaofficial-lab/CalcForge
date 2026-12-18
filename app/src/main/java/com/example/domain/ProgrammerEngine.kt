package com.example.domain

enum class NumberBase(val radix: Int, val label: String) {
    HEX(16, "HEX"),
    DEC(10, "DEC"),
    OCT(8, "OCT"),
    BIN(2, "BIN")
}

enum class BitWidth(val bits: Int, val label: String, val mask: Long) {
    QWORD(64, "64-bit", -1L),
    DWORD(32, "32-bit", 0xFFFFFFFFL),
    WORD(16, "16-bit", 0xFFFFL),
    BYTE(8, "8-bit", 0xFFL)
}

enum class BitwiseOp(val symbol: String) {
    ADD("+"),
    SUB("−"),
    MUL("×"),
    DIV("÷"),
    MOD("MOD"),
    AND("AND"),
    OR("OR"),
    XOR("XOR"),
    NAND("NAND"),
    NOR("NOR"),
    SHL("<<"),
    SHR(">>")
}

data class BaseReadouts(
    val hex: String,
    val dec: String,
    val oct: String,
    val bin: String,
    val signedDecValue: Long,
    val maskedValue: Long
)

object ProgrammerEngine {

    fun maskValue(value: Long, width: BitWidth): Long = value and width.mask

    fun signExtend(value: Long, width: BitWidth): Long {
        val masked = value and width.mask
        if (width == BitWidth.QWORD) return masked
        val signBit = 1L shl (width.bits - 1)
        return if ((masked and signBit) != 0L) {
            masked or width.mask.inv()
        } else {
            masked
        }
    }

    fun isValidDigitForBase(ch: Char, base: NumberBase): Boolean {
        val upper = ch.uppercaseChar()
        return when (base) {
            NumberBase.BIN -> upper == '0' || upper == '1'
            NumberBase.OCT -> upper in '0'..'7'
            NumberBase.DEC -> upper in '0'..'9'
            NumberBase.HEX -> upper in '0'..'9' || upper in 'A'..'F'
        }
    }

    fun parseInput(raw: String, base: NumberBase, width: BitWidth): Long? {
        val cleaned = raw.trim().replace(" ", "").replace("−", "-")
        if (cleaned.isEmpty() || cleaned == "-") return 0L
        return try {
            val parsed = if (base == NumberBase.DEC) {
                if (cleaned.startsWith("-")) {
                    cleaned.toLong()
                } else {
                    java.lang.Long.parseUnsignedLong(cleaned, 10)
                }
            } else {
                val unsignedStr = cleaned.removePrefix("-")
                val v = java.lang.Long.parseUnsignedLong(unsignedStr, base.radix)
                if (cleaned.startsWith("-")) -v else v
            }
            maskValue(parsed, width)
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun formatRaw(value: Long, base: NumberBase, width: BitWidth): String {
        val masked = maskValue(value, width)
        return when (base) {
            NumberBase.DEC -> signExtend(masked, width).toString()
            NumberBase.HEX -> java.lang.Long.toUnsignedString(masked, 16).uppercase()
            NumberBase.OCT -> java.lang.Long.toUnsignedString(masked, 8)
            NumberBase.BIN -> java.lang.Long.toUnsignedString(masked, 2)
        }
    }

    fun formatGrouped(value: Long, base: NumberBase, width: BitWidth): String {
        val masked = maskValue(value, width)
        return when (base) {
            NumberBase.DEC -> signExtend(masked, width).toString()
            NumberBase.HEX -> groupFromRight(java.lang.Long.toUnsignedString(masked, 16).uppercase(), 4)
            NumberBase.OCT -> groupFromRight(java.lang.Long.toUnsignedString(masked, 8), 3)
            NumberBase.BIN -> {
                val raw = java.lang.Long.toUnsignedString(masked, 2)
                val padRemainder = raw.length % 4
                val padded = if (padRemainder == 0) raw else raw.padStart(raw.length + (4 - padRemainder), '0')
                padded.chunked(4).joinToString(" ")
            }
        }
    }

    fun allReadouts(value: Long, width: BitWidth): BaseReadouts {
        val masked = maskValue(value, width)
        return BaseReadouts(
            hex = formatGrouped(masked, NumberBase.HEX, width),
            dec = formatGrouped(masked, NumberBase.DEC, width),
            oct = formatGrouped(masked, NumberBase.OCT, width),
            bin = formatGrouped(masked, NumberBase.BIN, width),
            signedDecValue = signExtend(masked, width),
            maskedValue = masked
        )
    }

    fun applyBinaryOp(lhs: Long, rhs: Long, op: BitwiseOp, width: BitWidth): Long? {
        val aSigned = signExtend(lhs, width)
        val bSigned = signExtend(rhs, width)
        val aMasked = maskValue(lhs, width)
        val bMasked = maskValue(rhs, width)
        val shiftAmt = (bMasked and 0x3FL).toInt().coerceIn(0, width.bits - 1)

        val res: Long = when (op) {
            BitwiseOp.ADD -> aSigned + bSigned
            BitwiseOp.SUB -> aSigned - bSigned
            BitwiseOp.MUL -> aSigned * bSigned
            BitwiseOp.DIV -> {
                if (bSigned == 0L) return null
                aSigned / bSigned
            }
            BitwiseOp.MOD -> {
                if (bSigned == 0L) return null
                aSigned % bSigned
            }
            BitwiseOp.AND -> aMasked and bMasked
            BitwiseOp.OR -> aMasked or bMasked
            BitwiseOp.XOR -> aMasked xor bMasked
            BitwiseOp.NAND -> (aMasked and bMasked).inv()
            BitwiseOp.NOR -> (aMasked or bMasked).inv()
            BitwiseOp.SHL -> aMasked shl shiftAmt
            BitwiseOp.SHR -> aMasked ushr shiftAmt
        }
        return maskValue(res, width)
    }

    fun applyNot(value: Long, width: BitWidth): Long =
        maskValue(maskValue(value, width).inv(), width)

    fun toggleBit(value: Long, bitIndex: Int, width: BitWidth): Long {
        if (bitIndex !in 0 until width.bits) return maskValue(value, width)
        return maskValue(value xor (1L shl bitIndex), width)
    }

    fun bitAt(value: Long, bitIndex: Int): Boolean = ((value ushr bitIndex) and 1L) == 1L

    private fun groupFromRight(str: String, groupSize: Int): String {
        if (str.length <= groupSize) return str
        return str.reversed().chunked(groupSize).joinToString(" ").reversed()
    }
}
