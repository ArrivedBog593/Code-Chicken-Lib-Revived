package velrondevs.codechickenlib.gui.modular;

import velrondevs.codechickenlib.gui.modular.elements.GuiElement;
import velrondevs.codechickenlib.gui.modular.lib.GuiRender;
import velrondevs.codechickenlib.gui.modular.lib.container.ContainerGuiProvider;
import velrondevs.codechickenlib.gui.modular.lib.container.ContainerScreenAccess;
import velrondevs.codechickenlib.gui.modular.lib.geometry.GeoParam;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Container screen implementation for {@link ModularGui}.
 *
 * <p>
 * Created by brandon3055 on 08/09/2023
 */
public class ModularGuiContainer<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> implements ContainerScreenAccess<T> {

    public final ModularGui modularGui;

    public ModularGuiContainer(T containerMenu, Inventory inventory, ContainerGuiProvider<T> provider) {
        super(containerMenu, inventory, Component.empty());
        provider.setMenuAccess(this);
        this.modularGui = new ModularGui(provider);
        this.modularGui.setScreen(this);
    }

    public ModularGui getModularGui() {
        return modularGui;
    }

    @NotNull
    @Override
    public Component getTitle() {
        return modularGui.getGuiTitle();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return modularGui.closeOnEscape();
    }

