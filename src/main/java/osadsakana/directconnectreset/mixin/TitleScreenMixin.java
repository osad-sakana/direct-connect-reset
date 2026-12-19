package osadsakana.directconnectreset.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * On game startup, presses the title screen's Multiplayer button once so the player lands on
 * the Direct Connection screen right away. Going through the real button keeps vanilla's
 * multiplayer-disabled check and safety warning intact.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    @Unique
    private static final String MULTIPLAYER_KEY = "menu.multiplayer";

    @Unique
    private static boolean directConnectReset$startupHandled;

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void directConnectReset$onInit(CallbackInfo ci) {
        if (directConnectReset$startupHandled) {
            return;
        }
        directConnectReset$startupHandled = true;

        Minecraft minecraft = Minecraft.getInstance();
        minecraft.schedule(() -> {
            if (minecraft.gui.screen() == (Object) this) {
                this.directConnectReset$pressMultiplayer();
            }
        });
    }

    @Unique
    private void directConnectReset$pressMultiplayer() {
        for (GuiEventListener child : this.children()) {
            if (child instanceof Button button
                && button.active
                && button.getMessage().getContents() instanceof TranslatableContents contents
                && MULTIPLAYER_KEY.equals(contents.getKey())) {
                button.onPress(null);
                return;
            }
        }
    }
}
