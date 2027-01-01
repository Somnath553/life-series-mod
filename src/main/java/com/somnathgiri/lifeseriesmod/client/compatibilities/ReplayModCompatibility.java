package com.somnathgiri.lifeseriesmod.client.compatibilities;

//? if fabric {
import com.replaymod.replay.ReplayModReplay;

public class ReplayModCompatibility {
    public static boolean isReplayServer() {
         return ReplayModReplay.instance.getReplayHandler() != null;
    }
}
//?}