    @Override
    protected void init() {
        modularGui.onScreenInit(minecraft, font, width, height);
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        modularGui.onScreenInit(minecraft, font, width, height);
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (modularGui.renderBackground()) {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        GuiElement<?> root = modularGui.getRoot();
        topPos = (int) root.getValue(GeoParam.TOP);
        leftPos = (int) root.getValue(GeoParam.LEFT);
        imageWidth = (int) root.getValue(GeoParam.WIDTH);
        imageHeight = (int) root.getValue(GeoParam.HEIGHT);

        GuiRender render = GuiRender.convert(graphics);
        modularGui.render(render, partialTicks);

        boolean floatingItem;
        if (modularGui.vanillaSlotRendering()) {
            super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
            floatingItem = false;
        } else {
            Slot prevHovered = hoveredSlot;
            hoveredSlot = null;
            for (Slot slot : menu.slots) {
                if (slot.isActive() && isHovering(slot, mouseX, mouseY)) {
                    hoveredSlot = slot;
                    break;
                }
            }

            graphics.pose().pushMatrix();
            graphics.pose().translate(leftPos, topPos);
            NeoForge.EVENT_BUS.post(new ContainerScreenEvent.Render.Foreground(this, graphics, mouseX, mouseY));
            graphics.pose().popMatrix();
            NeoForge.EVENT_BUS.post(new ScreenEvent.Render.Foreground(this, graphics, mouseX, mouseY, partialTicks));

            floatingItem = !draggingItem.isEmpty() || !menu.getCarried().isEmpty();
            super.extractCarriedItem(graphics, mouseX, mouseY);
            super.extractSnapbackItem(graphics);
            floatingItem &= modularGui.doesFloatingItemDisableToolTips();
        }

        //Ensure we render overlay on top of things like JEI
        graphics.nextStratum();
        if (!floatingItem && !renderHoveredStackToolTip(render, mouseX, mouseY)) {
            modularGui.renderOverlay(render, partialTicks);
        }
    }

    protected boolean renderHoveredStackToolTip(GuiRender render, int mouseX, int mouseY) {
        if (modularGui.vanillaSlotRendering()) return false;
        if (this.menu.getCarried().isEmpty() && this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            GuiElement<?> handler = modularGui.getSlotHandler(hoveredSlot);
            if (handler != null && (handler.blockMouseOver(handler, mouseX, mouseY) || !handler.isMouseOver())) {
                return false;
            }
            ItemStack itemStack = this.hoveredSlot.getItem();
            render.toolTipWithImage(this.getTooltipFromContainerItem(itemStack), itemStack.getTooltipImage(), itemStack, mouseX, mouseY);
            return true;
        }
        return false;
    }

    @Override
    protected void containerTick() {
        modularGui.tick();
    }

    @Override
    public void removed() {
        super.removed();
        modularGui.onGuiClose();
    }

    //=== Input Pass-though ===//

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        modularGui.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return modularGui.mouseClicked(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        return modularGui.mouseReleased(event.x(), event.y(), event.button()) || super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return modularGui.mouseScrolled(mouseX, mouseY, scrollX, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return modularGui.keyPressed(event.key(), event.scancode(), event.modifiers()) || super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return modularGui.keyReleased(event.key(), event.scancode(), event.modifiers()) || super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return (event.codepoint() < 0x10000 && modularGui.charTyped((char) event.codepoint(), ModularGui.currentModifiers())) || super.charTyped(event);
    }

    //=== AbstractContainerMenu Overrides ===//

    @Override
    protected void extractLabels(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        //Disable vanilla title and inventory name rendering
        if (modularGui.vanillaSlotRendering()) {
            super.extractLabels(graphics, mouseX, mouseY);
        }
    }

    @Override
    protected void extractSlots(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (modularGui.vanillaSlotRendering()) {
            super.extractSlots(graphics, mouseX, mouseY);
        }
    }

    //Modular gui friendly version of the slot render
    @Override
    public void renderSlot(GuiRender render, Slot slot) {
        if (modularGui.vanillaSlotRendering()) return;
        int slotX = slot.x + leftPos;
        int slotY = slot.y + topPos;
        ItemStack slotStack = slot.getItem();
        boolean dragingToSlot = false;
        boolean dontRenderItem = slot == this.clickedSlot && !this.draggingItem.isEmpty() && !this.isSplittingStack;

        ItemStack carriedStack = this.menu.getCarried();
        String countString = null;
        if (slot == this.clickedSlot && !this.draggingItem.isEmpty() && this.isSplittingStack && !slotStack.isEmpty()) {
            slotStack = slotStack.copyWithCount(slotStack.getCount() / 2);
        } else if (this.isQuickCrafting && this.quickCraftSlots.contains(slot) && !carriedStack.isEmpty()) {
            if (this.quickCraftSlots.size() == 1) {
                return;
            }

            if (AbstractContainerMenu.canItemQuickReplace(slot, carriedStack, true) && this.menu.canDragTo(slot)) {
                dragingToSlot = true;
                int k = Math.min(carriedStack.getMaxStackSize(), slot.getMaxStackSize(carriedStack));
                int l = slot.getItem().isEmpty() ? 0 : slot.getItem().getCount();
                int m = AbstractContainerMenu.getQuickCraftPlaceCount(this.quickCraftSlots.size(), this.quickCraftingType, carriedStack) + l;
                if (m > k) {
                    m = k;
                    countString = ChatFormatting.YELLOW.toString() + k;
                }

                slotStack = carriedStack.copyWithCount(m);
            } else {
                this.quickCraftSlots.remove(slot);
                this.recalculateQuickCraftRemaining();
            }
        }

        if (!dontRenderItem) {
            if (dragingToSlot) {
                //Highlights slots when doing a drag place operation.
                render.fill(slotX, slotY, slotX + 16, slotY + 16, 0x80ffffff);
            }
            render.renderItem(slotStack, slotX, slotY, 16, slot.x + (slot.y * this.imageWidth)); //TODO May want a random that does not change if the slot is moved.
            render.renderItemDecorations(slotStack, slotX, slotY, countString);
        }
    }

    @Override
    public boolean isHovering(@NotNull Slot slot, double mouseX, double mouseY) {
        GuiElement<?> handler = modularGui.getSlotHandler(slot);
        if (handler != null && (!handler.isEnabled() || !handler.isMouseOver())) {
            return false;
        }
        return super.isHovering(slot, mouseX, mouseY);
    }

    @Override
    protected void slotClicked(@Nullable Slot slot, int slotId, int buttonNum, @NotNull ContainerInput containerInput) {
        if (slot != null) {
            GuiElement<?> handler = modularGui.getSlotHandler(slot);
            if (handler != null && !handler.isEnabled()) return;
        }
        super.slotClicked(slot, slotId, buttonNum, containerInput);
    }
}
