package com.example.wepick.util

import android.content.Context
import android.content.Intent
import com.example.wepick.R
import com.example.wepick.data.model.ContentItem
import com.example.wepick.domain.shareUrl

// Открывает системное меню "Поделиться" с названием тайтла и ссылкой на него
fun shareContent(context: Context, item: ContentItem) {
    // Текст из strings.xml: %1$s = название, %2$s = ссылка
    val text = context.getString(R.string.share_text, item.title, shareUrl(item))

    // Неявный Intent: говорим, ЧТО сделать (отправить), а не КАКИМ приложением
    val intent = Intent(Intent.ACTION_SEND).apply {
        // MIME-тип "обычный текст": по нему Android выбирает приложения для меню
        type = "text/plain"
        // Ключ EXTRA_TEXT: здесь мессенджеры ищут текст сообщения
        putExtra(Intent.EXTRA_TEXT, text)
    }
    // createChooser показывает меню выбора приложения с заголовком "Поделиться"
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_title)))
}
