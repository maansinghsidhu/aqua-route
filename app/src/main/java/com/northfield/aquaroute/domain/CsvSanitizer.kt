package com.northfield.aquaroute.domain

import java.util.Locale

object CsvSanitizer {
    const val MAX_IMPORT_BYTES = 1_048_576 // 1 MB safety cap
    const val MAX_IMPORT_ITEMS = 500

    private val formulaTriggers = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String): String {
        val trimmed = raw.replace("\r\n", " ").replace('\n', ' ')
        val firstNonSpace = trimmed.firstOrNull { !it.isWhitespace() }
        val guarded = if (firstNonSpace != null && firstNonSpace in formulaTriggers) {
            "'$trimmed"
        } else {
            trimmed
        }
        val escapedQuotes = guarded.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun formatCsvRow(cells: List<String>): String = cells.joinToString(",") { escapeCell(it) }

    fun validateImportPayload(
        bytes: ByteArray,
    ): Result<String> {
        if (bytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(
                IllegalArgumentException(
                    String.format(
                        Locale.US,
                        "Import exceeds %d KB limit",
                        MAX_IMPORT_BYTES / 1024,
                    ),
                ),
            )
        }
        return Result.success(bytes.toString(Charsets.UTF_8))
    }
}
