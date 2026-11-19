package dev.redgamer6427a.accomplice.mixin;

import dev.redgamer6427a.accomplice.util.HeadHatState;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.skull.SkullModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkullModel.class)
public abstract class SkullModelMixin {

    @Shadow @Final
    protected ModelPart head;

    @Inject(method = "setupAnim*", at = @At("TAIL"))
    private void accomplice$hideHat(CallbackInfo ci) {
        ModelPart hat = null;
        if (head.hasChild("hat")) {
            hat = head.getChild("hat");
        } else {
            ModelPart root = ((Model) (Object) this).root();
            if (root.hasChild("hat")) hat = root.getChild("hat");
        }
        if (hat != null) {
            hat.visible = !HeadHatState.hideHat;
        }
    }
}