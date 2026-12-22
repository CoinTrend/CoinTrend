package com.cointrend.domain.exceptions

// Exception thrown when a price alert is set with invalid thresholds
class InvalidPriceAlertException(message: String) : IllegalArgumentException(message)
