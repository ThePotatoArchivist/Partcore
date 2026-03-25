package archives.tater.partcore.mixin.client;

import archives.tater.partcore.Partcore;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;

@Mixin(Gui.class)
public class GuiMixin {
    @ModifyExpressionValue(
            method = "extractHearts",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/LevelData;isHardcore()Z")
    )
    private boolean checkPlayer(boolean original, @Local(argsOnly = true) Player player) {
        return original || Partcore.isHardcore(player);
    }
}