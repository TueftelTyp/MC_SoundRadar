package de.tuefteltyp.soundradar.mixin;
import de.tuefteltyp.soundradar.Radar;
import java.util.Map;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.ChannelAccess;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
 @Shadow @Final private Map<SoundInstance,ChannelAccess.ChannelHandle> instanceToChannel;
 @Inject(method="tick",at=@At("TAIL")) private void soundradar$tick(boolean paused,CallbackInfo ci){Radar.capture(instanceToChannel);}
 @Inject(method="stopAll",at=@At("TAIL")) private void soundradar$clear(CallbackInfo ci){Radar.clear();}
}
