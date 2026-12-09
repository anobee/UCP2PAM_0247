package com.example.ucp2pam_0247.uicontroller.Route

import com.example.ucp2pam_0247.R

object DestinasiFormHewan : DestinasiNavigasi {
    override val route = "form_hewan"
    const val hewanIdArg = "hewanId"
    val routeWithArgs = "$route/{$hewanIdArg}"
    override val titleRes = R.string.form_add_title
}
