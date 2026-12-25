package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.sign.HangingSignBlockEntity;
import fr.frostbreker.onetwentyone.garden.sign.PaleOakSignBlock;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.resources.I18n;
import net.minecraft.network.play.client.CPacketUpdateSign;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

/** Types the text of a sign of the mod. The screen of the game turns the signs that it does not know away from the player. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, value = Side.CLIENT)
public class PaleSignScreen extends GuiScreen {
    private final TileEntitySign sign;
    private int frame;
    private int line;

    public PaleSignScreen(TileEntitySign sign) {
        this.sign = sign;
    }

    @SubscribeEvent
    public static void onOpen(GuiOpenEvent event) {
        if (event.getGui() instanceof GuiEditSign screen) {
            TileEntitySign sign = ReflectionHelper.getPrivateValue(GuiEditSign.class, screen, "tileSign", "field_146848_f");
            if (sign instanceof PaleOakSignBlock.SignTile || sign instanceof HangingSignBlockEntity) {
                event.setGui(new PaleSignScreen(sign));
            }
        }
    }

    private boolean isHanging() {
        return this.sign instanceof HangingSignBlockEntity;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        Keyboard.enableRepeatEvents(true);
        this.addButton(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 120, I18n.format("gui.done")));
        this.sign.setEditable(false);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        this.sign.lineBeingEdited = -1;
        NetHandlerPlayClient connection = this.mc.getConnection();
        if (connection != null) {
            connection.sendPacket(new CPacketUpdateSign(this.sign.getPos(), this.sign.signText));
        }
        this.sign.setEditable(true);
    }

    @Override
    public void updateScreen() {
        this.frame++;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        this.sign.markDirty();
        this.mc.displayGuiScreen(null);
    }

    @Override
    protected void keyTyped(char typed, int key) {
        if (key == Keyboard.KEY_UP) {
            this.line = this.line - 1 & 3;
        }
        if (key == Keyboard.KEY_DOWN || key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
            this.line = this.line + 1 & 3;
        }
        String text = this.sign.signText[this.line].getUnformattedText();
        if (key == Keyboard.KEY_BACK && !text.isEmpty()) {
            text = text.substring(0, text.length() - 1);
        }
        if (ChatAllowedCharacters.isAllowedCharacter(typed) && this.fontRenderer.getStringWidth(text + typed) <= (this.isHanging() ? 60 : 90)) {
            text = text + typed;
        }
        this.sign.signText[this.line] = new TextComponentString(text);
        if (key == Keyboard.KEY_ESCAPE) {
            this.actionPerformed(this.buttonList.get(0));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, I18n.format("sign.edit"), this.width / 2, 40, 0xFFFFFF);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.width / 2.0F, 0.0F, 50.0F);
        GlStateManager.scale(-93.75F, -93.75F, -93.75F);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(PaleSignRenderer.rotation(this.sign), 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(0.0F, -1.0625F, 0.0F);
        if (this.frame / 6 % 2 == 0) {
            this.sign.lineBeingEdited = this.line;
        }
        TileEntityRendererDispatcher.instance.render(this.sign, -0.5D, -0.75D, -0.5D, 0.0F);
        this.sign.lineBeingEdited = -1;
        GlStateManager.popMatrix();
        super.drawScreen(mouseX, mouseY, partialTick);
    }
}
