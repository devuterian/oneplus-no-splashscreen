#!/bin/sh
set -eu

grep -q 'com.marierie.nosplash.NoSplashHook' app/src/main/assets/xposed_init
grep -q 'com.skt.tmap.ku' app/src/main/res/values/arrays.xml
grep -q 'com.nhn.android.nmap' app/src/main/res/values/arrays.xml
grep -q 'com.sampleapp' app/src/main/res/values/arrays.xml
grep -q 'TmapIntroActivity' app/src/main/java/com/marierie/nosplash/NoSplashHook.java
grep -q 'StoryAdFullScreenActivity' app/src/main/java/com/marierie/nosplash/NoSplashHook.java
grep -q 'google.android.gms.ads.AdActivity' app/src/main/java/com/marierie/nosplash/NoSplashHook.java
grep -q 'setStaticBooleanField(param.thisObject.getClass(), "S0", false)' app/src/main/java/com/marierie/nosplash/NoSplashHook.java
! grep -q 'nmap://route' app/src/main/java/com/marierie/nosplash/NoSplashHook.java
grep -q 'accelerometer_rotation' app/src/main/java/com/marierie/nosplash/NoSplashHook.java
