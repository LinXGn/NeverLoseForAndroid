package com.neverlose.android.aidl;

import com.neverlose.android.aidl.SpeedDisplayData;
import com.neverlose.android.aidl.TrafficData;

oneway interface INeverLoseServiceCallback {
  void stateChanged(int state, String profileName, String msg);
  void missingPlugin(String profileName, String pluginName);
  void cbSpeedUpdate(in SpeedDisplayData stats);
  void cbTrafficUpdate(in TrafficData stats);
  void cbSelectorUpdate(long id);
}
