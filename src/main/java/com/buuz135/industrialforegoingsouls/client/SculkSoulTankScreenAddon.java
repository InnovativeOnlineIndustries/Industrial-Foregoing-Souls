package com.buuz135.industrialforegoingsouls.client;

import com.buuz135.industrialforegoingsouls.IndustrialForegoingSouls;
import com.buuz135.industrialforegoingsouls.block.tile.SoulLaserBaseBlockEntity;
import com.buuz135.industrialforegoingsouls.config.ConfigSoulLaserBase;
import com.hrznstudio.titanium.client.screen.addon.BasicScreenAddon;
import com.hrznstudio.titanium.client.screen.asset.IAssetProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class SculkSoulTankScreenAddon extends BasicScreenAddon {

    private final SoulLaserBaseBlockEntity soulLaserBaseBlockEntity;
    private List<GuiParticle> particleList = new ArrayList<>();
    private long lastCheckedForParticle;

    public SculkSoulTankScreenAddon(int posX, int posY, SoulLaserBaseBlockEntity soulLaserBaseBlockEntity) {
        super(posX, posY);
        this.soulLaserBaseBlockEntity = soulLaserBaseBlockEntity;
        this.lastCheckedForParticle = Minecraft.getInstance().level.getGameTime();
    }

    @Override
    public void drawBackgroundLayer(GuiGraphicsExtractor guiGraphics, Screen screen, IAssetProvider provider, int guiX, int guiY, int mouseX, int mouseY, float partialTicks) {
        var fullAmount = Math.min(1, soulLaserBaseBlockEntity.getSoulAmount() / (double) ConfigSoulLaserBase.SOUL_STORAGE_AMOUNT);
        var currentTime = Minecraft.getInstance().level.getGameTime();
        if (this.lastCheckedForParticle != currentTime) {
            var random = Minecraft.getInstance().level.getRandom();
            if (random.nextDouble() <= fullAmount) {
                particleList.add(new GuiParticle(random.nextInt(getXSize() - 14), getYSize() - 17 - random.nextInt(10), currentTime));
            }
            this.lastCheckedForParticle = currentTime;
        }
        var ageTick = 3;
        if (currentTime % ageTick == 0) {
            particleList.removeIf(guiParticle -> ((currentTime - guiParticle.age) / ageTick) > 10);
        }
        for (GuiParticle guiParticle : particleList) {
            var particleAge = ((currentTime - guiParticle.age) / (double) ageTick);
            var extraY = -((getYSize() - 32) / 10D) * particleAge;
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("textures/particle/sculk_soul_" + Math.max(0, Math.min(10, (int) particleAge)) + ".png"), this.getPosX() + guiX + guiParticle.x, (int) (this.getPosY() + guiY + guiParticle.y + extraY), 0, 0, 16, 16, 16, 16);
        }
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath(IndustrialForegoingSouls.MOD_ID, "textures/gui/soul_tank.png"), this.getPosX() + guiX, this.getPosY() + guiY, 0, 0, 65, 60, 65, 60);
    }

    @Override
    public void drawForegroundLayer(GuiGraphicsExtractor guiGraphics, Screen screen, IAssetProvider provider, int guiX, int guiY, int mouseX, int mouseY, float partialTicks) {
    }

    @Override
    public List<Component> getTooltipLines() {
        var fullAmount = Math.min(1, soulLaserBaseBlockEntity.getSoulAmount() / (double) ConfigSoulLaserBase.SOUL_STORAGE_AMOUNT);
        return List.of(Component.translatable("industrialforegoingsouls.soul_storage").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(new DecimalFormat("##.##").format(fullAmount * 100) + "%").withStyle(ChatFormatting.WHITE)));
    }

    @Override
    public int getXSize() {
        return 65;
    }

    @Override
    public int getYSize() {
        return 60;
    }

    private class GuiParticle {

        private int x;
        private int y;
        private long age;

        public GuiParticle(int x, int y, long age) {
            this.x = x;
            this.y = y;
            this.age = age;
        }
    }
}
