/*******************************************************************************
 *                                                                             *
 *  Copyright (C) 2017 by Max Lv <[Email0]>                          *
 *  Copyright (C) 2017 by Mygod Studio <[Email1]>  *
 *                                                                             *
 *  This program is free software: you can redistribute it and/or modify       *
 *  it under the terms of the GNU General Public License as published by       *
 *  the Free Software Foundation, either version 3 of the License, or          *
 *  (at your option) any later version.                                        *
 *                                                                             *
 *  This program is distributed in the hope that it will be useful,            *
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of             *
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the              *
 *  GNU General Public License for more details.                               *
 *                                                                             *
 *  You should have received a copy of the GNU General Public License          *
 *  along with this program. If not, see <http://www.gnu.org/licenses/>.       *
 *                                                                             *
 *******************************************************************************/

package com.neverlose.android.ui

import android.app.Activity
import android.content.pm.ShortcutManager
import android.os.Build
import android.os.Bundle
import androidx.core.content.getSystemService
import com.neverlose.android.NeverLose
import com.neverlose.android.aidl.INeverLoseService
import com.neverlose.android.bg.BaseService
import com.neverlose.android.bg.ServiceConnectionClient

class QuickEnableShortcut : Activity(), ServiceConnectionClient.Callback {
    private val connection = ServiceConnectionClient(ServiceConnectionClient.CONNECTION_ID_SHORTCUT)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        connection.connect(this, this)
        if (Build.VERSION.SDK_INT >= 25) {
            getSystemService<ShortcutManager>()!!.reportShortcutUsed("enable")
        }
    }

    override fun onServiceConnected(service: INeverLoseService) {
        val state = BaseService.State.values()[service.state]
        if (state == BaseService.State.Stopped) {
            NeverLose.startService()
        }
        finish()
    }

    override fun stateChanged(state: BaseService.State, profileName: String?, msg: String?) {}

    override fun onDestroy() {
        connection.disconnect(this)
        super.onDestroy()
    }
}
