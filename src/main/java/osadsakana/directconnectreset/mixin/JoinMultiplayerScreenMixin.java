package osadsakana.directconnectreset.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips the multiplayer server list when it is opened from the title screen's Multiplayer
 * button and goes straight to the Direct Connection screen. Backing out returns to the
 * server list as usual.
 */
@Mixin(JoinMultiplayerScreen.class)
public abstract class JoinMultiplayerScreenMixin extends Screen {
    @Unique
    private static final String DIRECT_CONNECTION_KEY = "selectServer.direct";

    @Unique
    private boolean directConnectReset$openDirectJoin;

    protected JoinMultiplayerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "<init>(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("RETURN"))
    private void directConnectReset$onConstruct(Screen lastScreen, CallbackInfo ci) {
        // Only when created by the title screen's button (directly or via the safety
        // warning). Refresh (F5), disconnects and kicks also pass a TitleScreen as the
        // parent, but the screen being shown at that moment is a different one.
        Screen current = Minecraft.getInstance().gui.screen();
        this.directConnectReset$openDirectJoin = lastScreen instanceof TitleScreen
            && (current == lastScreen || current instanceof SafetyScreen);
    }

    // Queued for the start of the next game tick: never switches screens in the middle of
    // init(), and runs before the server list is rendered or pinged even once.
    @Inject(method = "init", at = @At("RETURN"))
    private void directConnectReset$onInit(CallbackInfo ci) {
        if (!this.directConnectReset$openDirectJoin) {
            return;
        }
        this.directConnectReset$openDirectJoin = false;

        Minecraft minecraft = Minecraft.getInstance();
        minecraft.schedule(() -> {
            if (minecraft.gui.screen() == (Object) this) {
                this.directConnectReset$pressDirectConnection();
            }
        });
    }

    @Unique
    private void directConnectReset$pressDirectConnection() {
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
