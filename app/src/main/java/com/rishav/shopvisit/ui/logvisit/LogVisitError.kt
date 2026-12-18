package com.rishav.shopvisit.ui.logvisit

import androidx.annotation.StringRes
import com.rishav.shopvisit.R

/** UI-facing errors. Mapped to string resources so raw exception text never reaches the user. */
enum class LogVisitError(@param:StringRes val messageRes: Int) {
    MissingShopName(R.string.error_shop_name_required),
    SaveFailed(R.string.error_save_failed)
}
