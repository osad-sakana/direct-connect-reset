package osadsakana.directconnectreset.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips the multiplayer server list when it is opened from the title screen and goes
 * straight to the Direct Connection screen. Backing out returns to the server list as usual.
 */
@Mixin(JoinMultiplayerScreen.class)
public abstract class JoinMultiplayerScreenMixin extends Screen {
    private static final String DIRECT_CONNECTION_KEY = "selectServer.direct";

    @Unique
    private boolean directConnectReset$openDirectJoin;

    protected JoinMultiplayerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void directConnectReset$onConstruct(Screen lastScreen, CallbackInfo ci) {
        this.directConnectReset$openDirectJoin = lastScreen instanceof TitleScreen;
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void directConnectReset$onInit(CallbackInfo ci) {
        if (!this.directConnectReset$openDirectJoin) {
            return;
        }
        this.directConnectReset$openDirectJoin = false;

        for (GuiEventListener child : this.children()) {
            if (child instanceof Button button && directConnectReset$isDirectConnectionButton(button)) {
                button.onPress(null);
                return;
            }
        }
    }

    @Unique
    private static boolean directConnectReset$isDirectConnectionButton(AbstractWidget widget) {
        return widget.getMessage().getContents() instanceof TranslatableContents contents
            && DIRECT_CONNECTION_KEY.equals(contents.getKey());
    }
}
