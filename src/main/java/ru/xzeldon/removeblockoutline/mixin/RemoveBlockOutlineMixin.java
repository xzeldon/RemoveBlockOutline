//? if =1.21.9 {
/*package ru.xzeldon.removeblockoutline.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.xzeldon.removeblockoutline.RemoveBlockOutlineClient;

// Fabric API for 1.21.9 has no block outline event.
@Mixin(LevelRenderer.class)
public class RemoveBlockOutlineMixin {
    @Inject(method = "renderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void onRenderBlockOutline(MultiBufferSource.BufferSource bufferSource, PoseStack poseStack, boolean translucent, LevelRenderState levelRenderState, CallbackInfo ci) {
        if (!RemoveBlockOutlineClient.CONFIG.isEnableBlockOutline()) {
            ci.cancel();
        }
    }
}
*///?}
