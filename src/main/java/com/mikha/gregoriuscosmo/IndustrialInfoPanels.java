package com.mikha.gregoriuscosmo;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IUIMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class IndustrialInfoPanels {
    private static final UUID DEFAULT_OWNER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    public static MachineDefinition TELEMETRY_SENSOR_HATCH;
    public static ItemEntry<TelemetrySensorCardItem> TELEMETRY_SENSOR_CARD;
    public static BlockEntry<IndustrialInfoPanelBlock> INDUSTRIAL_INFO_PANEL;
    public static BlockEntry<InfoPanelExtenderBlock> INFO_PANEL_EXTENDER;
    public static BlockEntityEntry<IndustrialInfoPanelBE> INDUSTRIAL_INFO_PANEL_BE;
    public static MenuType<InfoPanelMenu> INFO_PANEL_MENU;

    public static final int[] BG_COLORS = { 0xFF0A2414, 0xFF0A1B2E, 0xFF291806, 0xFF2B0909, 0xFF101014, 0xFFE6EAF0 };
    public static final String[] BG_NAMES = { "Dark Green", "Deep Blue", "Dark Amber", "Alert Maroon", "Obsidian", "Light Silver" };

    public static final int[] FG_COLORS = { 0xFF39FF7A, 0xFF47D7FF, 0xFFFFB732, 0xFFFF4C4C, 0xFFF5F7FA, 0xFFD966FF, 0xFF11141A };
    public static final String[] FG_NAMES = { "Nuclear Green", "Cyber Cyan", "Reactor Amber", "Alert Red", "Pure White", "Plasma Violet", "Carbon Black" };

    public enum PanelShapeMode implements StringRepresentable {
        FLAT("flat", "Flat Wall (3px)"),
        CUBE("cube", "Full Cube Block"),
        SLOPED("sloped", "Sloped Console (45)");

        private final String id;
        public final String label;
        PanelShapeMode(String id, String label) { this.id = id; this.label = label; }
        @Override public String getSerializedName() { return id; }
    }

    public static void registerAll(GTRegistrate reg) {
        TELEMETRY_SENSOR_HATCH = reg.machine("telemetry_sensor_hatch", TelemetrySensorHatchMachine::new)
                .langValue("Multiblock Telemetry Sensor Hatch")
                .tier(GTValues.IV)
                .overlayTieredHullModel("computer_monitor_cover")
                .register();

        TELEMETRY_SENSOR_CARD = reg.item("telemetry_sensor_card", p -> new TelemetrySensorCardItem(p.stacksTo(1)))
                .lang("Telemetry Sensor Card")
                .register();

        INDUSTRIAL_INFO_PANEL = reg.block("industrial_info_panel", p -> new IndustrialInfoPanelBlock(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().lightLevel(s -> 7)))
                .lang("Industrial Information Panel")
                .item(BlockItem::new)
                .build()
                .register();

        INFO_PANEL_EXTENDER = reg.block("info_panel_extender", p -> new InfoPanelExtenderBlock(BlockBehaviour.Properties.of().strength(2.0f).noOcclusion().lightLevel(s -> 5)))
                .lang("Information Panel Screen Extender")
                .item(BlockItem::new)
                .build()
                .register();

        INDUSTRIAL_INFO_PANEL_BE = reg.blockEntity("industrial_info_panel", IndustrialInfoPanelBE::new)
                .validBlocks(INDUSTRIAL_INFO_PANEL)
                .register();
    }

    public static void registerMenu(net.neoforged.neoforge.registries.RegisterEvent event) {
        if (event.getRegistryKey().equals(net.minecraft.core.registries.Registries.MENU)) {
            INFO_PANEL_MENU = IMenuTypeExtension.create((windowId, inv, buf) -> new InfoPanelMenu(windowId, inv, buf.readBlockPos()));
            event.register(net.minecraft.core.registries.Registries.MENU, ResourceLocation.fromNamespaceAndPath("gic", "info_panel_menu"), () -> INFO_PANEL_MENU);
        }
    }

    public record PanelConfigPayload(BlockPos pos, int action) implements CustomPacketPayload {
        public static final Type<PanelConfigPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("gic", "panel_cfg"));
        public static final StreamCodec<FriendlyByteBuf, PanelConfigPayload> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> { buf.writeBlockPos(p.pos); buf.writeInt(p.action); },
                buf -> new PanelConfigPayload(buf.readBlockPos(), buf.readInt())
        );
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

        public static void handleServer(PanelConfigPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer sp && sp.level().getBlockEntity(msg.pos) instanceof IndustrialInfoPanelBE be) {
                    be.applyAction(msg.action);
                }
            });
        }
    }

    public static class TelemetrySensorHatchMachine extends MultiblockPartMachine implements IUIMachine {
        protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(TelemetrySensorHatchMachine.class, MultiblockPartMachine.MANAGED_FIELD_HOLDER);
        public TelemetrySensorHatchMachine(IMachineBlockEntity holder) { super(holder); }
        @Override public ManagedFieldHolder getFieldHolder() { return MANAGED_FIELD_HOLDER; }

        @Override
        public ModularUI createUI(Player player) {
            var root = new WidgetGroup(0, 0, 210, 95);
            root.setBackground(GuiTextures.BACKGROUND);
            root.addWidget(new LabelWidget(10, 8, "Telemetry Sensor Hatch"));
            var disp = new WidgetGroup(8, 24, 194, 62);
            disp.setBackground(GuiTextures.DISPLAY);
            disp.addWidget(new ComponentPanelWidget(6, 6, list -> {
var ctrls = getControllers();
if (ctrls.isEmpty()) list.add(Component.literal("Status: NO MULTIBLOCK").withStyle(ChatFormatting.RED));
else {
var c = ctrls.first();
list.add(Component.literal("Target: " + c.self().getDefinition().getBlock().getName().getString()).withStyle(ChatFormatting.AQUA));
list.add(Component.literal("State: " + (c.isFormed() ? "FORMED" : "NOT FORMED")).withStyle(c.isFormed() ? ChatFormatting.GREEN : ChatFormatting.RED));
}
list.add(Component.literal("RMB with Sensor Card to bind!").withStyle(ChatFormatting.GRAY));
}));
root.addWidget(disp);
return new ModularUI(210, 95, this, player).widget(root);
}
}
public static class TelemetrySensorCardItem extends Item {
public TelemetrySensorCardItem(Properties props) { super(props); }
@Override
public InteractionResult useOn(UseOnContext ctx) {
Level lvl = ctx.getLevel();
BlockPos pos = ctx.getClickedPos();
Player player = ctx.getPlayer();
if (lvl.getBlockEntity(pos) instanceof IMachineBlockEntity mbe) {
MetaMachine mm = mbe.getMetaMachine();
if (mm != null) {
if (!lvl.isClientSide) {
CompoundTag tag = new CompoundTag();
tag.putString("Dim", lvl.dimension().location().toString());
tag.putInt("X", pos.getX());
tag.putInt("Y", pos.getY());
tag.putInt("Z", pos.getZ());
String label = mm.getDefinition().getBlock().getName().getString();
if (mm instanceof TelemetrySensorHatchMachine th && !th.getControllers().isEmpty()) {
label = th.getControllers().first().self().getDefinition().getBlock().getName().getString();
}
tag.putString("Label", label);
ctx.getItemInHand().set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
if (player != null) {
player.displayClientMessage(Component.literal("Linked Sensor Card -> " + label + " [" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]").withStyle(ChatFormatting.GREEN), true);
}
}
return InteractionResult.sidedSuccess(lvl.isClientSide);
}
}
return InteractionResult.PASS;
}
@Override
public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
if (cd != null && cd.copyTag().contains("X")) {
CompoundTag t = cd.copyTag();
tooltip.add(Component.literal("Linked: " + t.getString("Label")).withStyle(ChatFormatting.AQUA));
tooltip.add(Component.literal("Coords: " + t.getInt("X") + ", " + t.getInt("Y") + ", " + t.getInt("Z") + " (" + t.getString("Dim") + ")").withStyle(ChatFormatting.GRAY));
} else {
tooltip.add(Component.literal("RMB on Telemetry Hatch or Machine to bind").withStyle(ChatFormatting.YELLOW));
}
}
}
public static class IndustrialInfoPanelBlock extends HorizontalDirectionalBlock implements EntityBlock {
public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
public static final EnumProperty<PanelShapeMode> SHAPE_MODE = EnumProperty.create("shape", PanelShapeMode.class);
private static final VoxelShape FLAT_N = Block.box(0, 0, 13, 16, 16, 16);
private static final VoxelShape FLAT_S = Block.box(0, 0, 0, 16, 16, 3);
private static final VoxelShape FLAT_W = Block.box(13, 0, 0, 16, 16, 16);
private static final VoxelShape FLAT_E = Block.box(0, 0, 0, 3, 16, 16);
public IndustrialInfoPanelBlock(Properties props) {
super(props);
registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SHAPE_MODE, PanelShapeMode.FLAT));
}
@Override protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(IndustrialInfoPanelBlock::new); }
@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, SHAPE_MODE); }
@Override public BlockState getStateForPlacement(BlockPlaceContext ctx) { return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(SHAPE_MODE, PanelShapeMode.FLAT); }
@Override
public VoxelShape getShape(BlockState st, BlockGetter lvl, BlockPos pos, CollisionContext ctx) {
return switch (st.getValue(FACING)) {
case SOUTH -> FLAT_S;
case WEST -> FLAT_W;
case EAST -> FLAT_E;
default -> FLAT_N;
};
}
@Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState st) { return new IndustrialInfoPanelBE(INDUSTRIAL_INFO_PANEL_BE.get(), pos, st); }
@Nullable @Override
public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level lvl, BlockState st, BlockEntityType<T> type) {
return lvl.isClientSide ? null : (l, p, s, be) -> { if (be instanceof IndustrialInfoPanelBE panel) panel.serverTick(); };
}
@Override
protected InteractionResult useWithoutItem(BlockState st, Level lvl, BlockPos pos, Player player, BlockHitResult hit) {
if (!lvl.isClientSide && player instanceof ServerPlayer sp && lvl.getBlockEntity(pos) instanceof IndustrialInfoPanelBE be) {
sp.openMenu(be, buf -> buf.writeBlockPos(pos));
}
return InteractionResult.sidedSuccess(lvl.isClientSide);
}
@Override
protected ItemInteractionResult useItemOn(ItemStack stack, BlockState st, Level lvl, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
if (!lvl.isClientSide && player instanceof ServerPlayer sp && lvl.getBlockEntity(pos) instanceof IndustrialInfoPanelBE be) {
sp.openMenu(be, buf -> buf.writeBlockPos(pos));
}
return ItemInteractionResult.sidedSuccess(lvl.isClientSide);
}
}
public static class InfoPanelExtenderBlock extends HorizontalDirectionalBlock {
public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
public static final EnumProperty<PanelShapeMode> SHAPE_MODE = EnumProperty.create("shape", PanelShapeMode.class);
private static final VoxelShape FLAT_N = Block.box(0, 0, 13, 16, 16, 16);
private static final VoxelShape FLAT_S = Block.box(0, 0, 0, 16, 16, 3);
private static final VoxelShape FLAT_W = Block.box(13, 0, 0, 16, 16, 16);
private static final VoxelShape FLAT_E = Block.box(0, 0, 0, 3, 16, 16);
public InfoPanelExtenderBlock(Properties props) {
super(props);
registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SHAPE_MODE, PanelShapeMode.FLAT));
}
@Override protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(InfoPanelExtenderBlock::new); }
@Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, SHAPE_MODE); }
@Override public BlockState getStateForPlacement(BlockPlaceContext ctx) { return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(SHAPE_MODE, PanelShapeMode.FLAT); }
@Override
public VoxelShape getShape(BlockState st, BlockGetter lvl, BlockPos pos, CollisionContext ctx) {
return switch (st.getValue(FACING)) {
case SOUTH -> FLAT_S;
case WEST -> FLAT_W;
case EAST -> FLAT_E;
default -> FLAT_N;
};
}
}
public static class IndustrialInfoPanelBE extends BlockEntity implements MenuProvider {
public final ItemStackHandler cardInv = new ItemStackHandler(1) {
@Override protected void onContentsChanged(int slot) { setChanged(); if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
@Override public boolean isItemValid(int slot, ItemStack stack) { return stack.getItem() instanceof TelemetrySensorCardItem; }
};
public int bgIndex = 0;
public int fgIndex = 0;
public int textTiltIndex = 0;
public boolean showTitle = true;
public boolean showStatus = true;
public boolean showEu = true;
public boolean showBuffer = true;
public boolean showProgress = true;
public String lineTitle = "NO SENSOR CARD";
public String lineStatus = "INSERT SENSOR CARD IN GUI";
public String lineEu = "";
public String lineStorage = "";
public float progress = 0f;
public int screenWidth = 1;
public int screenHeight = 1;
public int offsetLeft = 0;
public int offsetUp = 0;
public IndustrialInfoPanelBE(BlockEntityType<?> type, BlockPos pos, BlockState st) { super(type, pos, st); }
@Override public Component getDisplayName() { return Component.translatable("block.gic.industrial_info_panel"); }
@Nullable @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new InfoPanelMenu(id, inv, worldPosition); }
public void applyAction(int action) {
switch (action) {
case 1 -> bgIndex = (bgIndex + 1) % BG_COLORS.length;
case 2 -> fgIndex = (fgIndex + 1) % FG_COLORS.length;
case 3 -> showTitle = !showTitle;
case 4 -> showStatus = !showStatus;
case 5 -> showEu = !showEu;
case 6 -> showBuffer = !showBuffer;
case 7 -> showProgress = !showProgress;
case 9 -> textTiltIndex = (textTiltIndex + 1) % 3;
}
setChanged();
if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
}
public void serverTick() {
if (!(level instanceof ServerLevel sl) || sl.getGameTime() % 10 != 0) return;
detectScreenBounds(sl);
ItemStack card = cardInv.getStackInSlot(0);
if (card.isEmpty() || !(card.getItem() instanceof TelemetrySensorCardItem)) {
lineTitle = "NO SENSOR CARD";
lineStatus = "INSERT SENSOR CARD IN GUI";
lineEu = "";
lineStorage = "";
progress = 0f;
} else {
CustomData cd = card.get(DataComponents.CUSTOM_DATA);
if (cd == null || !cd.copyTag().contains("X")) {
lineTitle = "UNBOUND CARD";
lineStatus = "RMB ON HATCH / MACHINE";
} else {
CompoundTag t = cd.copyTag();
BlockPos targetPos = new BlockPos(t.getInt("X"), t.getInt("Y"), t.getInt("Z"));
ResourceLocation dimId = ResourceLocation.tryParse(t.getString("Dim"));
ServerLevel targetLvl = sl;
if (dimId != null) {
for (ServerLevel candidate : sl.getServer().getAllLevels()) {
if (candidate.dimension().location().equals(dimId)) { targetLvl = candidate; break; }
}
}
if (!targetLvl.isLoaded(targetPos)) {
lineTitle = t.getString("Label");
lineStatus = "TARGET UNLOADED";
} else if (targetLvl.getBlockEntity(targetPos) instanceof IMachineBlockEntity mbe) {
MetaMachine mm = mbe.getMetaMachine();
IMultiController ctrlTarget = null;
if (mm instanceof TelemetrySensorHatchMachine th && !th.getControllers().isEmpty()) {
ctrlTarget = th.getControllers().first();
} else if (mm instanceof IMultiController mc) {
ctrlTarget = mc;
}
if (ctrlTarget != null) {
lineTitle = ctrlTarget.self().getDefinition().getBlock().getName().getString();
if (!ctrlTarget.isFormed()) {
lineStatus = "NOT FORMED";
progress = 0f;
lineEu = "EU/t: 0";
lineStorage = "Structure Incomplete";
} else if (ctrlTarget instanceof WirelessGridMultiblocks.EnergyMonumentMachine) {
UUID owner = ctrlTarget.self().getOwnerUUID() != null ? ctrlTarget.self().getOwnerUUID() : DEFAULT_OWNER;
var grid = WirelessGridData.get(sl).getGrid(owner);
lineStatus = "MONUMENT ACTIVE";
progress = 1f;
lineEu = "In: +" + WirelessGridParts.formatUnits(grid.lastTickIn) + " | Out: -" + WirelessGridParts.formatUnits(grid.lastTickOut) + " EU/t";
lineStorage = "Cloud: " + WirelessGridParts.formatUnits(grid.storedEU) + " EU";
} else if (ctrlTarget instanceof WorkableElectricMultiblockMachine wem) {
var rl = wem.getRecipeLogic();
lineStatus = rl.isWorking() ? "WORKING" : (rl.isSuspend() ? "SUSPENDED" : (rl.isWaiting() ? "WAITING" : "IDLE"));
progress = rl.getMaxProgress() > 0 ? Math.min(1f, (float) rl.getProgress() / rl.getMaxProgress()) : 0f;
long eut = 0L;
if (rl.isWorking() && rl.getLastRecipe() != null) {
var inEu = rl.getLastRecipe().getInputEUt();
var outEu = rl.getLastRecipe().getOutputEUt();
if (outEu != null && outEu.getTotalEU() > 0) eut = outEu.getTotalEU();
else if (inEu != null && inEu.getTotalEU() > 0) eut = -inEu.getTotalEU();
}
lineEu = eut == 0 ? "EU/t: 0" : ("EU/t: " + (eut > 0 ? "+" : "") + WirelessGridParts.formatUnits(eut));
long stored = wem.getEnergyContainer() != null ? wem.getEnergyContainer().getEnergyStored() : 0L;
long cap = wem.getEnergyContainer() != null ? wem.getEnergyContainer().getEnergyCapacity() : 0L;
lineStorage = cap > 0 ? ("Buffer: " + WirelessGridParts.formatUnits(stored) + " / " + WirelessGridParts.formatUnits(cap)) : "Ready";
} else {
lineStatus = "ONLINE";
progress = 1f;
lineEu = "State: Active";
lineStorage = "Multiblock Formed";
}
} else if (mm != null) {
lineTitle = mm.getDefinition().getBlock().getName().getString();
lineStatus = "ONLINE";
progress = 1f;
lineEu = "Singleblock Active";
lineStorage = "";
}
} else {
lineTitle = t.getString("Label");
lineStatus = "LINK LOST";
}
}
}
sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
}
private void detectScreenBounds(Level lvl) {
Direction facing = getBlockState().getValue(IndustrialInfoPanelBlock.FACING);
Direction right = facing.getCounterClockWise();
Direction left = facing.getClockWise();
int l = 0;
while (l < 8 && isExtender(lvl, worldPosition.relative(left, l + 1), facing)) l++;
int r = 0;
while (r < 8 && isExtender(lvl, worldPosition.relative(right, r + 1), facing)) r++;
int w = l + 1 + r;
BlockPos topLeft = worldPosition.relative(left, l);
int u = 0;
while (u < 6) {
boolean rowOk = true;
for (int dx = 0; dx < w; dx++) {
if (!isExtender(lvl, topLeft.relative(right, dx).above(u + 1), facing)) { rowOk = false; break; }
}
if (rowOk) u++; else break;
}
int d = 0;
while (d < 6) {
boolean rowOk = true;
for (int dx = 0; dx < w; dx++) {
if (!isExtender(lvl, topLeft.relative(right, dx).below(d + 1), facing)) { rowOk = false; break; }
}
if (rowOk) d++; else break;
}
offsetLeft = l;
offsetUp = u;
screenWidth = w;
screenHeight = u + 1 + d;
}
private boolean isExtender(Level lvl, BlockPos p, Direction facing) {
BlockState bs = lvl.getBlockState(p);
return bs.getBlock() instanceof InfoPanelExtenderBlock && bs.getValue(InfoPanelExtenderBlock.FACING) == facing;
}
@Override
protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider reg) {
super.saveAdditional(tag, reg);
tag.put("CardInv", cardInv.serializeNBT(reg));
tag.putInt("Bg", bgIndex);
tag.putInt("Fg", fgIndex);
tag.putInt("Tilt", textTiltIndex);
tag.putBoolean("STitle", showTitle);
tag.putBoolean("SStatus", showStatus);
tag.putBoolean("SEu", showEu);
tag.putBoolean("SBuf", showBuffer);
tag.putBoolean("SProg", showProgress);
tag.putString("LTitle", lineTitle);
tag.putString("LStatus", lineStatus);
tag.putString("LEu", lineEu);
tag.putString("LStor", lineStorage);
tag.putFloat("Prog", progress);
tag.putInt("SW", screenWidth);
tag.putInt("SH", screenHeight);
tag.putInt("OL", offsetLeft);
tag.putInt("OU", offsetUp);
}
@Override
protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider reg) {
super.loadAdditional(tag, reg);
if (tag.contains("CardInv")) cardInv.deserializeNBT(reg, tag.getCompound("CardInv"));
bgIndex = tag.getInt("Bg");
fgIndex = tag.getInt("Fg");
textTiltIndex = tag.getInt("Tilt");
showTitle = !tag.contains("STitle") || tag.getBoolean("STitle");
showStatus = !tag.contains("SStatus") || tag.getBoolean("SStatus");
showEu = !tag.contains("SEu") || tag.getBoolean("SEu");
showBuffer = !tag.contains("SBuf") || tag.getBoolean("SBuf");
showProgress = !tag.contains("SProg") || tag.getBoolean("SProg");
lineTitle = tag.getString("LTitle");
lineStatus = tag.getString("LStatus");
lineEu = tag.getString("LEu");
lineStorage = tag.getString("LStor");
progress = tag.getFloat("Prog");
screenWidth = Math.max(1, tag.getInt("SW"));
screenHeight = Math.max(1, tag.getInt("SH"));
offsetLeft = tag.getInt("OL");
offsetUp = tag.getInt("OU");
}
@Override
public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider reg) {
CompoundTag tag = new CompoundTag();
saveAdditional(tag, reg);
return tag;
}
@Nullable @Override
public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
}
}
public static class InfoPanelMenu extends AbstractContainerMenu {
public final BlockPos panelPos;
public final IndustrialInfoPanelBE panelBe;
public InfoPanelMenu(int id, Inventory playerInv, BlockPos pos) {
super(INFO_PANEL_MENU, id);
this.panelPos = pos;
this.panelBe = (playerInv.player.level().getBlockEntity(pos) instanceof IndustrialInfoPanelBE be) ? be : null;
ItemStackHandler handler = panelBe != null ? panelBe.cardInv : new ItemStackHandler(1);
this.addSlot(new SlotItemHandler(handler, 0, 14, 22));
for (int r = 0; r < 3; r++) {
for (int c = 0; c < 9; c++) {
this.addSlot(new Slot(playerInv, c + r * 9 + 9, 14 + c * 18, 128 + r * 18));
}
}
for (int c = 0; c < 9; c++) {
this.addSlot(new Slot(playerInv, c, 14 + c * 18, 186));
}
}
@Override public boolean stillValid(Player player) { return player.distanceToSqr(panelPos.getCenter()) <= 64.0; }
@Override
public ItemStack quickMoveStack(Player player, int index) {
ItemStack ret = ItemStack.EMPTY;
Slot slot = this.slots.get(index);
if (slot != null && slot.hasItem()) {
ItemStack st = slot.getItem();
ret = st.copy();
if (index == 0) {
if (!this.moveItemStackTo(st, 1, 37, true)) return ItemStack.EMPTY;
} else if (st.getItem() instanceof TelemetrySensorCardItem) {
if (!this.moveItemStackTo(st, 0, 1, false)) return ItemStack.EMPTY;
} else return ItemStack.EMPTY;
if (st.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
}
return ret;
}
}
@OnlyIn(Dist.CLIENT)
public static class InfoPanelScreen extends AbstractContainerScreen<InfoPanelMenu> {
public InfoPanelScreen(InfoPanelMenu menu, Inventory inv, Component title) {
super(menu, inv, title);
this.imageWidth = 190;
this.imageHeight = 210;
}
private void sendAction(int act) {
if (menu.panelBe != null) menu.panelBe.applyAction(act);
PacketDistributor.sendToServer(new PanelConfigPayload(menu.panelPos, act));
}
@Override
protected void init() {
super.init();
int x = leftPos, y = topPos;
addRenderableWidget(Button.builder(Component.literal("Screen Color"), b -> sendAction(1)).bounds(x + 38, y + 18, 68, 16).build());
addRenderableWidget(Button.builder(Component.literal("Text Color"), b -> sendAction(2)).bounds(x + 110, y + 18, 68, 16).build());
addRenderableWidget(Button.builder(Component.literal("Title"), b -> sendAction(3)).bounds(x + 12, y + 44, 52, 16).build());
addRenderableWidget(Button.builder(Component.literal("Status"), b -> sendAction(4)).bounds(x + 68, y + 44, 52, 16).build());
addRenderableWidget(Button.builder(Component.literal("EU/t"), b -> sendAction(5)).bounds(x + 124, y + 44, 52, 16).build());
addRenderableWidget(Button.builder(Component.literal("Buffer"), b -> sendAction(6)).bounds(x + 12, y + 64, 52, 16).build());
addRenderableWidget(Button.builder(Component.literal("Bar %"), b -> sendAction(7)).bounds(x + 68, y + 64, 52, 16).build());
addRenderableWidget(Button.builder(Component.literal("Tilt"), b -> sendAction(9)).bounds(x + 124, y + 64, 52, 16).build());
}
@Override
protected void renderBg(GuiGraphics gg, float pt, int mx, int my) {
int x = leftPos, y = topPos;
gg.fill(x, y, x + imageWidth, y + imageHeight, 0xFF2B2D31);
gg.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFC6C6C6);
gg.fill(x + 13, y + 21, x + 31, y + 39, 0xFF373737);
gg.fill(x + 14, y + 22, x + 30, y + 38, 0xFF8B8B8B);
for (int r = 0; r < 3; r++) {
for (int c = 0; c < 9; c++) {
int sx = x + 13 + c * 18, sy = y + 127 + r * 18;
gg.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
gg.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
}
}
for (int c = 0; c < 9; c++) {
int sx = x + 13 + c * 18, sy = y + 185;
gg.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
gg.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
}
}
@Override
public void render(GuiGraphics gg, int mx, int my, float pt) {
super.render(gg, mx, my, pt);
var be = menu.panelBe;
if (be != null) {
String info = "BG: " + BG_NAMES[be.bgIndex % BG_NAMES.length] + " | TXT: " + FG_NAMES[be.fgIndex % FG_NAMES.length];
gg.drawString(font, info, leftPos + 14, topPos + 92, 0xFF1E2229, false);
String flags = (be.showTitle ? "[Title] " : "") + (be.showStatus ? "[Stat] " : "") + (be.showEu ? "[EU] " : "") + (be.showBuffer ? "[Buf] " : "") + (be.showProgress ? "[%]" : "");
gg.drawString(font, flags, leftPos + 14, topPos + 106, 0xFF104020, false);
}
renderTooltip(gg, mx, my);
}
@Override
protected void renderLabels(GuiGraphics gg, int mx, int my) {
gg.drawString(font, "Industrial Info Panel", 8, 6, 0xFF202020, false);
}
}
@OnlyIn(Dist.CLIENT)
public static class InfoPanelRenderer implements BlockEntityRenderer<IndustrialInfoPanelBE> {
public InfoPanelRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context ctx) {}
@Override
public void render(IndustrialInfoPanelBE be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
BlockState st = be.getBlockState();
if (!(st.getBlock() instanceof IndustrialInfoPanelBlock)) return;
Direction facing = st.getValue(IndustrialInfoPanelBlock.FACING);
ps.pushPose();
ps.translate(0.5, 0.5, 0.5);
float rotY = switch (facing) {
case SOUTH -> 180f;
case WEST -> 90f;
case EAST -> -90f;
default -> 0f;
};
ps.mulPose(Axis.YP.rotationDegrees(rotY + 180f));
com.mojang.blaze3d.systems.RenderSystem.disableCull();
            ps.translate(-0.5 - be.offsetLeft, 0.5 + be.offsetUp, 0.316f);
float w = be.screenWidth;
float h = be.screenHeight;
int bg = BG_COLORS[be.bgIndex % BG_COLORS.length];
int fg = FG_COLORS[be.fgIndex % FG_COLORS.length];
var vc = buf.getBuffer(RenderType.gui());
var mat = ps.last().pose();
float pad = 0.04f;
int a = (bg >> 24) & 0xFF, r = (bg >> 16) & 0xFF, g = (bg >> 8) & 0xFF, b = bg & 0xFF;
vc.addVertex(mat, pad, -pad, 0f).setColor(r, g, b, a);
vc.addVertex(mat, pad, -h + pad, 0f).setColor(r, g, b, a);
vc.addVertex(mat, w - pad, -h + pad, 0f).setColor(r, g, b, a);
vc.addVertex(mat, w - pad, -pad, 0f).setColor(r, g, b, a);
if (be.showProgress) {
float barY1 = -h + 0.22f, barY2 = -h + 0.10f;
float barX1 = 0.08f, barX2 = w - 0.08f;
float fillX = barX1 + (barX2 - barX1) * Math.max(0f, Math.min(1f, be.progress));
int fr = (fg >> 16) & 0xFF, fgG = (fg >> 8) & 0xFF, fb = fg & 0xFF;
vc.addVertex(mat, barX1, barY1, 0.002f).setColor(fr, fgG, fb, 60);
vc.addVertex(mat, barX1, barY2, 0.002f).setColor(fr, fgG, fb, 60);
vc.addVertex(mat, barX2, barY2, 0.002f).setColor(fr, fgG, fb, 60);
vc.addVertex(mat, barX2, barY1, 0.002f).setColor(fr, fgG, fb, 60);
if (fillX > barX1) {
vc.addVertex(mat, barX1, barY1, 0.004f).setColor(fr, fgG, fb, 235);
vc.addVertex(mat, barX1, barY2, 0.004f).setColor(fr, fgG, fb, 235);
vc.addVertex(mat, fillX, barY2, 0.004f).setColor(fr, fgG, fb, 235);
vc.addVertex(mat, fillX, barY1, 0.004f).setColor(fr, fgG, fb, 235);
}
}
if (buf instanceof MultiBufferSource.BufferSource bs) bs.endBatch(RenderType.gui());
Font font = Minecraft.getInstance().font;
ps.translate(0.08f, -0.09f, 0.006f);
if (be.textTiltIndex == 1) ps.mulPose(Axis.ZP.rotationDegrees(-12f));
else if (be.textTiltIndex == 2) ps.mulPose(Axis.ZP.rotationDegrees(12f));
float scale = 0.0095f * Math.min(w, h);
ps.scale(scale, -scale, scale);
int maxPx = (int) ((w - 0.16f) / scale);
int yLine = 0;
if (be.showTitle) {
for (var seq : font.split(Component.literal(be.lineTitle), Math.max(40, maxPx))) {
font.drawInBatch(seq, 0, yLine, fg, false, ps.last().pose(), buf, Font.DisplayMode.NORMAL, 0, 15728880);
yLine += 11;
}
yLine += 3;
}
if (be.showStatus) {
font.drawInBatch("Status: " + be.lineStatus, 0, yLine, fg, false, ps.last().pose(), buf, Font.DisplayMode.NORMAL, 0, 15728880);
yLine += 13;
}
if (be.showEu && !be.lineEu.isEmpty()) {
font.drawInBatch(be.lineEu, 0, yLine, fg, false, ps.last().pose(), buf, Font.DisplayMode.NORMAL, 0, 15728880);
yLine += 12;
}
if (be.showBuffer && !be.lineStorage.isEmpty()) {
font.drawInBatch(be.lineStorage, 0, yLine, fg, false, ps.last().pose(), buf, Font.DisplayMode.NORMAL, 0, 15728880);
yLine += 12;
}
if (be.showProgress) {
font.drawInBatch(String.format(Locale.US, "Progress: %.1f%%", be.progress * 100f), 0, yLine, fg, false, ps.last().pose(), buf, Font.DisplayMode.NORMAL, 0, 15728880);
}
com.mojang.blaze3d.systems.RenderSystem.enableCull();
            ps.popPose();
}
}
}