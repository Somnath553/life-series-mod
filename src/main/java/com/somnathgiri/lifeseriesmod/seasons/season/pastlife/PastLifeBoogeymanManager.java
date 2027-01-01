package com.somnathgiri.lifeseriesmod.seasons.season.pastlife;

import com.somnathgiri.lifeseriesmod.config.modifiable.ModifiableText;
import com.somnathgiri.lifeseriesmod.seasons.boogeyman.Boogeyman;
import com.somnathgiri.lifeseriesmod.seasons.boogeyman.BoogeymanManager;
import com.somnathgiri.lifeseriesmod.utils.interfaces.IPlayer;
import com.somnathgiri.lifeseriesmod.utils.other.TaskScheduler;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.mat0u5.matlib.utils.other.Time;
import net.mat0u5.matlib.utils.player.PlayerReference;
import net.minecraft.server.level.ServerPlayer;

public class PastLifeBoogeymanManager extends BoogeymanManager {
    @Override
    public void messageBoogeyman(Boogeyman boogeyman, ServerPlayer boogey) {
        PlayerReference ref = PlayerReference.of(boogey);
        TaskScheduler.scheduleTask(Time.seconds(5), () -> {
            ServerPlayer boogeyNew = ref.get();
            if (boogeyNew != null) ((IPlayer) boogeyNew).ls$message(ModifiableText.BOOGEYMAN_PASTLIFE_MESSAGE_PT1.get());
        });
        TaskScheduler.scheduleTask(Time.seconds(7), () -> {
            ServerPlayer boogeyNew = ref.get();
            if (boogeyNew != null) ((IPlayer) boogeyNew).ls$message(ModifiableText.BOOGEYMAN_PASTLIFE_MESSAGE_PT2.get());
        });
        TaskScheduler.scheduleTask(Time.seconds(11), () -> {
            ServerPlayer boogeyNew = ref.get();
            if (boogeyNew != null) ((IPlayer) boogeyNew).ls$message(ModifiableText.BOOGEYMAN_PASTLIFE_MESSAGE_PT3.get());
        });
        TaskScheduler.scheduleTask(Time.seconds(14), () -> {
            ServerPlayer boogeyNew = ref.get();
            if (boogeyNew != null) ((IPlayer) boogeyNew).ls$message(ModifiableText.BOOGEYMAN_PASTLIFE_MESSAGE_PT4.get());
        });
        TaskScheduler.scheduleTask(Time.seconds(17), () -> {
            ServerPlayer boogeyNew = ref.get();
            if (boogeyNew != null) ((IPlayer) boogeyNew).ls$message(ModifiableText.BOOGEYMAN_PASTLIFE_MESSAGE_PT5.get());
        });

        if (boogeyman != null && boogeyman.killsNeeded != 1) {
            TaskScheduler.scheduleTask(Time.seconds(20), () -> {
                ServerPlayer boogeyNew = ref.get();
                if (boogeyNew != null) ((IPlayer) boogeyNew).ls$message(ModifiableText.BOOGEYMAN_PASTLIFE_MESSAGE_PT6.get(boogeyman.killsNeeded, TextUtils.pluralize("kill", boogeyman.killsNeeded)));
            });
        }
    }
}
