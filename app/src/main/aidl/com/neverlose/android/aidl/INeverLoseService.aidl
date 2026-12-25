package com.neverlose.android.aidl;

import com.neverlose.android.aidl.INeverLoseServiceCallback;

interface INeverLoseService {
  int getState();
  String getProfileName();

  void registerCallback(in INeverLoseServiceCallback cb, int id);
  oneway void unregisterCallback(in INeverLoseServiceCallback cb);

  int urlTest();
  long getConnectedSince();
}
