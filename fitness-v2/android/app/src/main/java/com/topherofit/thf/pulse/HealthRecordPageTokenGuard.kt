package com.topherofit.thf.pulse

/**
 * Guards the Health Connect readRecords continuation chain.
 *
 * Page tokens are opaque: compare them exactly and never trim, parse or case-normalize them.
 * A repeated token can make readAll() request the same page indefinitely; an empty token is
 * malformed because the API uses null to signal the end of pagination.
 */
internal class HealthRecordPageTokenGuard {
    private val seenTokens = mutableSetOf<String>()

    fun validate(nextPageToken: String?) {
        if (nextPageToken == null) return

        require(nextPageToken.isNotEmpty()) {
            "Health Connect returned an empty page token"
        }
        check(seenTokens.add(nextPageToken)) {
            "Health Connect returned a repeated page token"
        }
    }
}
