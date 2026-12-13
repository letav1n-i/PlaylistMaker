package com.example.playlistmaker.data.sharing.impl

import android.content.Context
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.sharing.SharingResources
import com.example.playlistmaker.domain.sharing.model.EmailData

class SharingResourcesImpl(private val context: Context) : SharingResources {

    override fun getShareAppLink(): String = context.getString(R.string.course_url)

    override fun getTermsLink(): String = context.getString(R.string.user_agreement_url)

    override fun getSupportEmailData(): EmailData = EmailData(
        address = context.getString(R.string.student_url),
        subject = context.getString(R.string.topic_support),
        message = context.getString(R.string.support_message)
    )
}
