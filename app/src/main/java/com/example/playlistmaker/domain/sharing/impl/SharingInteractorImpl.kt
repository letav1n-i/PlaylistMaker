package com.example.playlistmaker.domain.sharing.impl

import com.example.playlistmaker.domain.sharing.ExternalNavigator
import com.example.playlistmaker.domain.sharing.SharingInteractor
import com.example.playlistmaker.domain.sharing.SharingResources

class SharingInteractorImpl(
    private val externalNavigator: ExternalNavigator,
    private val sharingResources: SharingResources
) : SharingInteractor {

    override fun shareApp() = externalNavigator.shareLink(sharingResources.getShareAppLink())

    override fun openTerms() = externalNavigator.openLink(sharingResources.getTermsLink())

    override fun openSupport() = externalNavigator.openEmail(sharingResources.getSupportEmailData())
}
